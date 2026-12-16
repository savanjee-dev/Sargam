package com.metrolist.android

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.os.Trace
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.lifecycleScope
import com.metrolist.android.deviceconnect.AndroidDeviceConnect
import com.metrolist.android.display.applyRefreshRatePreference
import com.metrolist.android.listentogether.AndroidListenTogetherManager
import com.metrolist.android.locale.AppLocale
import com.metrolist.android.onboarding.OnboardingDestination
import com.metrolist.android.onboarding.OnboardingScreen
import com.metrolist.android.playback.PlayerConnection
import com.metrolist.android.playback.playbackAudioQuality
import com.metrolist.android.playback.prefetchIncomingAudio
import com.metrolist.android.playback.resolveIncomingPlaybackSong
import com.metrolist.android.playback.toAndroidContentHints
import com.metrolist.android.ui.IncomingDestination
import com.metrolist.android.ui.MetrolistApp
import com.metrolist.android.ui.screens.settings.DiscordLoginFlow
import com.metrolist.android.ui.theme.MetrolistTheme
import com.metrolist.android.ui.toIncomingDestination
import com.metrolist.android.utils.CrashHandler
import com.metrolist.android.utils.isAndroidTv
import com.metrolist.innertubex.extraction.TokenProvider
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.LibraryFilterType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.defaultOpenTabRoot
import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.state.applyContentRegion
import com.metrolist.shared.ui.LocalIsInPipMode
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.LocalDecorativeAnimationInterval
import com.metrolist.shared.ui.components.LocalVisualWorkActive
import com.metrolist.shared.ui.theme.appearanceDensity
import com.metrolist.shared.youtube.playback.AndroidTokenProvider
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import com.metrolist.shared.youtube.playback.StreamResolver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

@Composable
private fun SurSargamBrandSplash(onFinished: () -> Unit) {
    val background = Color(0xFF080B18)
    val logoScale = remember { Animatable(0.88f) }
    val contentAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }
    val exitTranslationY = remember { Animatable(0f) }
    val motion = rememberInfiniteTransition(label = "surSargamSoundscape")
    val flow by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(
                    durationMillis = 7200,
                    easing = androidx.compose.animation.core.LinearEasing,
                ),
            ),
        label = "soundscapeFlow",
    )
    val shimmer by motion.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.08f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
            ),
        label = "soundscapeShimmer",
    )

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            1f,
            animationSpec = tween(720, easing = FastOutSlowInEasing),
        )
        contentAlpha.animateTo(1f, animationSpec = tween(420))
        delay(1450)
        coroutineScope {
            launch {
                exitAlpha.animateTo(
                    0f,
                    animationSpec = tween(420, easing = FastOutSlowInEasing),
                )
            }
            launch {
                exitScale.animateTo(
                    1.025f,
                    animationSpec = tween(420, easing = FastOutSlowInEasing),
                )
            }
            launch {
                exitTranslationY.animateTo(
                    -28f,
                    animationSpec = tween(420, easing = FastOutSlowInEasing),
                )
            }
        }
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
                translationY = exitTranslationY.value
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF080B18),
                        Color(0xFF11152B),
                        Color(0xFF090D1C),
                        Color(0xFF080B18),
                    ),
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A91A8).copy(alpha = 0.25f * shimmer),
                        Color.Transparent,
                    ),
                    center = androidx.compose.ui.geometry.Offset(
                        size.width * (0.16f + flow * 0.12f),
                        size.height * 0.28f,
                    ),
                    radius = size.minDimension * 0.78f,
                ),
                radius = size.minDimension * 0.78f,
                center = androidx.compose.ui.geometry.Offset(
                    size.width * (0.16f + flow * 0.12f),
                    size.height * 0.28f,
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFB13F91).copy(alpha = 0.20f * shimmer),
                        Color.Transparent,
                    ),
                    center = androidx.compose.ui.geometry.Offset(
                        size.width * (0.86f - flow * 0.10f),
                        size.height * 0.70f,
                    ),
                    radius = size.minDimension * 0.72f,
                ),
                radius = size.minDimension * 0.72f,
                center = androidx.compose.ui.geometry.Offset(
                    size.width * (0.86f - flow * 0.10f),
                    size.height * 0.70f,
                ),
            )
            val ribbonColors = listOf(
                Color(0xFF49D8D0).copy(alpha = 0.54f),
                Color(0xFF688BFF).copy(alpha = 0.42f),
                Color(0xFFD66BC2).copy(alpha = 0.34f),
            )
            repeat(3) { index ->
                val offset = index * 0.105f
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(-size.width * 0.12f, size.height * (0.34f + offset))
                    cubicTo(
                        size.width * (0.28f + flow * 0.10f),
                        size.height * (0.12f + offset),
                        size.width * (0.58f - flow * 0.08f),
                        size.height * (0.56f + offset),
                        size.width * 1.12f,
                        size.height * (0.30f + offset),
                    )
                }
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(ribbonColors),
                    style = Stroke(width = (1.2f + index * 0.55f).dp.toPx()),
                )
            }
            repeat(22) { index ->
                val drift = if (index % 2 == 0) 0.12f else -0.08f
                val x = ((index * 0.173f + flow * drift) % 1f) * size.width
                val y = ((index * 0.317f) % 1f) * size.height
                val radius = (1.1f + (index % 3) * 0.55f).dp.toPx()
                drawCircle(
                    color = if (index % 3 == 0) {
                        Color(0xFF75E7E0).copy(alpha = 0.48f)
                    } else {
                        Color.White.copy(alpha = 0.24f)
                    },
                    radius = radius,
                    center = androidx.compose.ui.geometry.Offset(x, y),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.graphicsLayer {
                scaleX = logoScale.value
                scaleY = logoScale.value
            },
        ) {
            Box(
                modifier = Modifier.size(190.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF68DCD5).copy(alpha = 0.17f * shimmer),
                                Color(0xFF8C69D8).copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                        ),
                        radius = size.minDimension * 0.49f,
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = size.minDimension * 0.43f,
                        style = Stroke(width = 0.7.dp.toPx()),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .background(Color(0xFF111A2B), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(com.metrolist.android.R.drawable.ic_launcher_foreground),
                        contentDescription = "SurSargam",
                        modifier = Modifier.size(108.dp),
                    )
                }
            }
            Text(
                text = "SurSargam.",
                style = TextStyle(
                    fontSize = 29.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                ),
                color = Color.White,
                modifier = Modifier.graphicsLayer { alpha = contentAlpha.value },
            )
            Text(
                text = "A world in every note.",
                style = TextStyle(
                    fontSize = 13.sp,
                    letterSpacing = 2.1.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = Color(0xFFB8C7D9),
                modifier = Modifier.graphicsLayer { alpha = contentAlpha.value * 0.82f },
            )
        }
    }
}
internal class NavigationRestorationViewModel(
    private val savedState: SavedStateHandle,
) : ViewModel() {
    val saveKey: String =
        savedState.get<String>("navigationSaveKey") ?: UUID.randomUUID().toString().also {
            savedState["navigationSaveKey"] = it
        }

    fun shouldResetLibraryFilter(defaultOpenTab: String): Boolean {
        val freshStart = savedState.get<Boolean>("contentStarted") != true
        savedState["contentStarted"] = true
        return freshStart && defaultOpenTabRoot(defaultOpenTab) == "LIBRARY"
    }
}

class MainActivity : ComponentActivity() {
    companion object {
        const val ACTION_SEARCH = "com.metrolist.music.action.SEARCH"
        const val ACTION_PLAYLIST_IMPORT = "com.metrolist.music.action.PLAYLIST_IMPORT"
        const val EXTRA_IMPORT_RESULT_MESSAGE = "import_result_message"
        const val ACTION_DOWNLOADS = "com.metrolist.music.action.DOWNLOADS"
        const val ACTION_LISTEN_TOGETHER = "com.metrolist.music.action.LISTEN_TOGETHER"
        const val ACTION_LIBRARY = "com.metrolist.music.action.LIBRARY"
        const val ACTION_UPDATES = "com.metrolist.music.action.UPDATES"
        const val EXTRA_UPDATE_INSTALL_ERROR = "update_install_error"
        const val EXTRA_UPDATE_INSTALL_ATTEMPT = "update_install_attempt"
        const val ACTION_LOGIN = "com.metrolist.music.action.LOGIN"
        const val ACTION_BACKUP_RESTORE = "com.metrolist.music.action.BACKUP_RESTORE"
        const val ACTION_RECOGNITION = "com.metrolist.music.action.RECOGNITION"
        const val ACTION_LASTFM = "com.metrolist.music.action.LASTFM"
        const val ACTION_OPEN_WIDGET_TARGET = "com.metrolist.music.action.OPEN_WIDGET_TARGET"
        const val EXTRA_WIDGET_TARGET_TYPE = "widget_target_type"
        const val EXTRA_WIDGET_TARGET_ID = "widget_target_id"
    }

    override fun attachBaseContext(newBase: Context) {
        val recovery = (newBase.applicationContext as App).recovery
        var context = newBase
        recovery.run { context = AppLocale.wrap(newBase) }
        super.attachBaseContext(context)
    }

    private val incomingIntentState = mutableStateOf<Intent?>(null)
    private var incomingPlaybackSong: Deferred<SongItem>? = null
    private val isInPipModeState = mutableStateOf(false)
    private val navigationRestoration: NavigationRestorationViewModel by viewModels()
    private lateinit var startupPresentation: StartupPresentation
    private var startupTraceOpen = false

    // Startup tracing must work before the debug Timber tree is installed.
    @SuppressLint("LogNotTimber")
    override fun onCreate(savedInstanceState: Bundle?) {
        val app = application as App
        val recovery = app.recovery
        val startedAt = SystemClock.elapsedRealtime()
        startupPresentation = StartupPresentation(startedAt)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Trace.beginAsyncSection("Metrolist.startup.firstFrame", hashCode())
            startupTraceOpen = true
        }
        var splashReleased = false
        try {
            installSplashScreen().setKeepOnScreenCondition {
                val now = SystemClock.elapsedRealtime()
                val keep = startupPresentation.keepSplash(now, app.startup.isReady, recovery.isRecovering, app.restoringBackup)
                if (!keep && !splashReleased) {
                    splashReleased = true
                    endStartupTrace()
                    Log.i(
                        "MetrolistStartup",
                        "splash released elapsedMs=${now - startedAt} home=${startupPresentation.homeRequired} " +
                            "cacheReady=${startupPresentation.homeCacheReady} avatarReady=${startupPresentation.avatarReady} " +
                            "recovery=${recovery.isRecovering} restore=${app.restoringBackup}",
                    )
                }
                keep
            }
        } catch (error: Throwable) {
            recovery.capture(error)
        }
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            recovery.report.collect { id -> if (id != null) showStartupRecovery() }
        }
        recovery.run { initializeActivity(savedInstanceState) }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) showStartupRecovery()
    }

    private fun showStartupRecovery() {
        val id = (application as App).recovery.claimReport(window.decorView.hasWindowFocus()) ?: return
        CrashHandler.launch(this, id, terminateAfterHandoff = true)
        finish()
    }

    private fun initializeActivity(savedInstanceState: Bundle?) {
        val app = application as App
        val waitingForRestore = app.restoringBackup

        @Suppress("DEPRECATION")
        val pendingIntent =
            if (savedInstanceState?.containsKey("incomingIntent") == true) {
                savedInstanceState.getParcelable<Intent>("incomingIntent")
            } else {
                intent
            }
        incomingIntentState.value = pendingIntent
        setIntent(pendingIntent ?: Intent(this, MainActivity::class.java))
        isInPipModeState.value = isInPictureInPictureMode
        WindowCompat.enableEdgeToEdge(window)
        val lightSystemBars = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK != Configuration.UI_MODE_NIGHT_YES
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = lightSystemBars
            isAppearanceLightNavigationBars = lightSystemBars
        }
        if (waitingForRestore) {
            setContent {
                MaterialTheme {
                    Surface(Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
                        ) {
                            @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                            CircularWavyProgressIndicator()
                            Text(stringResource(R.string.restore_in_progress))
                        }
                    }
                }
            }
        }
        // Main.immediate can deadlock Compose resource loading inside the startup completion event loop.
        lifecycleScope.launch(Dispatchers.Main) {
            if (!awaitStartup()) return@launch
            app.recovery.run {
                if (waitingForRestore) {
                    recreate()
                    return@run
                }
                consumeDiscordCallback(intent)
                app.restoreDeviceConnectIfEnabled()
                prepareIncomingPlayback()
                showContent()
            }
        }
    }

    private fun prepareIncomingPlayback() {
        if (!(application as App).onboardingManager.isComplete) return
        val destination = incomingIntentState.value?.toIncomingDestination() as? IncomingDestination.PlayVideo ?: return
        GlobalYouTube.applyContentRegion(
            contentCountry = Settings.shared.contentCountry,
            contentLanguage = Settings.shared.contentLanguage,
            systemLocale = AppLocale.systemLocale(this),
        )
        lifecycleScope.launch {
            (get<TokenProvider>() as? AndroidTokenProvider)?.prewarm()
        }
        get<PlayerConnection>().ensureConnected()
        incomingPlaybackSong =
            lifecycleScope.async(Dispatchers.IO) {
                val song =
                    resolveIncomingPlaybackSong(
                        videoId = destination.videoId,
                        fallbackArtist = getString(R.string.youtube_music),
                        loadMetadata = GlobalYouTubeRepository.instance::getSongMetadata,
                        loadPlayerInformation = GlobalYouTubeRepository.instance::getSongPlayerInformation,
                    )
                prefetchIncomingAudio(
                    song = song,
                    wantVideo = Settings.shared.videoViewerVisible,
                    canPlayLocally =
                        PlaybackNetworkStateStore.current.connected &&
                            !AndroidListenTogetherManager.isGuestPlaybackLocked && !AndroidDeviceConnect.manager.remote.isActive,
                ) { source ->
                    get<StreamResolver>().resolve(
                        source.id,
                        source.toAndroidContentHints(wantVideo = false),
                        playbackAudioQuality(),
                        sourceSong = source,
                    )
                }
                song
            }
    }

    private fun showContent() {
        if (navigationRestoration.shouldResetLibraryFilter(Settings.shared.defaultOpenTab)) {
            Settings.shared.libraryFilter = LibraryFilterType.DEFAULT
        }
        setContent {
            val refreshRateMode = Settings.shared.androidRefreshRateMode
            LaunchedEffect(refreshRateMode) {
                this@MainActivity.applyRefreshRatePreference(refreshRateMode)
            }
            val systemDensity = LocalDensity.current
            val windowSize = LocalWindowInfo.current.containerDpSize
            val safeInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout)
            val direction = LocalLayoutDirection.current
            val contentWidth =
                windowSize.width.value -
                    (safeInsets.getLeft(systemDensity, direction) + safeInsets.getRight(systemDensity, direction)) / systemDensity.density
            val density =
                appearanceDensity(
                    systemDensity = systemDensity,
                    smallestDimensionDp = minOf(windowSize.width, windowSize.height).value,
                    enableLandscapeScaling = Settings.shared.enableLandscapeScaling,
                    userDensityScale = Settings.shared.densityScaleFactor,
                    availableWidthDp = contentWidth,
                )
            val systemViewConfiguration = LocalViewConfiguration.current
            val touchTargetScale = (systemDensity.density / density.density).coerceAtLeast(1f)
            val viewConfiguration =
                remember(systemViewConfiguration, touchTargetScale) {
                    object : ViewConfiguration by systemViewConfiguration {
                        override val minimumTouchTargetSize = systemViewConfiguration.minimumTouchTargetSize * touchTargetScale
                    }
                }
            val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
            val windowFocused = LocalWindowInfo.current.isWindowFocused
            val visualWorkActive = remember { MutableStateFlow(lifecycleState.isAtLeast(Lifecycle.State.STARTED)) }
            SideEffect {
                visualWorkActive.value = lifecycleState.isAtLeast(Lifecycle.State.STARTED)
            }
            CompositionLocalProvider(
                LocalStartupPresentation provides startupPresentation,
                LocalViewConfiguration provides viewConfiguration,
                LocalMinimumInteractiveComponentSize provides LocalMinimumInteractiveComponentSize.current * touchTargetScale,
                LocalIsInPipMode provides isInPipModeState.value,
                LocalDensity provides density,
                LocalVisualWorkActive provides visualWorkActive,
                LocalDecorativeAnimationInterval provides if (windowFocused) 50.milliseconds else 200.milliseconds,
            ) {
                val app = application as App
                var onboardingComplete by remember { mutableStateOf(app.onboardingManager.isComplete) }
                var showBrandSplash by remember { mutableStateOf(app.onboardingManager.isComplete) }
                Box(Modifier.fillMaxSize().onGloballyPositioned { startupPresentation.contentLaidOut = true }) {
                    if (onboardingComplete) {
                        MetrolistApp(
                            navigationSaveKey = navigationRestoration.saveKey,
                            incomingIntent = incomingIntentState.value,
                            incomingPlaybackSong = incomingPlaybackSong,
                            onExitApp = ::exitApp,
                            onIncomingIntentConsumed = { consumed ->
                                if (incomingIntentState.value === consumed) {
                                    incomingIntentState.value = null
                                    setIntent(Intent(this@MainActivity, MainActivity::class.java))
                                }
                            },
                        )
                    } else {
                        val tvDevice = remember { isAndroidTv() }
                        CompositionLocalProvider(LocalIsTv provides tvDevice) {
                            MetrolistTheme {
                                OnboardingScreen(
                                    migration = app.legacyInstallMigration,
                                    hasLegacyInstallationOverride = app.hadLegacyInstallationAtStartup,
                                    onComplete = { sendCrashReports, destination ->
                                        app.completeOnboarding(sendCrashReports)
                                        incomingIntentState.value =
                                            when (destination) {
                                                OnboardingDestination.HOME -> incomingIntentState.value
                                                OnboardingDestination.LOGIN -> Intent(ACTION_LOGIN)
                                                OnboardingDestination.BACKUP_RESTORE -> Intent(ACTION_BACKUP_RESTORE)
                                            }
                                        prepareIncomingPlayback()
                                        onboardingComplete = true
                                    },
                                )
                            }
                        }
                    }
                    if (showBrandSplash) {
                        SurSargamBrandSplash(onFinished = { showBrandSplash = false })
                    }
                }
            }
        }
    }

    private fun endStartupTrace() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && startupTraceOpen) {
            Trace.endAsyncSection("Metrolist.startup.firstFrame", hashCode())
            startupTraceOpen = false
        }
    }

    override fun onDestroy() {
        endStartupTrace()
        super.onDestroy()
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipModeState.value = isInPictureInPictureMode
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putParcelable("incomingIntent", incomingIntentState.value)
        super.onSaveInstanceState(outState)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        incomingPlaybackSong?.cancel()
        incomingPlaybackSong = null
        setIntent(intent)
        incomingIntentState.value = intent
        lifecycleScope.launch {
            if (!awaitStartup()) return@launch
            (application as App).recovery.run { consumeDiscordCallback(intent) }
        }
    }

    private suspend fun awaitStartup(): Boolean {
        val app = application as App
        if (app.recovery.isRecovering) return false
        return try {
            app.startup.await()
            !app.recovery.isRecovering
        } catch (error: Throwable) {
            if (error !is CancellationException) app.recovery.capture(error)
            false
        }
    }

    private fun consumeDiscordCallback(callback: Intent) {
        if (DiscordLoginFlow.handleCallback(callback) && intent === callback) {
            incomingIntentState.value = null
            setIntent(Intent(this, MainActivity::class.java))
        }
    }
}
