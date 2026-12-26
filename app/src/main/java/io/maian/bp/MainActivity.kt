package io.maian.bp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import io.maian.bp.data.AppSettings
import io.maian.bp.data.BpRecord
import io.maian.bp.domain.SampleData
import io.maian.bp.reminders.BpReminderScheduler
import io.maian.bp.reminders.BpReminderWorker
import io.maian.bp.ui.screens.HistoryScreen
import io.maian.bp.ui.screens.HomeScreen
import io.maian.bp.ui.screens.SettingsScreen
import io.maian.bp.ui.screens.TrendsScreen
import io.maian.bp.ui.sheets.DetailSheet
import io.maian.bp.ui.sheets.EntryKeypadSheet
import io.maian.bp.ui.sheets.ExportSheet
import io.maian.bp.ui.sheets.ScanSheet
import io.maian.bp.ui.theme.LocalMaiAnColors
import io.maian.bp.ui.theme.MaiAnTheme
import kotlinx.coroutines.launch

private enum class AppTab(val title: String) {
    HOME("概览"),
    TRENDS("趋势"),
    HISTORY("记录"),
    SETTINGS("设置")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MaiAnApp
        val startWithEntry = intent?.getBooleanExtra(BpReminderWorker.EXTRA_OPEN_ENTRY, false) == true

        setContent {
            val settings by app.settingsStore.settings.collectAsState(initial = AppSettings())
            val records by app.database.bpDao().observeAll().collectAsState(initial = emptyList())

            MaiAnTheme(
                palette = settings.palette,
                darkModePref = settings.darkMode,
                dynamicColor = settings.dynamicColor
            ) {
                MaiAnRoot(
                    app = app,
                    settings = settings,
                    records = records,
                    openEntryInitially = startWithEntry
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaiAnRoot(
    app: MaiAnApp,
    settings: AppSettings,
    records: List<BpRecord>,
    openEntryInitially: Boolean
) {
    val extra = LocalMaiAnColors.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var tab by remember { mutableStateOf(AppTab.HOME) }
    var showEntry by remember { mutableStateOf(openEntryInitially) }
    var editingRecord by remember { mutableStateOf<BpRecord?>(null) }
    var prefillSys by remember { mutableStateOf<Int?>(null) }
    var prefillDia by remember { mutableStateOf<Int?>(null) }
    var prefillPulse by remember { mutableStateOf<Int?>(null) }
    var prefillSource by remember { mutableStateOf(BpRecord.SOURCE_MANUAL) }
    var showScan by remember { mutableStateOf(false) }
    var showExport by remember { mutableStateOf(false) }
    var detailRecord by remember { mutableStateOf<BpRecord?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    // Intercept system Back gesture so Settings / Trends / History return to Home instead of exiting app
    BackHandler(enabled = tab != AppTab.HOME) {
        tab = AppTab.HOME
    }

    fun openFreshEntry() {
        editingRecord = null
        prefillSys = null; prefillDia = null; prefillPulse = null
        prefillSource = BpRecord.SOURCE_MANUAL
        showEntry = true
    }

    fun showToast(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = extra.canvas,
        contentColor = MaterialTheme.colorScheme.onSurface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (tab == AppTab.HOME) "脉安" else tab.title,
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    if (tab == AppTab.SETTINGS) {
                        IconButton(onClick = { tab = AppTab.HOME }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = extra.canvas,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    if (tab != AppTab.SETTINGS) {
                        IconButton(onClick = { showScan = true }) {
                            Icon(
                                Icons.Filled.QrCodeScanner,
                                contentDescription = "拍照识别",
                                tint = extra.textMuted
                            )
                        }
                        IconButton(onClick = { tab = AppTab.SETTINGS }) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "设置",
                                tint = extra.textMuted
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (tab != AppTab.SETTINGS) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { showScan = true },
                        shape = RoundedCornerShape(16.dp),
                        color = extra.card,
                        border = BorderStroke(1.dp, extra.outlineSubtle),
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.PhotoCamera,
                                contentDescription = "拍照识别",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    FloatingActionButton(
                        onClick = { openFreshEntry() },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "记录血压")
                    }
                }
            }
        },
        bottomBar = {
            if (tab != AppTab.SETTINGS) {
                Column {
                    HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
                    NavigationBar(containerColor = extra.subtle, tonalElevation = 0.dp) {
                        val navColors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            unselectedIconColor = extra.textMuted,
                            unselectedTextColor = extra.textMuted
                        )
                        NavigationBarItem(
                            selected = tab == AppTab.HOME,
                            onClick = { tab = AppTab.HOME },
                            icon = { Icon(if (tab == AppTab.HOME) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = null) },
                            label = { Text("概览", style = MaterialTheme.typography.labelMedium) },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = tab == AppTab.TRENDS,
                            onClick = { tab = AppTab.TRENDS },
                            icon = { Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null) },
                            label = { Text("趋势", style = MaterialTheme.typography.labelMedium) },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = tab == AppTab.HISTORY,
                            onClick = { tab = AppTab.HISTORY },
                            icon = { Icon(if (tab == AppTab.HISTORY) Icons.AutoMirrored.Filled.ListAlt else Icons.AutoMirrored.Outlined.ListAlt, contentDescription = null) },
                            label = { Text("记录", style = MaterialTheme.typography.labelMedium) },
                            colors = navColors
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(extra.canvas)
                .padding(innerPadding)
        ) {
            when (tab) {
                AppTab.HOME -> HomeScreen(
                    records = records,
                    guideline = settings.guideline,
                    onRecordClick = { detailRecord = it },
                    onOpenEntry = { openFreshEntry() },
                    onOpenScan = { showScan = true },
                    onLoadSample = {
                        scope.launch {
                            app.database.bpDao().insertAll(SampleData.build())
                            showToast("已加载 21 条示例数据")
                        }
                    },
                    onGoTrends = { tab = AppTab.TRENDS },
                    onGoHistory = { tab = AppTab.HISTORY }
                )
                AppTab.TRENDS -> TrendsScreen(
                    records = records,
                    guideline = settings.guideline,
                    showTarget = settings.showTargetLine,
                    showPulse = settings.showPulseLine,
                    onToggleTarget = { scope.launch { app.settingsStore.setShowTargetLine(!settings.showTargetLine) } },
                    onTogglePulse = { scope.launch { app.settingsStore.setShowPulseLine(!settings.showPulseLine) } },
                    onRecordClick = { detailRecord = it }
                )
                AppTab.HISTORY -> HistoryScreen(
                    records = records,
                    guideline = settings.guideline,
                    onRecordClick = { detailRecord = it }
                )
                AppTab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    recordCount = records.size,
                    onGuidelineChange = { scope.launch { app.settingsStore.setGuideline(it) } },
                    onPaletteChange = {
                        scope.launch {
                            app.settingsStore.setDynamicColor(false)
                            app.settingsStore.setPalette(it)
                        }
                    },
                    onDarkModeChange = { scope.launch { app.settingsStore.setDarkMode(it) } },
                    onDynamicColorChange = { scope.launch { app.settingsStore.setDynamicColor(it) } },
                    onOcrModeChange = { scope.launch { app.settingsStore.setOcrMode(it) } },
                    onSaveApiConfig = { base, model, key ->
                        scope.launch {
                            app.settingsStore.saveApiConfig(base, model, key)
                            showToast("已加密保存 API 配置")
                        }
                    },
                    onToggleMorning = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        scope.launch {
                            app.settingsStore.setMorningReminder(enabled, settings.morningHour, settings.morningMinute)
                            BpReminderScheduler.updateMorning(app, enabled, settings.morningHour, settings.morningMinute)
                        }
                    },
                    onToggleEvening = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        scope.launch {
                            app.settingsStore.setEveningReminder(enabled, settings.eveningHour, settings.eveningMinute)
                            BpReminderScheduler.updateEvening(app, enabled, settings.eveningHour, settings.eveningMinute)
                        }
                    },
                    onOpenExport = { showExport = true },
                    onLoadSample = {
                        scope.launch {
                            app.database.bpDao().insertAll(SampleData.build())
                            showToast("已加载 21 条示例数据")
                        }
                    },
                    onClearAll = {
                        scope.launch {
                            app.database.bpDao().clearAll()
                            showToast("已清空全部记录")
                        }
                    }
                )
            }
        }
    }

    if (showEntry) {
        EntryKeypadSheet(
            guideline = settings.guideline,
            defaultArm = settings.defaultArm,
            editingRecord = editingRecord,
            prefillSys = prefillSys,
            prefillDia = prefillDia,
            prefillPulse = prefillPulse,
            prefillSource = prefillSource,
            onDismiss = { showEntry = false; editingRecord = null },
            onSwitchToScan = { showEntry = false; showScan = true },
            onSave = { rec ->
                val isEdit = editingRecord != null
                val previous = editingRecord
                showEntry = false
                editingRecord = null
                scope.launch {
                    app.settingsStore.setDefaultArm(rec.arm)
                    if (isEdit) {
                        app.database.bpDao().update(rec)
                        val res = snackbarHostState.showSnackbar("已更新 ${rec.systolic}/${rec.diastolic}", "撤销", duration = SnackbarDuration.Short)
                        if (res == SnackbarResult.ActionPerformed && previous != null) {
                            app.database.bpDao().update(previous)
                        }
                    } else {
                        val id = app.database.bpDao().insert(rec)
                        val res = snackbarHostState.showSnackbar("已保存 ${rec.systolic}/${rec.diastolic}", "撤销", duration = SnackbarDuration.Short)
                        if (res == SnackbarResult.ActionPerformed) {
                            app.database.bpDao().delete(rec.copy(id = id))
                        }
                    }
                }
            }
        )
    }

    if (showScan) {
        ScanSheet(
            ocrEngine = app.hybridOcr,
            settings = settings,
            onOcrModeChange = { scope.launch { app.settingsStore.setOcrMode(it) } },
            onDismiss = { showScan = false },
            onSwitchToManual = { showScan = false; openFreshEntry() },
            onConfirmResult = { s, d, p, source ->
                showScan = false
                editingRecord = null
                prefillSys = s
                prefillDia = d
                prefillPulse = p
                prefillSource = source
                showEntry = true
            }
        )
    }

    detailRecord?.let { rec ->
        DetailSheet(
            record = rec,
            guideline = settings.guideline,
            onDismiss = { detailRecord = null },
            onEdit = {
                detailRecord = null
                editingRecord = rec
                prefillSource = rec.source
                showEntry = true
            },
            onDelete = {
                detailRecord = null
                scope.launch {
                    app.database.bpDao().delete(rec)
                    val res = snackbarHostState.showSnackbar("已删除", "撤销", duration = SnackbarDuration.Short)
                    if (res == SnackbarResult.ActionPerformed) {
                        app.database.bpDao().insert(rec)
                    }
                }
            }
        )
    }

    if (showExport) {
        ExportSheet(
            records = records,
            guideline = settings.guideline,
            onDismiss = { showExport = false },
            onToast = ::showToast
        )
    }
}
