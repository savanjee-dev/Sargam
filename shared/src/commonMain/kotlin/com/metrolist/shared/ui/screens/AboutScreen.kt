/**
 * SurSargam About page refresh for Test-24.
 * SurSargam Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.metrolist.shared.BuildConfig
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.developer_photo
import com.metrolist.shared.generated.resources.sursargam_cassette_logo
import com.metrolist.shared.generated.resources.about_creator_name
import com.metrolist.shared.generated.resources.about_creator_role
import com.metrolist.shared.generated.resources.about_creator_title
import com.metrolist.shared.generated.resources.about_description
import com.metrolist.shared.generated.resources.about_contributors_title
import com.metrolist.shared.generated.resources.about_contributors_gratitude
import com.metrolist.shared.generated.resources.about_contributors_message
import com.metrolist.shared.generated.resources.about_contributor_role
import com.metrolist.shared.generated.resources.about_contributor_akshat_jha
import com.metrolist.shared.generated.resources.about_contributor_jayshiv_chaudhary
import com.metrolist.shared.generated.resources.about_contributor_akash
import com.metrolist.shared.generated.resources.about_donate
import com.metrolist.shared.generated.resources.about_license_heading
import com.metrolist.shared.generated.resources.about_license_name
import com.metrolist.shared.generated.resources.about_licenses_subtitle
import com.metrolist.shared.generated.resources.about_licenses_title
import com.metrolist.shared.generated.resources.about_quote_heart
import com.metrolist.shared.generated.resources.about_quote_life
import com.metrolist.shared.generated.resources.about_quote_notes
import com.metrolist.shared.generated.resources.about_quote_rhythm
import com.metrolist.shared.generated.resources.about_quote_words
import com.metrolist.shared.generated.resources.app_name
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.build_type_debug
import com.metrolist.shared.generated.resources.build_type_release
import com.metrolist.shared.generated.resources.devmode_already_active
import com.metrolist.shared.generated.resources.devtools_enabled
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.MetrolistIconsBrand
import com.metrolist.shared.ui.components.SurSargamSeasonalLogo
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.utils.toPolygonShape
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import com.metrolist.shared.utils.getAppArchitecture
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
private fun AppHeaderCard(
    logo: Painter,
    appName: String,
    version: String,
    architecture: String,
    isDebug: Boolean,
    onLogoClick: () -> Unit,
) {
    // Read the active Material theme directly so the tile follows live light/dark changes.
    val tileColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = tileColors.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .logoStripes(logo, tileColors.primary.copy(alpha = 0.08f))
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            Surface(
                onClick = onLogoClick,
                shape = RoundedCornerShape(28.dp),
                color = tileColors.primaryContainer,
                modifier = Modifier.size(112.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SurSargamSeasonalLogo(Modifier.fillMaxSize(), fitDecorations = true)
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = appName.ifBlank { stringResource(Res.string.app_name) },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = tileColors.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(12.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                InfoBadge(version, tileColors.surfaceContainerHighest, tileColors.onSurfaceVariant)
                InfoBadge(architecture, tileColors.surfaceContainerHighest, tileColors.onSurfaceVariant)
                InfoBadge(
                    stringResource(if (isDebug) Res.string.build_type_debug else Res.string.build_type_release),
                    tileColors.secondaryContainer,
                    tileColors.onSecondaryContainer,
                )
            }
        }
    }
}

private fun Modifier.logoStripes(
    logo: Painter,
    tint: Color,
): Modifier = drawWithCache {
    val iconSize = 20.dp.toPx()
    val columnSpacing = 36.dp.toPx()
    val rowSpacing = 56.dp.toPx()
    val colorFilter = ColorFilter.tint(tint, BlendMode.SrcIn)
    val reach = size.width + size.height
    onDrawBehind {
        clipRect {
            rotate(-45f) {
                var row = 0
                var y = center.y - reach
                while (y < center.y + reach) {
                    var x = center.x - reach + if (row % 2 == 0) 0f else columnSpacing / 2
                    while (x < center.x + reach) {
                        translate(x, y) {
                            with(logo) { draw(Size(iconSize, iconSize), colorFilter = colorFilter) }
                        }
                        x += columnSpacing
                    }
                    y += rowSpacing
                    row++
                }
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    logo: Painter,
    modifier: Modifier = Modifier,
    appName: String = "",
    version: String = BuildConfig.APP_VERSION,
    architecture: String = remember { getAppArchitecture().uppercase() },
    isDebug: Boolean = BuildConfig.DEBUG,
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    bottomInset: Dp = 0.dp,
    onNavigateBack: (() -> Unit)? = null,
    onOpenCommunityLink: ((AboutCommunityLink) -> Unit)? = null,
    onDevtoolsUnlocked: () -> Unit = {},
    onPlayFavoriteSong: ((videoId: String) -> Unit)? = null,
) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    var logoClickCount by rememberSaveable { mutableIntStateOf(0) }
    var devtoolsUnlocked by remember { mutableStateOf(Settings.shared.devtoolsUnlocked) }
    var showLicenses by rememberSaveable { mutableStateOf(false) }
    val aboutScrollState = rememberScrollState()
    var savedAboutScrollOffset by rememberSaveable { mutableIntStateOf(0) }
    var showCreatorProfile by rememberSaveable { mutableStateOf(false) }
    var showFavouriteSongDialog by rememberSaveable { mutableStateOf(false) }
    var quoteIndex by rememberSaveable { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val devtoolsEnabledMessage = stringResource(Res.string.devtools_enabled)
    val devmodeAlreadyActiveMessage = stringResource(Res.string.devmode_already_active)
    val quotes = listOf(
        stringResource(Res.string.about_quote_heart),
        stringResource(Res.string.about_quote_notes),
        stringResource(Res.string.about_quote_rhythm),
        stringResource(Res.string.about_quote_words),
        stringResource(Res.string.about_quote_life),
    )

    NavigationBackHandler(enabled = showLicenses || showCreatorProfile) {
        if (showCreatorProfile) showCreatorProfile = false else showLicenses = false
    }

    LaunchedEffect(showLicenses) {
        if (!showLicenses) aboutScrollState.scrollTo(savedAboutScrollOffset)
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(7_000)
            quoteIndex = (quoteIndex + 1) % quotes.size
        }
    }

    fun handleLogoClick() {
        if (devtoolsUnlocked) {
            coroutineScope.launch { snackbarHostState.showSnackbar(devmodeAlreadyActiveMessage) }
        } else if (++logoClickCount >= 3) {
            logoClickCount = 0
            devtoolsUnlocked = true
            Settings.shared.devtoolsUnlocked = true
            onDevtoolsUnlocked()
            coroutineScope.launch { snackbarHostState.showSnackbar(devtoolsEnabledMessage) }
        }
    }

    Scaffold(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            if (showLicenses) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Licences",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
            } else if (onNavigateBack != null) {
                TopAppBar(
                    title = {
                        Text(
                            text = "About SurSargam",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        Box(
                            modifier = Modifier.size(48.dp).aboutGlowClickable(shape = CircleShape) {
                                onNavigateBack()
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.back),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
            }
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = bottomInset),
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScrollWithDrag(aboutScrollState)
                .padding(contentPadding)
                .padding(bottom = bottomInset),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (showLicenses) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Project inspiration",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "SurSargam is an independently branded music app built on open-source foundations, with its own identity, design, and ongoing development.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.about_license_heading),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stringResource(Res.string.about_license_name),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                softWrap = true,
                            )
                        }
                    }
                }
            } else {
                AppHeaderCard(
                    logo = painterResource(Res.drawable.sursargam_cassette_logo),
                    appName = appName,
                    version = version,
                    architecture = architecture,
                    isDebug = isDebug,
                    onLogoClick = ::handleLogoClick,
                )

                SocialLinksRow(
                    onWebsite = { runCatching { uriHandler.openUri("https://savanjee-dev.github.io/sursargam-website/") } },
                    onTelegram = { runCatching { uriHandler.openUri("https://t.me/SurSargam_by_Savanjee") } },
                    onGitHub = { runCatching { uriHandler.openUri("https://github.com/savanjee-dev/Sargam") } },
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Text(
                        text = stringResource(Res.string.about_description),
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start,
                    )
                }

                AboutSectionHeading("Creator")

                CreatorCard(
                    colorScheme = colorScheme,
                    onClick = { showCreatorProfile = true },
                    onLongPress = { showFavouriteSongDialog = true },
                )

                ProfileActionButton(
                    text = "Sponsor Developer",
                    icon = MetrolistIconsBrand.BuyMeACoffee,
                    containerColor = colorScheme.primaryContainer,
                    contentColor = colorScheme.onPrimaryContainer,
                    onClick = {
                        runCatching {
                            uriHandler.openUri("upi://pay?pa=savansingh@kotakbank&pn=Savan%20Jee&cu=INR&tn=Support%20SurSargam")
                        }
                    },
                )

                ProfileActionButton(
                    text = "Open GitHub Profile",
                    icon = MetrolistIconsBrand.Github,
                    containerColor = colorScheme.secondaryContainer,
                    contentColor = colorScheme.onSecondaryContainer,
                    onClick = { runCatching { uriHandler.openUri("https://github.com/savanjee-dev") } },
                )

                AboutSectionHeading(stringResource(Res.string.about_contributors_title))
                ContributorsCard(showHeading = false)

                LicenseTile(onClick = {
                    savedAboutScrollOffset = aboutScrollState.value
                    showLicenses = true
                })

                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "“",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "A little inspiration",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Crossfade(
                                targetState = quotes[quoteIndex],
                                animationSpec = tween(durationMillis = 900),
                                label = "aboutQuoteFade",
                                modifier = Modifier.fillMaxWidth(),
                            ) { quote ->
                                Text(
                                    text = quote,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier.size(width = 22.dp, height = 2.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.outlineVariant),
                                )
                                Text(
                                    text = "♫",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Box(
                                    modifier = Modifier.size(width = 22.dp, height = 2.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.outlineVariant),
                                )
                            }
                            Text(
                                text = "A thought for every music lover",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ) {
                                    Text(
                                        text = "♫",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                Text(
                                    text = "SurSargam",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "Made with love for music",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Box(
                                modifier = Modifier.fillMaxWidth().height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            )
                            Text(
                                text = "Proudly made in India 🇮🇳",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "© 2027 SurSargam. All rights reserved.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreatorProfile) {
        CreatorProfileDialog(onDismiss = { showCreatorProfile = false })
    }
    if (showFavouriteSongDialog) {
        FavouriteSongDialog(
            onDismiss = { showFavouriteSongDialog = false },
            onPlay = {
                showFavouriteSongDialog = false
                onPlayFavoriteSong?.invoke("-DfKOSeD2Zk")
            },
        )
    }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)

@Composable
private fun Modifier.aboutGlowClickable(
    shape: Shape,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var tapPulseKey by remember { mutableIntStateOf(0) }
    var tapGlow by remember { mutableStateOf(false) }
    LaunchedEffect(tapPulseKey) {
        if (tapPulseKey > 0) {
            tapGlow = true
            delay(320)
            tapGlow = false
        }
    }
    val primaryGlowColor = MaterialTheme.colorScheme.primary
    val tertiaryGlowColor = MaterialTheme.colorScheme.tertiary
    val glowAlpha by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.17f
            tapGlow -> 0.13f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 150),
        label = "aboutTapGlow",
    )
    return this
        .clip(shape)
        .drawWithCache {
            val glowBrush = Brush.radialGradient(
                colors = listOf(
                    primaryGlowColor.copy(alpha = glowAlpha),
                    tertiaryGlowColor.copy(alpha = glowAlpha * 0.55f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.5f),
                radius = maxOf(size.width, size.height) * 1.12f,
            )
            onDrawWithContent {
                drawContent()
                if (glowAlpha > 0f) {
                    drawRect(brush = glowBrush)
                    drawRoundRect(
                        color = primaryGlowColor.copy(alpha = glowAlpha * 0.65f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                }
            }
        }
        .clickable(interactionSource = interactionSource, indication = null) {
            tapPulseKey++
            onClick()
        }
}

@Composable
internal fun contributorShape(contributor: AboutContributor): Shape =
    when (contributor.avatarShape) {
        AboutAvatarShape.COOKIE_4_SIDED -> MaterialShapes.Cookie4Sided.toPolygonShape()
        AboutAvatarShape.COOKIE_6_SIDED -> MaterialShapes.Cookie6Sided.toPolygonShape()
        AboutAvatarShape.COOKIE_9_SIDED -> MaterialShapes.Cookie9Sided.toPolygonShape()
        AboutAvatarShape.BURST -> MaterialShapes.Cookie12Sided.toPolygonShape()
        AboutAvatarShape.PUFFY_DIAMOND -> MaterialShapes.Cookie4Sided.toPolygonShape()
        AboutAvatarShape.SUNNY -> MaterialShapes.Cookie9Sided.toPolygonShape()
        AboutAvatarShape.GEM -> MaterialShapes.Cookie12Sided.toPolygonShape()
    }

@Composable
private fun AboutSectionHeading(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun ContributorsCard(showHeading: Boolean = true) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (showHeading) {
            Text(
                text = stringResource(Res.string.about_contributors_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
            )
        }
        Text(
            stringResource(Res.string.about_contributors_message),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ContributorCard(
                stringResource(Res.string.about_contributor_akshat_jha),
                MaterialShapes.Cookie4Sided.toPolygonShape(),
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.onPrimaryContainer,
                RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 5.dp, bottomEnd = 5.dp),
            )
            ContributorCard(
                stringResource(Res.string.about_contributor_jayshiv_chaudhary),
                MaterialShapes.Cookie6Sided.toPolygonShape(),
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.onSecondaryContainer,
                RoundedCornerShape(5.dp),
            )
            ContributorCard(
                stringResource(Res.string.about_contributor_akash),
                MaterialShapes.Cookie9Sided.toPolygonShape(),
                MaterialTheme.colorScheme.tertiaryContainer,
                MaterialTheme.colorScheme.onTertiaryContainer,
                RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            )
        }
    }
}

@Composable
private fun ContributorCard(
    name: String,
    avatarShape: Shape,
    avatarColor: Color,
    avatarContentColor: Color,
    tileShape: Shape,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = tileShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = avatarShape,
                color = avatarColor,
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        name.trim().take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = avatarContentColor,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    stringResource(Res.string.about_contributor_role),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DonateButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp).widthIn(min = 148.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Icon(
                MetrolistIcons.Outlined.HandCoins,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                stringResource(Res.string.about_donate),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun CreatorCard(
    colorScheme: ColorScheme,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val shapeTransition = rememberInfiniteTransition(label = "creatorAvatarShape")
    val avatarRotation by shapeTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "creatorAvatarRotation",
    )
    val avatarShape = MaterialShapes.Cookie9Sided.toPolygonShape()
    Card(
        modifier = Modifier.fillMaxWidth().pointerInput(onClick, onLongPress) {
            detectTapGestures(
                onTap = { onClick() },
                onLongPress = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                },
            )
        },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .drawWithCache {
                        val outline = avatarShape.createOutline(size, layoutDirection, this)
                        val shapePath = when (outline) {
                            is Outline.Generic -> outline.path
                            is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
                            is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
                        }
                        onDrawBehind {
                            rotate(avatarRotation) {
                                drawPath(shapePath, colorScheme.primaryContainer)
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                // The original decorative shape rotates in place; the portrait stays still.
                Image(
                    painter = painterResource(Res.drawable.developer_photo),
                    contentDescription = "Savan Jee",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "CREATOR & LEAD DEVELOPER",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant,
                )
                Text(
                    "Savan Jee",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                Text(
                    "The person behind SurSargam",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                MetrolistIcons.Outlined.ChevronRight,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
            )
        }
    }
}


@Composable
private fun CreatorProfileDialog(onDismiss: () -> Unit) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { expanded = true }
    val scale by animateFloatAsState(
        targetValue = if (expanded) 1f else 0.94f,
        animationSpec = tween(durationMillis = 280),
        label = "creatorProfileExpand",
    )
    val alpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "creatorProfileFade",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .heightIn(max = 760.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                },
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScrollWithDrag(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "×",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Image(
                    painter = painterResource(Res.drawable.developer_photo),
                    contentDescription = "Savan Jee",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(22.dp)),
                )
                Text(
                    "CREATOR · LEAD DEVELOPER",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Savan Jee",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "The person behind SurSargam.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "The story behind SurSargam",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "Savan Jee is the creator and lead developer of SurSargam, guiding its development and shaping the experience behind the project. Built around a vision of making music listening simple, personal and enjoyable, SurSargam reflects his interest in bringing thoughtful design and software together.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AboutInfoRow("GitHub", "View the SurSargam source repository") {
                    runCatching { uriHandler.openUri("https://github.com/savanjee-dev/Sargam") }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "A personal note",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "“I created SurSargam with the idea of building something meaningful—not just an application, but a music experience that I can continuously improve with care, creativity and dedication.”",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavouriteSongDialog(
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = MaterialShapes.Cookie9Sided.toPolygonShape(),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(76.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            MetrolistIcons.Outlined.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(38.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
                Text(
                    "😊 Do you want to play Savan Jee's favourite song?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "A little music recommendation from the creator.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        MetrolistIcons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(23.dp),
                    )
                    Spacer(Modifier.size(9.dp))
                    Text("Play favourite song", style = MaterialTheme.typography.titleSmall)
                }
                TextButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Text("Not now")
                }
            }
        }
    }
}

@Composable
private fun SocialLinksRow(
    onWebsite: () -> Unit,
    onTelegram: () -> Unit,
    onGitHub: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SocialLinkButton(
            "Website",
            MetrolistIcons.Outlined.Language,
            RoundedCornerShape(topStart = 30.dp, bottomStart = 30.dp, topEnd = 12.dp, bottomEnd = 12.dp),
            Modifier.weight(1f),
            onWebsite,
        )
        SocialLinkButton(
            "Telegram",
            MetrolistIconsBrand.Telegram,
            RoundedCornerShape(12.dp),
            Modifier.weight(1f),
            onTelegram,
        )
        SocialLinkButton(
            "GitHub",
            MetrolistIconsBrand.Github,
            RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = 30.dp, bottomEnd = 30.dp),
            Modifier.weight(1f),
            onGitHub,
        )
    }
}

@Composable
private fun SocialLinkButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxHeight().heightIn(min = 80.dp).aboutGlowClickable(shape, onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            icon?.let { socialIcon ->
                Icon(socialIcon, contentDescription = null, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ProfileActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(48.dp)
            .aboutGlowClickable(RoundedCornerShape(28.dp), onClick),
        shape = RoundedCornerShape(28.dp),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon?.let {
                Icon(it, contentDescription = null, modifier = Modifier.size(21.dp))
                Spacer(Modifier.size(8.dp))
            }
            Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun LicenseTile(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth()
            .aboutGlowClickable(RoundedCornerShape(26.dp), onClick),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.32f),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                MetrolistIcons.Outlined.Description,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.tertiary,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    stringResource(Res.string.about_licenses_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(Res.string.about_licenses_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(MetrolistIcons.Outlined.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AboutInfoRow(title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.aboutGlowClickable(shape = RoundedCornerShape(16.dp), onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onClick != null) Icon(MetrolistIcons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InfoBadge(
    label: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(shape = RoundedCornerShape(20.dp), color = containerColor, contentColor = contentColor) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
