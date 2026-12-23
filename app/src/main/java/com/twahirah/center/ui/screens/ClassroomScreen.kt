package com.twahirah.center.ui.screens

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.model.CurriculumPayload
import com.twahirah.center.model.Lesson
import com.twahirah.center.model.LessonType
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SubtleSecondaryButton
import com.twahirah.center.ui.theme.AmiriFamily
import com.twahirah.center.ui.theme.CanvasBg
import com.twahirah.center.ui.theme.CircleMuted
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.EmeraldWashPressed
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkBody
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.InkSubtle
import com.twahirah.center.ui.theme.SurfaceWhite
import com.twahirah.center.util.Formatters
import kotlin.math.roundToInt

@Composable
fun ClassroomScreen(
    curriculum: CurriculumPayload?,
    loading: Boolean,
    onBack: () -> Unit,
    onGoToPayments: (Int) -> Unit,
    onToggleComplete: (lessonId: Int, nextCompleted: Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    if (loading || curriculum == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = EmeraldBrand, strokeWidth = 2.dp)
                Text("Loading classroom curriculum...", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            }
        }
        return
    }

    val lessons = curriculum.lessons
    var activeLessonId by remember(curriculum.course.id) { mutableStateOf(lessons.firstOrNull()?.id) }
    LaunchedEffect(lessons) {
        if (activeLessonId == null || lessons.none { it.id == activeLessonId }) {
            activeLessonId = lessons.firstOrNull()?.id
        }
    }

    val activeIndex = lessons.indexOfFirst { it.id == activeLessonId }
    val activeLesson = lessons.getOrNull(activeIndex)
    val completedCount = lessons.count { it.completed }
    val progressPct = if (lessons.isNotEmpty()) (completedCount * 100f / lessons.size).roundToInt() else 0

    var playbackRate by remember { mutableFloatStateOf(1f) }

    val syllabusCard: @Composable () -> Unit = {
        PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Course Syllabus", style = MaterialTheme.typography.titleSmall, color = Ink)
                Text(
                    text = "$completedCount/${lessons.size}",
                    fontFamily = IbmPlexMonoFamily,
                    fontSize = 12.sp,
                    color = InkMuted
                )
            }
            HorizontalDivider(color = Hairline)
            lessons.forEachIndexed { idx, lesson ->
                val selected = lesson.id == activeLesson?.id
                val typeIcon = when (lesson.lessonType) {
                    LessonType.AUDIO -> Icons.Outlined.Headphones
                    LessonType.VIDEO -> Icons.Outlined.PlayCircle
                    LessonType.READING -> Icons.Outlined.MenuBook
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (selected) EmeraldWash else SurfaceWhite)
                        .clickable { activeLessonId = lesson.id }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("lesson_row_${lesson.id}"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = when {
                            !lesson.unlocked -> Icons.Outlined.Lock
                            lesson.completed -> Icons.Outlined.CheckCircle
                            else -> Icons.Outlined.RadioButtonUnchecked
                        },
                        contentDescription = when {
                            !lesson.unlocked -> "Locked lesson"
                            lesson.completed -> "Completed lesson"
                            else -> "Incomplete lesson"
                        },
                        tint = when {
                            !lesson.unlocked -> InkSubtle
                            lesson.completed -> EmeraldBrand
                            else -> CircleMuted
                        },
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "Module ${lesson.moduleNumber} ·",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                            Icon(
                                imageVector = typeIcon,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${lesson.lessonType.label} · ${lesson.durationMinutes}m",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                            color = if (selected) EmeraldBrand else Ink
                        )
                    }
                }
                if (idx < lessons.lastIndex) {
                    HorizontalDivider(color = Hairline)
                }
            }
        }
    }

    val lessonDetailCard: @Composable () -> Unit = {
        PortalCard(modifier = Modifier.fillMaxWidth()) {
            when {
                activeLesson == null -> {
                    Text(
                        text = "No lessons have been published yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }
                !activeLesson.unlocked -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(EmeraldWash),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Locked",
                                tint = EmeraldBrand,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = activeLesson.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Preview access covers Module 1. Submit your MTN MoMo or Airtel Money tuition reference to unlock the remaining lessons and study guides.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            textAlign = TextAlign.Center
                        )
                        EmeraldPrimaryButton(
                            text = "Submit Payment Reference",
                            onClick = { onGoToPayments(curriculum.course.id) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
                else -> {
                    LessonContent(
                        lesson = activeLesson,
                        scheduleLabel = curriculum.course.scheduleLabel,
                        playbackRate = playbackRate,
                        onPlaybackRateChange = { playbackRate = it },
                        hasPrev = activeIndex > 0,
                        hasNext = activeIndex < lessons.lastIndex,
                        onPrev = {
                            if (activeIndex > 0) activeLessonId = lessons[activeIndex - 1].id
                        },
                        onNext = {
                            if (activeIndex < lessons.lastIndex) activeLessonId = lessons[activeIndex + 1].id
                        },
                        onToggleComplete = {
                            onToggleComplete(activeLesson.id, !activeLesson.completed)
                        }
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = onBack,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Back to Dashboard", color = InkMuted, style = MaterialTheme.typography.labelMedium)
                }
                Text(
                    text = curriculum.course.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Ink
                )
                Text(
                    text = "${curriculum.course.instructorName} · ${curriculum.course.scheduleLabel} · $completedCount of ${lessons.size} completed ($progressPct%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
                if (!curriculum.hasFullAccess) {
                    Spacer(Modifier.height(6.dp))
                    EmeraldPrimaryButton(
                        text = "Submit MoMo to Unlock All Lessons",
                        onClick = { onGoToPayments(curriculum.course.id) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth >= 820.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(0.38f)) { syllabusCard() }
                        Box(modifier = Modifier.weight(0.62f)) { lessonDetailCard() }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        lessonDetailCard()
                        syllabusCard()
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonContent(
    lesson: Lesson,
    scheduleLabel: String,
    playbackRate: Float,
    onPlaybackRateChange: (Float) -> Unit,
    hasPrev: Boolean,
    hasNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleComplete: () -> Unit
) {
    val context = LocalContext.current
    val safeUrl = remember(lesson.mediaUrl) { Formatters.safeMediaUrl(lesson.mediaUrl) }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Module ${lesson.moduleNumber} · ${lesson.lessonType.label} lesson · ${lesson.durationMinutes} minutes · ${lesson.createdByName}",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Ink
            )
        }
        HorizontalDivider(color = Hairline)

        if (lesson.lessonType == LessonType.AUDIO) {
            AudioLessonBox(
                mediaUrl = safeUrl,
                scheduleLabel = scheduleLabel,
                playbackRate = playbackRate,
                onPlaybackRateChange = onPlaybackRateChange
            )
        }

        if (lesson.lessonType == LessonType.VIDEO) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CanvasBg,
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayCircle,
                                contentDescription = null,
                                tint = EmeraldBrand,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Video Demonstration", style = MaterialTheme.typography.titleSmall, color = Ink)
                        }
                        if (safeUrl != null) {
                            TextButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
                                    context.startActivity(intent)
                                }
                            ) {
                                Text("Open video", color = EmeraldBrand, style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = "Open video link",
                                    tint = EmeraldBrand,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (safeUrl != null) {
                            "Tap Open video above to stream this recorded demonstration in your preferred player."
                        } else {
                            "Live video demonstrations run during $scheduleLabel. Review the script excerpt and key takeaways below before class."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }
        }

        if (!lesson.arabicExcerpt.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CanvasBg,
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = lesson.arabicExcerpt,
                            fontFamily = AmiriFamily,
                            fontSize = 28.sp,
                            lineHeight = 46.sp,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (!lesson.transliteration.isNullOrBlank()) {
                        Text(
                            text = lesson.transliteration,
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldBrand,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (!lesson.englishTranslation.isNullOrBlank()) {
                        Text(
                            text = lesson.englishTranslation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Lesson Overview", style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(
                text = lesson.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = InkBody
            )
        }

        if (lesson.keyPoints.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Key Takeaways", style = MaterialTheme.typography.titleMedium, color = Ink)
                lesson.keyPoints.forEachIndexed { idx, pt ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "0${idx + 1}.",
                            fontFamily = IbmPlexMonoFamily,
                            fontSize = 12.sp,
                            color = EmeraldBrand,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Text(
                            text = pt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBody,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Hairline)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (lesson.completed) {
                SubtleSecondaryButton(
                    text = "Completed",
                    onClick = onToggleComplete,
                    tint = EmeraldBrand,
                    backgroundColor = EmeraldWashPressed,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "toggle_lesson_complete_button",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            } else {
                EmeraldPrimaryButton(
                    text = "Mark Lesson Complete",
                    onClick = onToggleComplete,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "toggle_lesson_complete_button",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SubtleSecondaryButton(
                    text = "Previous",
                    onClick = onPrev,
                    enabled = hasPrev,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                SubtleSecondaryButton(
                    text = "Next",
                    onClick = onNext,
                    enabled = hasNext,
                    modifier = Modifier.weight(1f),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun AudioLessonBox(
    mediaUrl: String?,
    scheduleLabel: String,
    playbackRate: Float,
    onPlaybackRateChange: (Float) -> Unit
) {
    var isPlaying by remember(mediaUrl) { mutableStateOf(false) }
    var isPreparing by remember(mediaUrl) { mutableStateOf(false) }
    var audioError by remember(mediaUrl) { mutableStateOf<String?>(null) }

    val mediaPlayer = remember(mediaUrl) {
        if (mediaUrl == null) null
        else MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
        }
    }

    DisposableEffect(mediaPlayer) {
        onDispose {
            try {
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(playbackRate, mediaPlayer) {
        if (mediaPlayer != null && isPlaying && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                mediaPlayer.playbackParams = mediaPlayer.playbackParams.setSpeed(playbackRate)
            } catch (_: Exception) {
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CanvasBg,
        border = BorderStroke(1.dp, Hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Headphones,
                        contentDescription = null,
                        tint = EmeraldBrand,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Audio Recitation",
                        style = MaterialTheme.typography.titleSmall,
                        color = Ink
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceWhite)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf(0.75f, 1f, 1.25f, 1.5f).forEach { rate ->
                        val active = playbackRate == rate
                        val label = if (rate == 1f) "1x" else "${rate}x"
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) EmeraldBrand else Color.Transparent)
                                .clickable { onPlaybackRateChange(rate) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = if (active) SurfaceWhite else InkMuted
                            )
                        }
                    }
                }
            }

            if (mediaUrl != null && mediaPlayer != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (isPlaying) {
                                try {
                                    mediaPlayer.pause()
                                    isPlaying = false
                                } catch (_: Exception) {
                                }
                            } else {
                                try {
                                    audioError = null
                                    if (!isPreparing) {
                                        mediaPlayer.reset()
                                        mediaPlayer.setDataSource(mediaUrl)
                                        mediaPlayer.setOnPreparedListener { mp ->
                                            isPreparing = false
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                                try {
                                                    mp.playbackParams = mp.playbackParams.setSpeed(playbackRate)
                                                } catch (_: Exception) {
                                                }
                                            }
                                            mp.start()
                                            isPlaying = true
                                        }
                                        mediaPlayer.setOnCompletionListener { isPlaying = false }
                                        mediaPlayer.setOnErrorListener { _, _, _ ->
                                            isPreparing = false
                                            isPlaying = false
                                            audioError = "Unable to stream this audio link right now."
                                            true
                                        }
                                        isPreparing = true
                                        mediaPlayer.prepareAsync()
                                    }
                                } catch (_: Exception) {
                                    isPreparing = false
                                    audioError = "Could not start playback for this URL."
                                }
                            }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldBrand),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPreparing) {
                                CircularProgressIndicator(
                                    color = SurfaceWhite,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause audio" else "Play audio",
                                    tint = SurfaceWhite
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                audioError != null -> audioError!!
                                isPreparing -> "Buffering stream..."
                                isPlaying -> "Playing at ${playbackRate}x"
                                else -> "Tap play to stream audio lesson"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            } else {
                Text(
                    text = "Recorded audio notes are reviewed during the live $scheduleLabel session. Teachers can attach a direct MP3/stream link under Staff Tools → Add Lesson.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }
    }
}
