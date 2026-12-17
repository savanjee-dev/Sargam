/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.BuildConfig
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.developer_photo
import com.metrolist.shared.generated.resources.logo_foreground
import com.metrolist.shared.generated.resources.about_creator_name
import com.metrolist.shared.generated.resources.about_creator_role
import com.metrolist.shared.generated.resources.about_creator_title
import com.metrolist.shared.generated.resources.about_description
import com.metrolist.shared.generated.resources.about_license_heading
import com.metrolist.shared.generated.resources.about_license_name
import com.metrolist.shared.generated.resources.about_licenses_subtitle
import com.metrolist.shared.generated.resources.about_licenses_title
import com.metrolist.shared.generated.resources.about_quote_heart
import com.metrolist.shared.generated.resources.about_quote_life
import com.metrolist.shared.generated.resources.about_quote_notes
import com.metrolist.shared.generated.resources.about_quote_rhythm
import com.metrolist.shared.generated.resources.about_quote_words
import com.metrolist.shared.generated.resources.about_tagline
import com.metrolist.shared.generated.resources.app_name
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.build_type_debug
import com.metrolist.shared.generated.resources.build_type_release
import com.metrolist.shared.generated.resources.devmode_already_active
import com.metrolist.shared.generated.resources.devtools_enabled
import com.metrolist.shared.generated.resources.metro_easter_egg_disabled
import com.metrolist.shared.generated.resources.metro_easter_egg_enabled
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.ui.components.CollapsingTopAppBar
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.settings.LocalSettingsNestedBackHandler
import com.metrolist.shared.ui.sound.playMetroHonk
import com.metrolist.shared.ui.utils.toPolygonShape
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import com.metrolist.shared.utils.getAppArchitecture
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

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
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val nestedBackHandler = LocalSettingsNestedBackHandler.current
    var logoClickCount by rememberSaveable { mutableIntStateOf(0) }
    var creatorTapCount by rememberSaveable { mutableIntStateOf(0) }
    var devtoolsUnlocked by remember { mutableStateOf(Settings.shared.devtoolsUnlocked) }
    var showLicenses by rememberSaveable { mutableStateOf(false) }
    var quoteIndex by rememberSaveable { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val devtoolsEnabledMessage = stringResource(Res.string.devtools_enabled)
    val devmodeAlreadyActiveMessage = stringResource(Res.string.devmode_already_active)
    val metroEnabledMessage = stringResource(Res.string.metro_easter_egg_enabled)
    val metroDisabledMessage = stringResource(Res.string.metro_easter_egg_disabled)
    val quotes = listOf(
        stringResource(Res.string.about_quote_heart),
        stringResource(Res.string.about_quote_notes),
        stringResource(Res.string.about_quote_rhythm),
        stringResource(Res.string.about_quote_words),
        stringResource(Res.string.about_quote_life),
    )

    NavigationBackHandler(enabled = showLicenses) {
        showLicenses = false
    }

    DisposableEffect(showLicenses, nestedBackHandler) {
        nestedBackHandler?.handler =
            if (showLicenses) {
                {
                    showLicenses = false
                    true
                }
            } else {
                null
            }
        onDispose { nestedBackHandler?.handler = null }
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

    fun handleCreatorTap() {
        if (++creatorTapCount >= 7) {
            creatorTapCount = 0
            val enableMetro = Settings.shared.sliderStyle != SliderStyle.METRO
            Settings.shared.sliderStyle = if (enableMetro) SliderStyle.METRO else SliderStyle.DEFAULT
            Settings.shared.metroEasterEggUnlocked = true
            if (enableMetro) playMetroHonk()
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(if (enableMetro) metroEnabledMessage else metroDisabledMessage)
            }
        }
    }

    val sharedAboutBackground = Brush.linearGradient(
        colors = listOf(
            Color(0xFF101827),
            Color(0xFF142C45),
            Color(0xFF202044),
            Color(0xFF182F3B),
            Color(0xFF101827),
        ),
    )

    Scaffold(
        modifier = (if (onNavigateBack != null) modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else modifier)
            .background(if (showLicenses) SolidColor(MaterialTheme.colorScheme.background) else sharedAboutBackground),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            if (onNavigateBack != null || showLicenses) {
                TopAppBar(
                    title = {
                        if (showLicenses) Text(stringResource(Res.string.about_licenses_title))
                    },
                    navigationIcon = {
                        if (onNavigateBack != null) {
                            IconButton(
                                onClick = {
                                    if (showLicenses) showLicenses = false else onNavigateBack()
                                },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(Res.string.back),
                                )
                            }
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
                .verticalScrollWithDrag(rememberScrollState())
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
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(Res.string.about_license_heading),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = stringResource(Res.string.about_license_name),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            } else {
                AppHeaderCard(
                    logo = painterResource(Res.drawable.logo_foreground),
                    appName = appName,
                    version = version,
                    architecture = architecture,
                    isDebug = isDebug,
                    colorScheme = colorScheme,
                    onLogoClick = ::handleLogoClick,
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                ) {
                    Text(
                        text = stringResource(Res.string.about_description),
                        modifier = Modifier.fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Color(0xFF174B58), Color(0xFF253B68), Color(0xFF44336C))))
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFEAF7FF),
                        textAlign = TextAlign.Center,
                    )
                }

                CreatorCard(
                    colorScheme = colorScheme,
                    onClick = {
                        handleCreatorTap()
                        runCatching { uriHandler.openUri("https://github.com/savanjee-dev/Sargam") }
                    },
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLicenses = true },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Color(0xFF57365F), Color(0xFF8B426C), Color(0xFF744D3C))))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            MetrolistIcons.Outlined.Info,
                            contentDescription = null,
                            tint = Color(0xFFFFD4A6),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(Res.string.about_licenses_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Text(
                                stringResource(Res.string.about_licenses_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFE5D4),
                            )
                        }
                        Icon(
                            MetrolistIcons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFFFD4A6),
                        )
                    }
                }

                Crossfade(
                    targetState = quotes[quoteIndex],
                    animationSpec = tween(durationMillis = 900),
                    label = "aboutQuoteFade",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                ) { quote ->
                    Text(
                        text = quote,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.82f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
private fun CreatorCard(
    colorScheme: ColorScheme,
    onClick: () -> Unit,
) {
    val photoMotion = rememberInfiniteTransition(label = "creatorPhotoColourMotion")
    val photoDrift by photoMotion.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(9_000), repeatMode = RepeatMode.Reverse),
        label = "creatorPhotoColourDrift",
    )
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box {
            Image(
                painter = painterResource(Res.drawable.developer_photo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer {
                        alpha = 0.42f
                        translationX = photoDrift
                        scaleX = 1.18f
                        scaleY = 1.18f
                    }
                    .blur(30.dp),
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.linearGradient(
                        listOf(
                            Color(0x66311D37),
                            Color(0x55412A35),
                            Color(0x663A2B22),
                        ),
                    ),
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
            Image(
                painter = painterResource(Res.drawable.developer_photo),
                contentDescription = "Savan Jee",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 58.dp, height = 88.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(Res.string.about_creator_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFBCEBFF),
                )
                Text(
                    stringResource(Res.string.about_creator_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Text(
                    stringResource(Res.string.about_creator_role),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE0D9FF),
                )
            }
            Icon(
                MetrolistIcons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFD7C9FF),
            )
            }
        }
    }
}

@Composable
private fun AppHeaderCard(
    logo: Painter,
    appName: String,
    version: String,
    architecture: String,
    isDebug: Boolean,
    colorScheme: ColorScheme,
    onLogoClick: () -> Unit,
) {
    val gradientMotion = rememberInfiniteTransition(label = "aboutHeaderGradient")
    val gradientProgress by gradientMotion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14_000), repeatMode = RepeatMode.Reverse),
        label = "aboutHeaderGradientProgress",
    )
    val tileMotion = rememberInfiniteTransition(label = "aboutTileMotion")
    val tileOffset by tileMotion.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(3_800), repeatMode = RepeatMode.Reverse),
        label = "aboutTileOffset",
    )
    val headerColors = listOf(
        Color(0xFF00DFFF),
        Color(0xFFA64DFF),
        Color(0xFFE94DB4),
        Color(0xFFFF6A75),
        Color(0xFFFFB84D),
    )
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth().offset(y = tileOffset.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = headerColors,
                        start = Offset(gradientProgress * 360f, 0f),
                        end = Offset(1_000f, 1_100f),
                    ),
                )
                .logoStripes(logo, Color.White.copy(alpha = 0.07f))
                .padding(horizontal = 24.dp, vertical = 26.dp),
        ) {
            Text(
                text = "♫   ♪   ♬   ♪   ♫",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.58f),
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                onClick = onLogoClick,
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.18f),
                contentColor = Color.White,
                modifier = Modifier.size(104.dp),
            ) {
                Image(
                    painter = logo,
                    contentDescription = stringResource(Res.string.app_name),
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = appName.ifBlank { stringResource(Res.string.app_name) },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.about_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                InfoBadge(version, Color.White.copy(alpha = 0.18f), Color.White)
                InfoBadge(architecture, Color.White.copy(alpha = 0.18f), Color.White)
                InfoBadge(
                    stringResource(if (isDebug) Res.string.build_type_debug else Res.string.build_type_release),
                    Color.White.copy(alpha = 0.24f),
                    Color.White,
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
