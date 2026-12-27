package com.music.armonia.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import com.music.armonia.data.NerdStats
import com.music.armonia.data.model.Song
import com.music.armonia.data.sources.SourceConfig
import com.music.armonia.data.sources.SourceKind
import com.music.armonia.ui.haptics.Haptic
import com.music.armonia.ui.haptics.rememberHaptics
import kotlinx.coroutines.launch

/**
 * Representation of an individual streaming source option available to the user.
 */
data class PlaybackSourceOption(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val badgeText: String,
    val icon: ImageVector,
    val isLossless: Boolean = false,
    val sourceConfig: SourceConfig? = null,
)

private sealed class SourceAvailability {
    object Checking : SourceAvailability()
    data class Available(val detail: String, val isLossless: Boolean = false) : SourceAvailability()
    data class Unavailable(val message: String = "Not available for this track") : SourceAvailability()
}

/**
 * Sleek bottom sheet for switching between audio quality & streaming sources.
 * Dynamically displays all configured & enabled sources (Qobuz Studio Master, Kuwo, JioSaavn, YouTube Music)
 * and allows instant stream switching.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioQualityPickerSheet(
    song: Song?,
    nerdStats: NerdStats.Snapshot?,
    preferredSource: String,
    sourceConfigs: List<SourceConfig> = emptyList(),
    onSelectSource: (PlaybackSourceOption) -> Unit,
    onConfigureSources: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Build available options from the configured sources
    val options = remember(sourceConfigs) {
        val list = mutableListOf<PlaybackSourceOption>()

        val enabledConfigs = if (sourceConfigs.isNotEmpty()) {
            sourceConfigs.filter { it.enabled && it.isComplete }
        } else {
            emptyList()
        }

        if (enabledConfigs.isNotEmpty()) {
            enabledConfigs.forEach { cfg ->
                val option = when (cfg.kind) {
                    SourceKind.MONOCHROME -> PlaybackSourceOption(
                        id = cfg.id,
                        title = cfg.displayName.ifBlank { "Monochrome Hi-Res" },
                        subtitle = "24-bit / 96 kHz Studio Master FLAC",
                        badgeText = "Hi-Res",
                        icon = Icons.Rounded.Waves,
                        isLossless = true,
                        sourceConfig = cfg,
                    )
                    SourceKind.TIDAL -> PlaybackSourceOption(
                        id = cfg.id,
                        title = cfg.displayName.ifBlank { "TIDAL HiFi" },
                        subtitle = "16-bit / 44.1 kHz FLAC • Dolby Atmos",
                        badgeText = "FLAC",
                        icon = Icons.Rounded.Waves,
                        isLossless = true,
                        sourceConfig = cfg,
                    )
                                                                                SourceKind.CUSTOM_MODULE, SourceKind.MODULE -> PlaybackSourceOption(
                        id = cfg.id,
                        title = cfg.displayName.ifBlank { "Lossless FLAC" },
                        subtitle = "Lossless FLAC • External Addon",
                        badgeText = "Hi-Res",
                        icon = Icons.Rounded.Extension,
                        isLossless = true,
                        sourceConfig = cfg,
                    )
                    SourceKind.KUWO -> PlaybackSourceOption(
                        id = cfg.id,
                        title = cfg.displayName.ifBlank { "Kuwo FLAC Master" },
                        subtitle = "2000 kbps CD-Quality FLAC • Kuwo CDN",
                        badgeText = "FLAC",
                        icon = Icons.Rounded.Waves,
                        isLossless = true,
                        sourceConfig = cfg,
                    )
                    SourceKind.NETEASE -> PlaybackSourceOption(
                        id = cfg.id,
                        title = cfg.displayName.ifBlank { "NetEase Cloud Music" },
                        subtitle = "320 kbps MP3 stream • NetEase CDN",
                        badgeText = "320 kbps",
                        icon = Icons.Rounded.HighQuality,
                        isLossless = false,
                        sourceConfig = cfg,
                    )
                    SourceKind.JIOSAAVN -> PlaybackSourceOption(
                        id = "JIOSAAVN",
                        title = "High Quality AAC",
                        subtitle = "320 kbps AAC stream",
                        badgeText = "320 kbps",
                        icon = Icons.Rounded.HighQuality,
                        isLossless = false,
                        sourceConfig = cfg,
                    )
                    SourceKind.YOUTUBE -> PlaybackSourceOption(
                        id = "YOUTUBE",
                        title = "Standard Opus",
                        subtitle = "Native Opus stream up to 171 kbps",
                        badgeText = "Opus",
                        icon = Icons.Rounded.PlayCircle,
                        isLossless = false,
                        sourceConfig = cfg,
                    )
                }
                if (option != null && list.none { it.id == option.id }) {
                    list.add(option)
                }
            }
        } else {
            list.add(PlaybackSourceOption("JIOSAAVN", "High Quality AAC", "320 kbps AAC stream", "320 kbps", Icons.Rounded.HighQuality, false))
            list.add(PlaybackSourceOption("YOUTUBE", "Standard Opus", "Native Opus stream up to 171 kbps", "Opus", Icons.Rounded.PlayCircle, false))
        }

        if (list.none { it.id == "JIOSAAVN" }) {
            val jioConfig = sourceConfigs.firstOrNull { it.kind == SourceKind.JIOSAAVN }
            if (jioConfig?.enabled != false) {
                list.add(PlaybackSourceOption("JIOSAAVN", "High Quality AAC", "320 kbps AAC stream", "320 kbps", Icons.Rounded.HighQuality, false, sourceConfig = jioConfig))
            }
        }
        if (list.none { it.id == "YOUTUBE" }) {
            val ytConfig = sourceConfigs.firstOrNull { it.kind == SourceKind.YOUTUBE }
            list.add(PlaybackSourceOption("YOUTUBE", "Standard Opus", "Native Opus stream up to 171 kbps", "Opus", Icons.Rounded.PlayCircle, false, sourceConfig = ytConfig))
        }

        list
    }

    var showTurnstileDialog by remember { mutableStateOf(false) }

    if (showTurnstileDialog) {
        com.music.armonia.ui.components.TurnstileVerificationDialog(
            onDismiss = { showTurnstileDialog = false },
            onVerified = {
                showTurnstileDialog = false
            },
        )
    }

    val liveSourceLabel = when {
        nerdStats?.isLossless == true || nerdStats?.mimeType?.contains("flac", ignoreCase = true) == true ->
            nerdStats.sourceName?.takeIf { it.isNotBlank() } ?: "FLAC"
        nerdStats?.isHiQuality == true || nerdStats?.sourceName?.contains("saavn", ignoreCase = true) == true ->
            "320k AAC"
        nerdStats?.sourceName?.contains("youtube", ignoreCase = true) == true ->
            "Standard Opus"
        preferredSource.contains("kuwo", ignoreCase = true) -> "Kuwo FLAC Master"
        preferredSource.contains("saavn", ignoreCase = true) -> "320k AAC"
        preferredSource.equals("YOUTUBE", ignoreCase = true) -> "Standard Opus"
        else -> "Standard Opus"
    }

    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    val sheetShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val sheetAccent = MaterialTheme.colorScheme.primary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = null,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(sheetShape)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(
                            androidx.compose.ui.graphics.lerp(Color(0xFF141824), sheetAccent, 0.35f).copy(alpha = 0.92f),
                            Color(0xFF0B0D13).copy(alpha = 0.98f),
                        ),
                    ),
                )
                .heightIn(max = screenHeight * 0.82f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                )
            }
            // Header with title & current live format summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Choose Audio Stream",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.2).sp,
                        ),
                        color = Color.White,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(Modifier.width(12.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = liveSourceLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(3.dp))

                val subtitleText = song?.title?.let { "Track: $it" } ?: "Select preferred streaming audio source"
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                    color = Color.White.copy(alpha = 0.52f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(10.dp))

                // Audiophile Fidelity Tip Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Source checks",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.2.sp,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.height(1.5.dp))
                            Text(
                                text = "A source is checked when you select it. Enable Auto Audio in Settings to try configured sources automatically.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.8.sp,
                                    lineHeight = 14.5.sp,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = Color.White.copy(alpha = 0.72f),
                            )
                        }
                    }
                }
            }

            // Dynamic Source Stream Options
            val activeSourceName = nerdStats?.sourceName.orEmpty()
            val claimedSource = nerdStats?.claimed?.source.orEmpty()
            val isCurrentStreamLossless = nerdStats?.isLossless == true || nerdStats?.mimeType?.contains("flac", ignoreCase = true) == true
            val isCurrentStreamAac = !isCurrentStreamLossless && (nerdStats?.isHiQuality == true ||
                activeSourceName.contains("saavn", ignoreCase = true) ||
                activeSourceName.contains("aac", ignoreCase = true) ||
                claimedSource.contains("saavn", ignoreCase = true) ||
                claimedSource.contains("aac", ignoreCase = true) ||
                nerdStats?.mimeType?.contains("mp4a", ignoreCase = true) == true)
            val isCurrentStreamOpus = !isCurrentStreamLossless && !isCurrentStreamAac && (
                activeSourceName.contains("youtube", ignoreCase = true) ||
                activeSourceName.contains("opus", ignoreCase = true) ||
                claimedSource.contains("youtube", ignoreCase = true) ||
                claimedSource.contains("opus", ignoreCase = true) ||
                nerdStats?.mimeType?.contains("opus", ignoreCase = true) == true)

            // Determine the single active/selected option ID
            val activeOptionId: String = when {
                isCurrentStreamLossless -> options.firstOrNull { opt ->
                        opt.isLossless && (
                            (activeSourceName.isNotBlank() && (opt.title.contains(activeSourceName, ignoreCase = true) || activeSourceName.contains(opt.title, ignoreCase = true))) ||
                            (claimedSource.isNotBlank() && (opt.title.contains(claimedSource, ignoreCase = true) || claimedSource.contains(opt.title, ignoreCase = true))) ||
                            (opt.sourceConfig?.displayName?.isNotBlank() == true && (activeSourceName.contains(opt.sourceConfig.displayName, ignoreCase = true) || claimedSource.contains(opt.sourceConfig.displayName, ignoreCase = true))) ||
                            (opt.sourceConfig?.id?.isNotBlank() == true && (activeSourceName.contains(opt.sourceConfig.id, ignoreCase = true) || claimedSource.contains(opt.sourceConfig.id, ignoreCase = true))) ||
                            (opt.sourceConfig?.kind == SourceKind.KUWO && (activeSourceName.contains("kuwo", ignoreCase = true) || claimedSource.contains("kuwo", ignoreCase = true))) ||
                            (activeSourceName.contains("qobuz", ignoreCase = true) && (opt.id.contains("qobuz", ignoreCase = true) || opt.title.contains("qobuz", ignoreCase = true))) ||
                            (claimedSource.contains("qobuz", ignoreCase = true) && (opt.id.contains("qobuz", ignoreCase = true) || opt.title.contains("qobuz", ignoreCase = true)))
                        )
                    }?.id
                        ?: options.firstOrNull { it.isLossless && preferredSource == it.id }?.id
                        ?: "YOUTUBE"
                isCurrentStreamAac -> "JIOSAAVN"
                isCurrentStreamOpus -> "YOUTUBE"
                else -> when {
                    preferredSource == "JIOSAAVN" -> "JIOSAAVN"
                    preferredSource == "YOUTUBE" -> "YOUTUBE"
                    options.any { it.id == preferredSource } -> preferredSource
                    else -> "YOUTUBE"
                }
            }

            for (opt in options) {
                val isSelected = opt.id == activeOptionId

                QualityOptionCard(
                    title = opt.title,
                    subtitle = opt.subtitle,
                    badgeText = opt.badgeText,
                    icon = opt.icon,
                    isSelected = isSelected,
                    availability = null,
                    onClick = {
                        if (opt.sourceConfig?.kind == SourceKind.TIDAL) {
                            if (!com.music.armonia.data.sources.zarz.ZarzSessionManager.isSessionValid()) {
                                haptics.play(Haptic.Tap)
                                showTurnstileDialog = true
                                return@QualityOptionCard
                            }
                        }
                        haptics.play(Haptic.Tap)
                        scope.launch {
                            sheetState.hide()
                            onSelectSource(opt)
                            onDismiss()
                        }
                    },
                )
            }

            Spacer(Modifier.navigationBarsPadding())
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QualityOptionCard(
    title: String,
    badgeText: String,
    icon: ImageVector,
    isSelected: Boolean,
    subtitle: String? = null,
    availability: SourceAvailability? = null,
    onClick: () -> Unit,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val isUnavailable = availability is SourceAvailability.Unavailable

    val cardBg = when {
        isSelected -> primaryColor.copy(alpha = 0.09f)
        isUnavailable -> Color(0xFF101218)
        else -> Color(0xFF151822)
    }

    val borderColor = when {
        isSelected -> primaryColor.copy(alpha = 0.38f)
        isUnavailable -> Color.White.copy(alpha = 0.04f)
        else -> Color.White.copy(alpha = 0.07f)
    }

    val iconBg = when {
        isSelected -> primaryColor.copy(alpha = 0.18f)
        isUnavailable -> Color.White.copy(alpha = 0.03f)
        else -> Color.White.copy(alpha = 0.05f)
    }

    val iconTint = when {
        isSelected -> primaryColor
        isUnavailable -> Color.White.copy(alpha = 0.30f)
        else -> Color.White.copy(alpha = 0.70f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Icon container
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(Modifier.width(10.dp))

            // Title & Status details column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    ),
                    color = if (isUnavailable && !isSelected) Color.White.copy(alpha = 0.38f) else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(2.dp))

                // Compact status dot + short detail
                when (availability) {
                    is SourceAvailability.Available -> {
                        val detailText = availability.detail
                            .removePrefix("Available • ")
                            .removePrefix("Available ")
                            .trim()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80)),
                            )
                            if (detailText.isNotEmpty()) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = detailText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Normal,
                                    ),
                                    color = if (isSelected) primaryColor.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.55f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    is SourceAvailability.Unavailable -> {
                        val isSessionPrompt = availability.message.contains("Verif", ignoreCase = true) ||
                            availability.message.contains("Session", ignoreCase = true)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isSessionPrompt) Color(0xFFFBBF24) else Color(0xFFF87171)),
                            )
                            if (isSessionPrompt) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = availability.message,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = Color(0xFFFBBF24),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    is SourceAvailability.Checking -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(10.dp),
                                strokeWidth = 1.4.dp,
                                color = if (isSelected) primaryColor else Color.White.copy(alpha = 0.50f),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Checking availability…",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = Color.White.copy(alpha = 0.45f),
                                maxLines = 1,
                            )
                        }
                    }
                    null -> {
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = Color.White.copy(alpha = 0.45f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            // Codec / Quality pill
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = if (isSelected) primaryColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
                border = BorderStroke(0.6.dp, if (isSelected) primaryColor.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.09f)),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = if (isSelected) primaryColor else if (isUnavailable) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp),
                )
            }

            // Checkmark indicator for selected state
            if (isSelected) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = primaryColor,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}
