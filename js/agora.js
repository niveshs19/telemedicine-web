// Agora RTC Web SDK Service Wrapper

const AGORA_APP_ID = "24b4dfe84cb14e50ab67b2b268e13f6d";

let client = null;
let localTracks = { videoTrack: null, audioTrack: null };

export const joinCall = async ({
    channelName,
    isVideoCall,
    localContainerId,
    remoteContainerId,
    onRemoteUserJoined,
    onRemoteUserOffline,
    onStatusChange
}) => {
    if (!window.AgoraRTC) {
        onStatusChange("Agora SDK CDN is unavailable. Simulating call room.");
        return false;
    }

    try {
        client = window.AgoraRTC.createClient({ mode: "rtc", codec: "vp8" });
        onStatusChange("Connecting to Agora network...");

        client.on("user-published", async (user, mediaType) => {
            await client.subscribe(user, mediaType);
            onStatusChange("Connected");

            if (mediaType === "video") {
                const remoteContainer = document.getElementById(remoteContainerId);
                if (remoteContainer) {
                    remoteContainer.innerHTML = "";
                    const playerDiv = document.createElement("div");
                    playerDiv.id = `remote-player-${user.uid}`;
                    playerDiv.style.width = "100%";
                    playerDiv.style.height = "100%";
                    playerDiv.style.objectFit = "cover";
                    remoteContainer.appendChild(playerDiv);
                    user.videoTrack.play(playerDiv.id);
                }
            }
            if (mediaType === "audio") {
                user.audioTrack.play();
            }
            onRemoteUserJoined();
        });

        client.on("user-unpublished", (user) => {
            const remoteContainer = document.getElementById(remoteContainerId);
            if (remoteContainer) {
                remoteContainer.innerHTML = `<p class="text-white/60">Participant camera feed</p>`;
            }
        });

        client.on("user-left", (user) => {
            onRemoteUserOffline();
        });

        // Join channel
        await client.join(AGORA_APP_ID, channelName, null, null);
        onStatusChange("Successfully joined channel");

        // Create local tracks
        try {
            localTracks.audioTrack = await window.AgoraRTC.createMicrophoneAudioTrack();
        } catch (aErr) {
            console.warn("Microphone access warning:", aErr);
        }

        if (isVideoCall) {
            try {
                localTracks.videoTrack = await window.AgoraRTC.createCameraVideoTrack();
                const localContainer = document.getElementById(localContainerId);
                if (localContainer) {
                    localContainer.innerHTML = "";
                    localTracks.videoTrack.play(localContainer);
                }
                const tracksToPublish = [];
                if (localTracks.audioTrack) tracksToPublish.push(localTracks.audioTrack);
                if (localTracks.videoTrack) tracksToPublish.push(localTracks.videoTrack);
                if (tracksToPublish.length > 0) {
                    await client.publish(tracksToPublish);
                }
            } catch (vErr) {
                console.warn("Camera acquisition error:", vErr);
                if (localTracks.audioTrack) {
                    await client.publish([localTracks.audioTrack]);
                }
            }
        } else {
            if (localTracks.audioTrack) {
                await client.publish([localTracks.audioTrack]);
            }
        }
        return true;
    } catch (e) {
        onStatusChange(`Connection error: ${e.message}. Simulating call session.`);
        return false;
    }
};

export const leaveCall = async () => {
    if (localTracks.audioTrack) {
        localTracks.audioTrack.stop();
        localTracks.audioTrack.close();
        localTracks.audioTrack = null;
    }
    if (localTracks.videoTrack) {
        localTracks.videoTrack.stop();
        localTracks.videoTrack.close();
        localTracks.videoTrack = null;
    }
    if (client) {
        try {
            await client.leave();
        } catch(e) {}
        client = null;
    }
};

export const toggleMic = async (mute) => {
    if (localTracks.audioTrack) {
        await localTracks.audioTrack.setEnabled(!mute);
    }
};

export const toggleCamera = async (off) => {
    if (localTracks.videoTrack) {
        await localTracks.videoTrack.setEnabled(!off);
    }
};
