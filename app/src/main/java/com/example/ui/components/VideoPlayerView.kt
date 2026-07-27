package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.ui.theme.StudioCyanAccent
import com.example.ui.theme.StudioIndigoPrimary
import com.example.ui.theme.StudioRosePink
import kotlinx.coroutines.delay

@Composable
fun VideoPlayerView(
    videoTitle: String,
    posterUrl: String,
    videoUrl: String = "",
    aspectRatioString: String = "16:9",
    motionStyle: String = "Cinematic Pan",
    resolution: String = "1080p",
    modifier: Modifier = Modifier,
    onExportVideo: (() -> Unit)? = null
) {
    var context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var isPrepared by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var durationMs by remember { mutableFloatStateOf(10000f) }
    var currentPositionMs by remember { mutableFloatStateOf(0f) }
    var isUserSeeking by remember { mutableStateOf(false) }

    val parsedRatio = when (aspectRatioString) {
        "9:16" -> 9f / 16f
        "1:1" -> 1f
        else -> 16f / 9f
    }

    var activeVideoUrl by remember(videoUrl) {
        mutableStateOf(videoUrl.ifBlank { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4" })
    }

    // Reset playing state if videoUrl changes
    LaunchedEffect(videoUrl) {
        activeVideoUrl = videoUrl.ifBlank { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4" }
        isPlaying = false
        isPrepared = false
        isBuffering = false
        playbackProgress = 0f
        currentPositionMs = 0f
    }

    // Playhead tracking loop
    LaunchedEffect(isPlaying, isUserSeeking, isPrepared) {
        while (isPlaying && !isUserSeeking) {
            delay(200)
            videoViewRef?.let { vv ->
                if (vv.isPlaying) {
                    currentPositionMs = vv.currentPosition.toFloat()
                    val dur = vv.duration.toFloat()
                    if (dur > 0) {
                        durationMs = dur
                        playbackProgress = (currentPositionMs / durationMs).coerceIn(0f, 1f)
                    }
                }
            }
        }
    }

    // Update playback speed if changed
    LaunchedEffect(playbackSpeed) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mediaPlayerRef?.let { mp ->
                try {
                    val params = mp.playbackParams
                    params.speed = playbackSpeed
                    mp.playbackParams = params
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111116)),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Video Frame Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(parsedRatio)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Color.Black)
                    .testTag("video_player_viewport"),
                contentAlignment = Alignment.Center
            ) {
                // Video Player Stream View
                if (activeVideoUrl.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setOnPreparedListener { mp ->
                                    mediaPlayerRef = mp
                                    mp.isLooping = true
                                    isPrepared = true
                                    isBuffering = false
                                    val dur = mp.duration.toFloat()
                                    if (dur > 0) {
                                        durationMs = dur
                                    }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        try {
                                            val params = mp.playbackParams
                                            params.speed = playbackSpeed
                                            mp.playbackParams = params
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                    if (isPlaying) {
                                        try {
                                            start()
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                }
                                setOnInfoListener { _, what, _ ->
                                    when (what) {
                                        MediaPlayer.MEDIA_INFO_BUFFERING_START -> isBuffering = true
                                        MediaPlayer.MEDIA_INFO_BUFFERING_END -> isBuffering = false
                                    }
                                    false
                                }
                                setOnErrorListener { _, _, _ ->
                                    isPrepared = false
                                    isBuffering = false
                                    val sampleFallback = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
                                    if (activeVideoUrl != sampleFallback) {
                                        activeVideoUrl = sampleFallback
                                        try {
                                            setVideoURI(Uri.parse(sampleFallback))
                                            start()
                                        } catch (e: Exception) {
                                            isPlaying = false
                                        }
                                    } else {
                                        isPlaying = false
                                    }
                                    true
                                }
                                videoViewRef = this
                            }
                        },
                        update = { view ->
                            videoViewRef = view
                            // Ensure updated video URI when URL changes
                            if (view.tag != activeVideoUrl) {
                                view.tag = activeVideoUrl
                                isPrepared = false
                                isBuffering = true
                                try {
                                    if (activeVideoUrl.startsWith("/")) {
                                        view.setVideoPath(activeVideoUrl)
                                    } else {
                                        view.setVideoURI(Uri.parse(activeVideoUrl))
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }

                            if (isPrepared) {
                                if (isPlaying && !view.isPlaying) {
                                    try { view.start() } catch (e: Exception) { e.printStackTrace() }
                                } else if (!isPlaying && view.isPlaying) {
                                    try { view.pause() } catch (e: Exception) { e.printStackTrace() }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Show Poster Preview Image overlay when NOT playing or NOT prepared
                if ((!isPlaying || !isPrepared) && posterUrl.isNotEmpty()) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = "Video preview frame",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Loading / Buffering spinner indicator
                if (isBuffering || (isPlaying && !isPrepared)) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = StudioCyanAccent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(48.dp)
                    )
                } else {
                    // Play / Pause Overlay Center Button
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .clickable {
                                isPlaying = !isPlaying
                                videoViewRef?.let { vv ->
                                    try {
                                        if (isPlaying) {
                                            if (isPrepared) {
                                                vv.start()
                                            } else {
                                                isBuffering = true
                                            }
                                        } else {
                                            if (isPrepared) {
                                                vv.pause()
                                            }
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            }
                            .testTag("video_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                // Top right resolution & motion tag
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "VEO $resolution • $motionStyle",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioCyanAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Controls & Timeline
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Time slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimeMs(currentPositionMs),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Slider(
                        value = playbackProgress,
                        onValueChange = { progress ->
                            isUserSeeking = true
                            playbackProgress = progress
                            currentPositionMs = progress * durationMs
                        },
                        onValueChangeFinished = {
                            isUserSeeking = false
                            videoViewRef?.let { vv ->
                                if (durationMs > 0) {
                                    val targetMs = (playbackProgress * durationMs).toInt()
                                    vv.seekTo(targetMs)
                                }
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = StudioRosePink,
                            activeTrackColor = StudioIndigoPrimary,
                            inactiveTrackColor = Color.DarkGray
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .testTag("video_timeline_slider")
                    )

                    Text(
                        text = formatTimeMs(durationMs),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Speed selector button
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StudioIndigoPrimary.copy(alpha = 0.2f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                playbackSpeed = when (playbackSpeed) {
                                    1f -> 1.5f
                                    1.5f -> 2f
                                    else -> 1f
                                }
                            }
                            .testTag("video_speed_button")
                    ) {
                        Text(
                            text = "${playbackSpeed}x Speed",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioIndigoPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Row {
                        onExportVideo?.let { export ->
                            IconButton(
                                onClick = export,
                                modifier = Modifier.testTag("export_video_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Export MP4 Video",
                                    tint = StudioCyanAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Float): String {
    val totalSec = (ms / 1000).toInt().coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format("%02d:%02d", mins, secs)
}

