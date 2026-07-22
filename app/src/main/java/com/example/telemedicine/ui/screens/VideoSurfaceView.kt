package com.example.telemedicine.ui.screens

import android.view.SurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.telemedicine.AgoraManager

/**
 * Compose wrapper that renders the LOCAL camera feed (own camera).
 * Binds a plain [SurfaceView] to Agora's local video track.
 */
@Composable
fun LocalVideoView(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            SurfaceView(ctx).also { sv ->
                sv.setZOrderMediaOverlay(true)
                AgoraManager.setupLocalVideo(sv)
            }
        }
    )
}

/**
 * Compose wrapper that renders a REMOTE user's camera feed.
 * @param uid  The Agora UID of the remote participant.
 */
@Composable
fun RemoteVideoView(uid: Int, modifier: Modifier = Modifier) {
    // Keep track of the last bound UID to avoid redundant setups during recomposition
    val lastBoundUid = androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            SurfaceView(ctx).also { sv ->
                AgoraManager.setupRemoteVideo(sv, uid)
                lastBoundUid.intValue = uid
            }
        },
        update = { sv ->
            // Re-bind ONLY if uid changes to prevent flickering/lag
            if (lastBoundUid.intValue != uid) {
                AgoraManager.setupRemoteVideo(sv, uid)
                lastBoundUid.intValue = uid
            }
        }
    )
}
