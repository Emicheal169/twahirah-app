package com.twahirah.center.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.twahirah.center.model.LivePlatform
import com.twahirah.center.model.LiveSessionItem
import com.twahirah.center.model.Role
import com.twahirah.center.model.StudyMessageRecord
import com.twahirah.center.model.UserProfile
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SubtleSecondaryButton
import com.twahirah.center.ui.theme.CanvasBg
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.ErrorAccent
import com.twahirah.center.ui.theme.ErrorBg
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.InputBorder
import com.twahirah.center.ui.theme.SurfaceMuted
import com.twahirah.center.ui.theme.SurfaceWhite
import com.twahirah.center.util.ExternalLinks
import com.twahirah.center.util.Formatters
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

private fun formatDurationSec(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppStudyRoomScreen(
    user: UserProfile,
    session: LiveSessionItem,
    messages: List<StudyMessageRecord>,
    onBack: () -> Unit,
    onSendMessage: (
        body: String,
        mediaUrl: String,
        voiceNotePath: String?,
        voiceNoteDurationSec: Int?,
        onSuccess: () -> Unit
    ) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val listState = rememberLazyListState()
    var showVideoStream by remember(session.id) { mutableStateOf(false) }
    var messageDraft by remember { mutableStateOf("") }
    var showLinkField by remember { mutableStateOf(false) }
    var linkDraft by remember { mutableStateOf("") }
    var pendingWebPermission by remember { mutableStateOf<PermissionRequest?>(null) }

    // Voice note recording state
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var recorderRef by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingFile by remember { mutableStateOf<File?>(null) }

    // Voice note playback state
    var playingMessageId by remember { mutableStateOf<Int?>(null) }
    var playbackProgress by remember { mutableStateOf(0f) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    val stopAndReleasePlayer: () -> Unit = {
        try {
            mediaPlayerRef?.stop()
        } catch (_: Exception) { }
        try {
            mediaPlayerRef?.release()
        } catch (_: Exception) { }
        mediaPlayerRef = null
        playingMessageId = null
        playbackProgress = 0f
    }

    val startRecordingInternal: () -> Unit = {
        stopAndReleasePlayer()
        try {
            val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
            val outFile = File(dir, "vn_${session.id}_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorderRef = recorder
            recordingFile = outFile
            recordingSeconds = 0
            isRecording = true
        } catch (_: Exception) {
            recordingFile?.delete()
            recordingFile = null
            recorderRef = null
            isRecording = false
            Toast.makeText(
                context,
                "Microphone is unavailable on this device. You can still send messages or open WhatsApp.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val cancelRecording: () -> Unit = {
        try {
            recorderRef?.stop()
        } catch (_: Exception) { }
        try {
            recorderRef?.release()
        } catch (_: Exception) { }
        recorderRef = null
        recordingFile?.delete()
        recordingFile = null
        isRecording = false
        recordingSeconds = 0
    }

    val sendRecordedVoiceNote: () -> Unit = {
        val file = recordingFile
        val duration = recordingSeconds.coerceAtLeast(1)
        var stoppedCleanly = false
        try {
            recorderRef?.stop()
            stoppedCleanly = true
        } catch (_: Exception) {
            stoppedCleanly = false
        }
        try {
            recorderRef?.release()
        } catch (_: Exception) { }
        recorderRef = null
        recordingFile = null
        isRecording = false
        recordingSeconds = 0

        if (stoppedCleanly && file != null && file.exists() && file.length() > 0L) {
            val caption = messageDraft.trim().ifEmpty { "Voice note" }
            onSendMessage(caption, "", file.absolutePath, duration) {
                messageDraft = ""
            }
        } else {
            file?.delete()
            Toast.makeText(
                context,
                "Recording was too short. Hold or speak for at least 1 second.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val togglePlayVoiceNote: (StudyMessageRecord) -> Unit = { msg ->
        val path = msg.voiceNotePath
        if (playingMessageId == msg.id) {
            stopAndReleasePlayer()
        } else if (!path.isNullOrBlank()) {
            val file = File(path)
            if (!file.exists()) {
                Toast.makeText(context, "Voice note file is no longer available.", Toast.LENGTH_SHORT).show()
            } else {
                stopAndReleasePlayer()
                try {
                    val player = MediaPlayer().apply {
                        setDataSource(file.absolutePath)
                        prepare()
                        setOnCompletionListener {
                            playingMessageId = null
                            playbackProgress = 0f
                            try {
                                release()
                            } catch (_: Exception) { }
                            mediaPlayerRef = null
                        }
                        start()
                    }
                    mediaPlayerRef = player
                    playingMessageId = msg.id
                    playbackProgress = 0f
                } catch (_: Exception) {
                    stopAndReleasePlayer()
                    Toast.makeText(context, "Unable to play this voice note.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecordingInternal()
        } else {
            Toast.makeText(
                context,
                "Allow microphone access to record voice notes inside the study chat.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val req = pendingWebPermission
        pendingWebPermission = null
        val grantedAny = results.values.any { it }
        if (grantedAny) {
            try {
                req?.grant(req.resources)
            } catch (_: Exception) {
                req?.deny()
            }
        } else {
            req?.deny()
        }
        showVideoStream = true
    }

    val startLiveVideo: () -> Unit = {
        val hasCamera = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val hasAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasCamera && hasAudio) {
            showVideoStream = true
        } else {
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
    }

    val onMicClicked: () -> Unit = {
        val hasAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasAudio) {
            startRecordingInternal()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            recordingSeconds += 1
        }
    }

    LaunchedEffect(playingMessageId) {
        while (playingMessageId != null) {
            val player = mediaPlayerRef
            if (player != null && player.duration > 0) {
                playbackProgress = (player.currentPosition.toFloat() / player.duration.toFloat()).coerceIn(0f, 1f)
            }
            delay(150L)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            try {
                webViewRef?.stopLoading()
                webViewRef?.destroy()
            } catch (_: Exception) { }
            webViewRef = null
            cancelRecording()
            stopAndReleasePlayer()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
            .imePadding()
    ) {
        // Room header
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("study_room_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Live Study",
                        tint = Ink
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        maxLines = 1
                    )
                    Text(
                        text = "${session.platform.label} · ${session.teacherName}",
                        fontFamily = IbmPlexMonoFamily,
                        fontSize = 11.sp,
                        color = InkMuted,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = {
                        ExternalLinks.openWhatsAppChat(
                            context,
                            ExternalLinks.OFFICIAL_WHATSAPP_PHONE,
                            "Assalamu Alaikum Twahirah Islamic Center! Question about ${session.title}."
                        )
                    },
                    modifier = Modifier.testTag("study_room_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Chat,
                        contentDescription = "Chat on WhatsApp",
                        tint = EmeraldBrand
                    )
                }
                if (session.meetingUrl.startsWith("https://")) {
                    IconButton(
                        onClick = { ExternalLinks.openUrl(context, session.meetingUrl) }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInNew,
                            contentDescription = "Open stream externally",
                            tint = InkMuted
                        )
                    }
                }
            }
        }

        // Embedded In-App Live Stream Video Section (for IN_APP_LIVE sessions)
        if (session.platform == LivePlatform.IN_APP_LIVE && session.meetingUrl.startsWith("https://")) {
            if (showVideoStream) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .background(Ink)
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val scheme = request?.url?.scheme?.lowercase()
                                            return scheme != "https" && scheme != "http"
                                        }
                                    }
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onPermissionRequest(request: PermissionRequest?) {
                                            if (request == null) return
                                            val originScheme = request.origin?.scheme?.lowercase()
                                            if (originScheme != "https") {
                                                request.deny()
                                                return
                                            }
                                            val camOk = ContextCompat.checkSelfPermission(
                                                ctx,
                                                Manifest.permission.CAMERA
                                            ) == PackageManager.PERMISSION_GRANTED
                                            val micOk = ContextCompat.checkSelfPermission(
                                                ctx,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (camOk || micOk) {
                                                request.grant(request.resources)
                                            } else {
                                                pendingWebPermission = request
                                                permissionLauncher.launch(
                                                    arrayOf(
                                                        Manifest.permission.CAMERA,
                                                        Manifest.permission.RECORD_AUDIO
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    loadUrl(session.meetingUrl)
                                    webViewRef = this
                                }
                            }
                        )
                    }
                    Surface(color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Live video active inside Twahirah",
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = EmeraldBrand
                            )
                            TextButton(onClick = {
                                webViewRef?.destroy()
                                webViewRef = null
                                showVideoStream = false
                            }) {
                                Text("Leave Video", color = InkMuted, fontSize = 12.sp)
                            }
                        }
                    }
                    HorizontalDivider(color = Hairline)
                }
            } else {
                PortalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "In-App Live Classroom Stream",
                                style = MaterialTheme.typography.titleSmall,
                                color = Ink
                            )
                            Text(
                                text = "Stream live audio & video right here inside the app.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        EmeraldPrimaryButton(
                            text = "Start Live",
                            onClick = startLiveVideo,
                            testTag = "start_in_app_live_video_button",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Videocam,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
        }

        // In-App Study Group Messages Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    PortalCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No study messages yet. Type a message, tap the mic to send a voice note, or tap the chat icon above to message Twahirah on WhatsApp.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isStaffMsg = msg.senderRole == Role.ADMIN || msg.senderRole == Role.TEACHER
                    val isMine = msg.senderId == user.id && msg.senderName == user.fullName
                    val isPlayingThis = playingMessageId == msg.id
                    StudyChatBubble(
                        message = msg,
                        isStaff = isStaffMsg,
                        isMine = isMine,
                        isPlaying = isPlayingThis,
                        progress = if (isPlayingThis) playbackProgress else 0f,
                        onTogglePlay = { togglePlayVoiceNote(msg) },
                        onOpenLink = { url -> ExternalLinks.openUrl(context, url) }
                    )
                }
            }
        }

        // Bottom composer bar (supports text messages, lesson links, and live voice notes)
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isRecording) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ErrorBg,
                        border = BorderStroke(1.dp, ErrorAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = cancelRecording,
                                modifier = Modifier.testTag("study_room_cancel_voice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Discard voice note",
                                    tint = ErrorAccent
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(ErrorAccent)
                                )
                                Text(
                                    text = "Recording ${formatDurationSec(recordingSeconds)}",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = ErrorAccent
                                )
                            }
                            EmeraldPrimaryButton(
                                text = "Send",
                                onClick = sendRecordedVoiceNote,
                                testTag = "study_room_send_voice_button",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                } else {
                    if (showLinkField) {
                        OutlinedTextField(
                            value = linkDraft,
                            onValueChange = { linkDraft = it },
                            placeholder = { Text("https:// audio, video, or worksheet link", fontSize = 13.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldBrand,
                                unfocusedBorderColor = InputBorder
                            ),
                            trailingIcon = {
                                IconButton(onClick = { linkDraft = ""; showLinkField = false }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear link", tint = InkMuted)
                                }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { showLinkField = !showLinkField },
                            modifier = Modifier.testTag("study_room_attach_link_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AttachFile,
                                contentDescription = "Attach lesson link",
                                tint = if (showLinkField) EmeraldBrand else InkMuted
                            )
                        }
                        OutlinedTextField(
                            value = messageDraft,
                            onValueChange = { messageDraft = it },
                            placeholder = { Text("Message or tap mic...", fontSize = 14.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("study_room_message_input"),
                            maxLines = 3,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldBrand,
                                unfocusedBorderColor = InputBorder
                            )
                        )
                        if (messageDraft.isBlank() && linkDraft.isBlank()) {
                            IconButton(
                                onClick = onMicClicked,
                                modifier = Modifier.testTag("study_room_record_voice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Mic,
                                    contentDescription = "Record voice note",
                                    tint = EmeraldBrand
                                )
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    onSendMessage(messageDraft, linkDraft, null, null) {
                                        messageDraft = ""
                                        linkDraft = ""
                                        showLinkField = false
                                    }
                                },
                                modifier = Modifier.testTag("study_room_send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send message",
                                    tint = EmeraldBrand
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyChatBubble(
    message: StudyMessageRecord,
    isStaff: Boolean,
    isMine: Boolean,
    isPlaying: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit,
    onOpenLink: (String) -> Unit
) {
    val bgColor = when {
        isStaff -> EmeraldWash
        isMine -> SurfaceWhite
        else -> SurfaceWhite
    }
    val borderColor = if (isStaff) EmeraldBorder else Hairline

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Ink
                    )
                    if (isStaff) {
                        Text(
                            text = message.senderRole.label,
                            fontFamily = IbmPlexMonoFamily,
                            fontSize = 10.sp,
                            color = EmeraldBrand
                        )
                    }
                }
                Text(
                    text = Formatters.formatDate(message.createdAt),
                    fontFamily = IbmPlexMonoFamily,
                    fontSize = 10.sp,
                    color = InkMuted
                )
            }
            if (!message.voiceNotePath.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, Hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onTogglePlay,
                            modifier = Modifier.testTag("play_voice_note_${message.id}_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
                                tint = EmeraldBrand
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = EmeraldBrand,
                                trackColor = SurfaceMuted,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = "Voice note · ${formatDurationSec(message.voiceNoteDurationSec ?: 0)}",
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                        }
                    }
                }
            }
            if (message.body.isNotBlank() && !(message.voiceNotePath != null && message.body == "Voice note")) {
                Text(
                    text = message.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink
                )
            }
            if (!message.mediaUrl.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                SubtleSecondaryButton(
                    text = "Open Attached Lesson / Audio",
                    onClick = { onOpenLink(message.mediaUrl) },
                    tint = EmeraldBrand,
                    backgroundColor = SurfaceWhite,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}
