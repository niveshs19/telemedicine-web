package com.example.telemedicine

import android.content.Context
import android.view.SurfaceView
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import io.agora.rtc2.video.VideoCanvas

/**
 * Singleton manager for the Agora RTC engine.
 *
 * Usage:
 *   1. Call [initialize] once when the ConsultationScreen enters composition.
 *   2. Call [joinChannel] with the channel name (= requestId) and a listener.
 *   3. Use [setupLocalVideo] / [setupRemoteVideo] to bind SurfaceViews.
 *   4. Call [leaveAndDestroy] when the call ends (onDispose).
 *
 * ⚠️ Replace APP_ID with your actual Agora App ID from https://console.agora.io
 */
object AgoraManager {

    // ──────────────────────────────────────────────────────────────────────────
    // 🔑  REPLACE THIS WITH YOUR AGORA APP ID
    // ──────────────────────────────────────────────────────────────────────────
    private const val APP_ID = "24b4dfe84cb14e50ab67b2b268e13f6d"

    private var engine: RtcEngine? = null

    var remoteUid: Int = 0
        private set

    // Callbacks for the UI layer
    var onRemoteUserJoined: ((Int) -> Unit)? = null
    var onRemoteUserOffline: ((Int) -> Unit)? = null

    private val eventHandler = object : IRtcEngineEventHandler() {

        override fun onUserJoined(uid: Int, elapsed: Int) {
            remoteUid = uid
            onRemoteUserJoined?.invoke(uid)
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            if (remoteUid == uid) remoteUid = 0
            onRemoteUserOffline?.invoke(uid)
        }
    }

    /**
     * Creates and initialises the RtcEngine. Safe to call multiple times.
     */
    fun initialize(context: Context): RtcEngine? {
        if (engine != null) return engine
        try {
            val config = RtcEngineConfig().apply {
                mContext = context.applicationContext
                mAppId = APP_ID
                mEventHandler = eventHandler
            }
            engine = RtcEngine.create(config)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return engine
    }

    /**
     * Joins an Agora channel. Both patient and doctor call this with the same
     * [channelName] (the consultation requestId) so they end up in the same call.
     *
     * @param channelName  Use the requestId from your PHP backend.
     * @param enableVideo  Pass false for audio-only calls.
     */
    fun joinChannel(channelName: String, enableVideo: Boolean) {
        val eng = engine ?: return

        if (enableVideo) {
            eng.enableVideo()
            eng.startPreview()
            val videoConfig = io.agora.rtc2.video.VideoEncoderConfiguration(
                io.agora.rtc2.video.VideoEncoderConfiguration.VD_640x360,
                io.agora.rtc2.video.VideoEncoderConfiguration.FRAME_RATE.FRAME_RATE_FPS_30,
                io.agora.rtc2.video.VideoEncoderConfiguration.STANDARD_BITRATE,
                io.agora.rtc2.video.VideoEncoderConfiguration.ORIENTATION_MODE.ORIENTATION_MODE_ADAPTIVE
            )
            eng.setVideoEncoderConfiguration(videoConfig)
        } else {
            eng.disableVideo()
        }
        eng.setChannelProfile(Constants.CHANNEL_PROFILE_COMMUNICATION)
        eng.setClientRole(Constants.CLIENT_ROLE_BROADCASTER)

        val options = ChannelMediaOptions().apply {
            channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
            clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
            publishCameraTrack = enableVideo
            publishMicrophoneTrack = true
            autoSubscribeVideo = enableVideo
            autoSubscribeAudio = true
        }

        eng.joinChannel("", channelName, 0, options)
    }

    /** Binds a [SurfaceView] to display the LOCAL camera feed. */
    fun setupLocalVideo(surfaceView: SurfaceView) {
        surfaceView.setZOrderMediaOverlay(true)
        engine?.setupLocalVideo(
            VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, 0)
        )
        engine?.startPreview()
    }

    /** Binds a [SurfaceView] to display a REMOTE user's video feed. */
    fun setupRemoteVideo(surfaceView: SurfaceView, uid: Int) {
        surfaceView.setZOrderMediaOverlay(false)
        engine?.setupRemoteVideo(
            VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, uid)
        )
    }

    /** Mutes or unmutes the local microphone. Returns the new mute state. */
    fun toggleMic(currentlyMuted: Boolean): Boolean {
        engine?.muteLocalAudioStream(!currentlyMuted)
        return !currentlyMuted
    }

    /** Enables or disables the local camera. Returns the new muted-video state. */
    fun toggleCamera(currentlyOff: Boolean): Boolean {
        if (currentlyOff) {
            engine?.enableLocalVideo(true)
            engine?.startPreview()
        } else {
            engine?.enableLocalVideo(false)
        }
        return !currentlyOff
    }

    /** Switches between front and rear camera. */
    fun switchCamera() {
        engine?.switchCamera()
    }

    /** Sets the audio route to speakerphone or earpiece. */
    fun setEnableSpeakerphone(enabled: Boolean) {
        engine?.setEnableSpeakerphone(enabled)
    }

    /** Leaves the channel and destroys the engine. Call on screen exit. */
    fun leaveAndDestroy() {
        engine?.stopPreview()
        engine?.leaveChannel()
        RtcEngine.destroy()
        engine = null
        remoteUid = 0
        onRemoteUserJoined = null
        onRemoteUserOffline = null
    }
}
