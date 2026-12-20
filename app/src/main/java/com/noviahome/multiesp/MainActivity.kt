package com.noviahome.multiesp

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noviahome.multiesp.protocol.DeviceCommunicationManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.UUID

const val BLYNK = "BLYNK"
const val MQTT_BROKER = "MQTT_BROKER"
const val BLYNK_MQTT = "BLYNK_MQTT"
const val BLYNK_MQTT_CONVERTER = "BLYNK_MQTT_CONVERTER"

data class DeviceInput(
    val deviceId: String,
    val name: String,
    val location: String,
    val protocol: String,
    val relayCount: Int,
    val relayNames: String,
    val blynkToken: String,
    val blynkVirtualPins: String,
    val mqttHost: String,
    val mqttPort: Int,
    val mqttUsername: String,
    val mqttPassword: String,
    val mqttClientId: String,
    val mqttTls: Boolean,
    val mqttTopics: String,
    val monitoringIntervalSec: Int
)

private val PremiumDarkColors = darkColorScheme(
    primary = Color(0xFF20D6C2),
    onPrimary = Color(0xFF032522),
    primaryContainer = Color(0xFF104B49),
    onPrimaryContainer = Color(0xFFC7FFF6),
    secondary = Color(0xFF4ADEB5),
    onSecondary = Color(0xFF042F1E),
    secondaryContainer = Color(0xFF0D4A33),
    onSecondaryContainer = Color(0xFFC8F7E3),
    tertiary = Color(0xFFFBBF24),
    background = Color(0xFF070B14),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF101A2A),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val PremiumLightColors = lightColorScheme(
    primary = Color(0xFF087F78),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB9F3EA),
    onPrimaryContainer = Color(0xFF063D39),
    secondary = Color(0xFF0F9F83),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFF2F8F7),
    onBackground = Color(0xFF102321),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF102321),
    surfaceVariant = Color(0xFFDDEBE8),
    onSurfaceVariant = Color(0xFF48635F),
    outline = Color(0xFFB9D0CB),
    outlineVariant = Color(0xFFDDEBE8),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoviaApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoviaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val dao = remember {
        DeviceDatabase.getDatabase(context).deviceDao()
    }

    val devices by dao.observeAll()
        .collectAsState(initial = emptyList())
    val eventDao = remember { DeviceDatabase.getDatabase(context).relayEventDao() }
    val recentEvents by eventDao.observeRecent().collectAsState(initial = emptyList())
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    val localPrefs = remember { context.getSharedPreferences("local_webview", android.content.Context.MODE_PRIVATE) }
    var localIp by remember { mutableStateOf(localPrefs.getString("esp_ip", "192.168.4.1") ?: "192.168.4.1") }
    var localModeOpen by remember { mutableStateOf(false) }
    var localRefreshKey by remember { mutableIntStateOf(0) }
    var localIpDialog by remember { mutableStateOf(false) }
    BackHandler(enabled = localModeOpen) { localModeOpen = false }

    var darkMode by remember { mutableStateOf(true) }
    var editorOpen by remember { mutableStateOf(false) }
    var editingDevice by remember {
        mutableStateOf<EspDeviceEntity?>(null)
    }
    var saving by remember { mutableStateOf(false) }
    var devicePendingDelete by remember { mutableStateOf<EspDeviceEntity?>(null) }
    var selectedDeviceId by remember { mutableStateOf<Long?>(null) }
    var selectedSection by remember { mutableIntStateOf(0) }

    val communication = remember { DeviceCommunicationManager() }
    val relayStates = remember { mutableStateMapOf<String, Boolean>() }
    val relayBusy = remember { mutableStateMapOf<String, Boolean>() }
    val powerEngine = remember { PowerMonitorEngine(context) }
    val localStateClient = remember { LocalEspStateClient() }
    var powerRefresh by remember { mutableIntStateOf(0) }
    val deviceConnectivity = remember { mutableStateMapOf<Long, Boolean>() }
    val deviceLastPoll = remember { mutableStateMapOf<Long, Long>() }
    // Shared automation state keeps the Kontrol and Monitoring tabs in sync.
    val timerDeadlines = remember { mutableStateMapOf<String, Long>() }
    val timerTargets = remember { mutableStateMapOf<String, Boolean>() }
    val scheduleOnTimes = remember { mutableStateMapOf<String, String>() }
    val scheduleOffTimes = remember { mutableStateMapOf<String, String>() }
    val scheduleEnabled = remember { mutableStateMapOf<String, Boolean>() }
    var automationClockNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (isActive) { automationClockNow = System.currentTimeMillis(); delay(1000) }
    }

    DisposableEffect(Unit) {
        onDispose {
            scope.launch {
                communication.disconnectAll()
            }
        }
    }

    LaunchedEffect(devices.map { it.id to it.monitoringIntervalSec }) {
        communication.retainDevices(devices.map { it.id }.toSet())
        val lastPoll = mutableMapOf<Long, Long>()
        while (isActive) {
            val now = SystemClock.elapsedRealtime()
            devices.forEach { device ->
                val intervalMs = device.monitoringIntervalSec.coerceIn(1, 3600) * 1000L
                if (now - (lastPoll[device.id] ?: 0L) >= intervalMs) {
                    lastPoll[device.id] = now
                    var successfulReads = 0
                    (0 until device.relayCount).forEach { relayIndex ->
                        communication.readRelay(device, relayIndex)
                            .onSuccess { raw ->
                                successfulReads++
                                val normalized = raw.trim().lowercase()
                                val key = "${device.id}:$relayIndex"
                                val parsed = when (normalized) {
                                    "1", "true", "on", "high" -> true
                                    "0", "false", "off", "low" -> false
                                    else -> null
                                }
                                if (parsed != null) {
                                    val previous = relayStates[key]
                                    relayStates[key] = parsed
                                    val relayNameForPower = device.relayNames.split(',').getOrNull(relayIndex)?.trim().orEmpty().ifBlank { "Relay ${relayIndex + 1}" }
                                    powerEngine.updateRelay(device.id, relayIndex, relayNameForPower, parsed)
                                    if (previous != null && previous != parsed) {
                                        val relayName = device.relayNames.split(',').getOrNull(relayIndex)?.trim().orEmpty().ifBlank { "Relay ${relayIndex + 1}" }
                                        eventDao.insert(
                                            RelayEventEntity(
                                                deviceId = device.id,
                                                deviceName = device.name,
                                                relayIndex = relayIndex,
                                                relayName = relayName,
                                                eventType = "STATE_CHANGE",
                                                detail = if (parsed) "ON" else "OFF"
                                            )
                                        )
                                    }
                                }
                            }
                            .onFailure { /* Keep polling remaining relays before evaluating this device. */ }
                    }
                    deviceConnectivity[device.id] = successfulReads > 0
                    deviceLastPoll[device.id] = System.currentTimeMillis()
                }
            }
            delay(1000)
        }
    }

    // Local ESP32 state is an additional Power Monitor source. It supplements the
    // configured Blynk/MQTT reader and keeps energy tracking available without internet.
    LaunchedEffect(localIp, selectedDeviceId, devices) {
        val localDevice = devices.firstOrNull { it.id == selectedDeviceId }
        if (localDevice != null) {
            while (isActive) {
                runCatching { localStateClient.readRelayStates(localIp) }
                    .onSuccess { states ->
                        states.take(localDevice.relayCount).forEachIndexed { relayIndex, state ->
                            if (state != null) {
                                val relayName = localDevice.relayNames.split(',').getOrNull(relayIndex)
                                    ?.trim().orEmpty().ifBlank { "Relay ${relayIndex + 1}" }
                                powerEngine.updateRelay(localDevice.id, relayIndex, relayName, state)
                                relayStates["${localDevice.id}:$relayIndex"] = state
                            }
                        }
                        powerRefresh++
                    }
                delay(2000)
            }
        }
    }

    val colors = if (darkMode) PremiumDarkColors else PremiumLightColors
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)


    val totalRelays = remember(devices) { devices.sumOf { it.relayCount } }
    val activeRelays = remember(devices, relayStates.toMap()) {
        devices.sumOf { dev ->
            (0 until dev.relayCount).count { idx -> relayStates["${dev.id}:$idx"] == true }
        }
    }
    val onlineDevices = remember(devices, deviceConnectivity.toMap()) {
        devices.count { deviceConnectivity[it.id] == true }
    }
    val powerSnapshots = remember(devices, automationClockNow, powerRefresh) { powerEngine.snapshots(devices, automationClockNow) }
    val powerSessions = remember(powerRefresh, automationClockNow) { powerEngine.recentSessions(12) }
    val selectedDevice = devices.firstOrNull { it.id == selectedDeviceId } ?: devices.firstOrNull()
    val selectedDeviceIndex = devices.indexOfFirst { it.id == selectedDevice?.id }.coerceAtLeast(0)
    val dashboardListState = rememberLazyListState()

    LaunchedEffect(devices, selectedDeviceId) {
        if (devices.isNotEmpty() && devices.none { it.id == selectedDeviceId }) {
            selectedDeviceId = devices.last().id
        }
    }

    MaterialTheme(colorScheme = colors) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(292.dp),
                    drawerContainerColor = MaterialTheme.colorScheme.surface
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFF0C7770), Color(0xFF123C46))))
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Default.Hub, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp)) }
                                Text("N2 IOT", color = Color.White, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp))
                                Text("SMART HOME CONTROLLER", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp))
                            }
                            Text("MENU UTAMA", modifier = Modifier.padding(start = 28.dp, top = 12.dp, bottom = 4.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                                label = { Text("Tambah Perangkat ESP") },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    if (!saving) { editingDevice = null; editorOpen = true }
                                },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.History, contentDescription = null) },
                                label = { Text("Riwayat Aktivitas") },
                                selected = false,
                                onClick = { scope.launch { drawerState.close() }; showHistory = true },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                label = { Text("Pengaturan Aplikasi") },
                                selected = false,
                                onClick = { scope.launch { drawerState.close() }; showSettings = true },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.WifiOff, contentDescription = null) },
                                label = { Text("Mode Offline / Lokal") },
                                selected = localModeOpen,
                                onClick = { scope.launch { drawerState.close() }; localIpDialog = true },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            if (localModeOpen) {
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.Hub, contentDescription = null) },
                                    label = { Text("Kembali ke Dashboard APK") },
                                    selected = false,
                                    onClick = { scope.launch { drawerState.close() }; localModeOpen = false },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            if (devices.isNotEmpty()) {
                                Text(
                                    "PERANGKAT TERDAFTAR",
                                    modifier = Modifier.padding(start = 28.dp, top = 4.dp, bottom = 8.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        items(devices, key = { "drawer-${it.id}" }) { device ->
                            val isSelected = selectedDeviceId == device.id
                            NavigationDrawerItem(
                                icon = {
                                    Icon(
                                        Icons.Default.Memory,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = {
                                    Column {
                                        Text(device.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            device.location.ifBlank { device.protocol },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                },
                                selected = isSelected,
                                onClick = {
                                    selectedDeviceId = device.id
                                    scope.launch {
                                        drawerState.close()
                                        dashboardListState.animateScrollToItem(2)
                                    }
                                },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                        }
                    }
                }
            }
        ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 2.dp
                ) {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Buka menu")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        ),
                        title = {
                            if (localModeOpen) {
                                Column {
                                    Text("Mode Offline / Lokal", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text("Dashboard ESP32 • $localIp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.secondary
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Hub,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        "N2 IOT",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        )
                                    )
                                    Text(
                                        "SMART HOME CONTROLLER",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        actions = {
                            if (localModeOpen) {
                                FilledTonalIconButton(onClick = { localRefreshKey++ }, shape = RoundedCornerShape(12.dp)) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang dashboard lokal")
                                }
                                Spacer(Modifier.width(8.dp))
                            } else {
                            FilledTonalIconButton(
                                onClick = { showHistory = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.History,
                                    contentDescription = "Riwayat aktivitas"
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            FilledTonalIconButton(
                                onClick = { showSettings = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Pengaturan aplikasi")
                            }
                            Spacer(Modifier.width(8.dp))
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!localModeOpen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        tonalElevation = 10.dp,
                        windowInsets = NavigationBarDefaults.windowInsets
                    ) {
                        val destinations = listOf(
                            Triple("Saklar", Icons.Default.PowerSettingsNew, 0),
                            Triple("Kontrol", Icons.Default.Tune, 1),
                            Triple("Timer", Icons.Default.Timer, 2),
                            Triple("Jadwal", Icons.Default.CalendarMonth, 3),
                            Triple("Monitor", Icons.Default.ShowChart, 4),
                            Triple("Listrik", Icons.Default.Bolt, 5)
                        )
                        destinations.forEach { (label, icon, section) ->
                            NavigationBarItem(
                                selected = selectedSection == section,
                                onClick = { selectedSection = section },
                                icon = {
                                    Icon(
                                        icon,
                                        contentDescription = label,
                                        modifier = Modifier.size(21.dp)
                                    )
                                },
                                label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            if (localModeOpen) {
                LocalWebViewScreen(localIp, localRefreshKey, Modifier.fillMaxSize().padding(padding)) { localIpDialog = true }
            } else Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (devices.isNotEmpty()) {
                    ScrollableTabRow(
                        selectedTabIndex = selectedDeviceIndex,
                        edgePadding = 16.dp,
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        divider = {}
                    ) {
                        devices.forEachIndexed { index, device ->
                            Tab(
                                selected = index == selectedDeviceIndex,
                                onClick = {
                                    selectedDeviceId = device.id
                                    scope.launch { dashboardListState.animateScrollToItem(2) }
                                },
                                text = {
                                    Text(
                                        device.name,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }

                LazyColumn(
                    state = dashboardListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (selectedSection == 1) {
                        // System overview belongs to the Kontrol tab; monitoring has its own tab.
                        item(key = "system-summary") {
                            Spacer(Modifier.height(4.dp))
                            DashboardSummaryHeader(
                                modifier = Modifier.fillMaxWidth(0.94f).padding(bottom = 4.dp),
                                totalDevices = devices.size,
                                onlineDevices = onlineDevices,
                                activeRelays = activeRelays,
                                totalRelays = totalRelays
                            )
                        }
                        item(key = "device-heading") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Perangkat Terdaftar", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)) {
                                    Text("${devices.size} Unit", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                    }

                    if (selectedDevice == null) {
                        item(key = "empty-device-state") {
                            EmptyDeviceState(
                                onAddClick = {
                                    if (!saving) {
                                        editingDevice = null
                                        editorOpen = true
                                    }
                                }
                            )
                        }
                    } else if (selectedSection == 0) {
                        item(key = "simple-switches-${selectedDevice.id}") {
                            SimpleSwitchPanel(
                                device = selectedDevice,
                                relayStates = relayStates,
                                relayBusy = relayBusy,
                                onRelayToggle = { relayIndex, newValue ->
                                    val device = selectedDevice
                                    val stateKey = "${device.id}:$relayIndex"
                                    if (relayBusy[stateKey] != true) scope.launch {
                                        relayBusy[stateKey] = true
                                        communication.setRelay(device, relayIndex, newValue)
                                            .onSuccess {
                                                val relayName = device.relayNames.split(',').getOrNull(relayIndex)?.trim().orEmpty().ifBlank { "Relay ${relayIndex + 1}" }
                                                eventDao.insert(RelayEventEntity(deviceId = device.id, deviceName = device.name, relayIndex = relayIndex, relayName = relayName, eventType = "COMMAND", detail = if (newValue) "ON diminta" else "OFF diminta"))
                                                Toast.makeText(context, "${device.name}: perintah terkirim", Toast.LENGTH_SHORT).show()
                                            }
                                            .onFailure { Toast.makeText(context, "Gagal mengirim: ${it.message}", Toast.LENGTH_LONG).show() }
                                        relayBusy[stateKey] = false
                                    }
                                }
                            )
                        }
                    } else if (selectedSection == 1) {
                        item(key = "selected-device-card-${selectedDevice.id}") {
                            DeviceCard(
                                device = selectedDevice,
                                relayStates = relayStates.filterKeys { it.startsWith("${selectedDevice.id}:") },
                                relayBusy = relayBusy.filterKeys { it.startsWith("${selectedDevice.id}:") },
                                timerDeadlines = timerDeadlines,
                                timerTargets = timerTargets,
                                scheduleOnTimes = scheduleOnTimes,
                                scheduleOffTimes = scheduleOffTimes,
                                scheduleEnabled = scheduleEnabled,
                                clockNow = automationClockNow,
                                online = deviceConnectivity[selectedDevice.id],
                                onRelayToggle = { relayIndex, newValue ->
                                    val device = selectedDevice
                                    val stateKey = "${device.id}:$relayIndex"
                                    if (relayBusy[stateKey] != true) {
                                        scope.launch {
                                            relayBusy[stateKey] = true
                                            communication.setRelay(device, relayIndex, newValue)
                                                .onSuccess {
                                                    val relayName = device.relayNames.split(',').getOrNull(relayIndex)?.trim().orEmpty().ifBlank { "Relay ${relayIndex + 1}" }
                                                    eventDao.insert(
                                                        RelayEventEntity(
                                                            deviceId = device.id,
                                                            deviceName = device.name,
                                                            relayIndex = relayIndex,
                                                            relayName = relayName,
                                                            eventType = "COMMAND",
                                                            detail = if (newValue) "ON diminta" else "OFF diminta"
                                                        )
                                                    )
                                                    Toast.makeText(
                                                        context,
                                                        "${device.name}: perintah terkirim; menunggu status aktual",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                                .onFailure {
                                                    Toast.makeText(
                                                        context,
                                                        "Gagal mengirim: ${it.message}",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            relayBusy[stateKey] = false
                                        }
                                    }
                                },
                                onEdit = {
                                    editingDevice = selectedDevice
                                    editorOpen = true
                                },
                                onDelete = {
                                    devicePendingDelete = selectedDevice
                                }
                            )
                        }
                    } else if (selectedSection == 4) {
                        item(key = "monitoring-fleet-overview") {
                            FleetMonitoringOverview(
                                devices = devices,
                                connectivity = deviceConnectivity,
                                lastPoll = deviceLastPoll,
                                relayStates = relayStates,
                                recentEvents = recentEvents
                            )
                        }
                        item(key = "monitoring-${selectedDevice.id}") {
                            DeviceMonitoringPanel(
                                device = selectedDevice,
                                online = deviceConnectivity[selectedDevice.id],
                                lastPollMillis = deviceLastPoll[selectedDevice.id],
                                relayCount = selectedDevice.relayCount,
                                knownRelayCount = (0 until selectedDevice.relayCount).count { relayStates.containsKey("${selectedDevice.id}:$it") },
                                timerDeadlines = timerDeadlines,
                                timerTargets = timerTargets,
                                scheduleOnTimes = scheduleOnTimes,
                                scheduleOffTimes = scheduleOffTimes,
                                scheduleEnabled = scheduleEnabled,
                                clockNow = automationClockNow
                            )
                        }
                    } else if (selectedSection == 5) {
                        item(key = "power-monitor") {
                            PowerMonitorPanel(
                                devices = devices,
                                snapshots = powerSnapshots,
                                sessions = powerSessions,
                                tariff = powerEngine.tariff(),
                                onSetWatt = { deviceId, relayIndex, watt ->
                                    powerEngine.setWatt(
                                        deviceId,
                                        relayIndex,
                                        powerSnapshots.firstOrNull { it.deviceId == deviceId && it.relayIndex == relayIndex }?.relayName ?: "Relay ${relayIndex + 1}",
                                        watt
                                    )
                                    powerRefresh++
                                },
                                onReset = {
                                    powerEngine.resetAll(devices)
                                    powerRefresh++
                                }
                            )
                        }
                    } else {
                        item(key = "automation-${selectedDevice.id}-$selectedSection") {
                            AutomationPanel(
                                device = selectedDevice,
                                section = selectedSection - 1,
                                communication = communication,
                                timerDeadlines = timerDeadlines,
                                timerTargets = timerTargets,
                                scheduleOnTimes = scheduleOnTimes,
                                scheduleOffTimes = scheduleOffTimes,
                                scheduleEnabled = scheduleEnabled
                            )
                        }
                    }

                }
            }
        }
        }

        // Delete Confirmation Dialog
        devicePendingDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { devicePendingDelete = null },
                icon = {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                title = { Text("Hapus Perangkat?", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Perangkat \"${target.name}\" dan riwayat aktivitasnya akan dihapus permanen dari aplikasi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        onClick = {
                            val toDelete = target
                            devicePendingDelete = null
                            scope.launch {
                                try {
                                    communication.disconnect(toDelete.id)
                                    eventDao.deleteForDevice(toDelete.id)
                                    dao.deleteById(toDelete.id)
                                    deviceConnectivity.remove(toDelete.id)
                                    deviceLastPoll.remove(toDelete.id)
                                    relayStates.keys.filter { it.startsWith("${toDelete.id}:") }.forEach(relayStates::remove)
                                    Toast.makeText(context, "Perangkat dihapus", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { devicePendingDelete = null }) {
                        Text("Batal")
                    }
                }
            )
        }

        if (localIpDialog) {
            var editedIp by remember(localIpDialog, localIp) { mutableStateOf(localIp) }
            AlertDialog(
                onDismissRequest = { localIpDialog = false },
                icon = { Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Alamat ESP32 Lokal", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Masukkan IP ESP32 yang terhubung ke jaringan Wi-Fi yang sama dengan HP.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = editedIp, onValueChange = { editedIp = it.trim() }, singleLine = true,
                            label = { Text("IP address") }, placeholder = { Text("192.168.4.1") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), modifier = Modifier.fillMaxWidth())
                        Text("Contoh: 192.168.4.1 atau 192.168.1.50:80", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val candidate = editedIp.removePrefix("http://").removePrefix("https://").trim().trimEnd('/')
                        val valid = candidate.matches(Regex("^(\\d{1,3}\\.){3}\\d{1,3}(:\\d{1,5})?$")) &&
                            candidate.substringBefore(':').split('.').all { it.toIntOrNull() in 0..255 } &&
                            candidate.substringAfter(':', "80").toIntOrNull()?.let { it in 1..65535 } == true
                        if (valid) {
                            localIp = candidate
                            localPrefs.edit().putString("esp_ip", candidate).apply()
                            localModeOpen = true
                            localIpDialog = false
                            localRefreshKey++
                        } else Toast.makeText(context, "Format IP atau port tidak valid", Toast.LENGTH_SHORT).show()
                    }) { Text("Simpan & Buka") }
                },
                dismissButton = { TextButton(onClick = { localIpDialog = false }) { Text("Batal") } },
                shape = RoundedCornerShape(26.dp)
            )
        }

        if (showHistory) {
            HistoryDialog(
                events = recentEvents,
                onDismiss = { showHistory = false },
                onClear = {
                    scope.launch {
                        eventDao.deleteBefore(System.currentTimeMillis())
                        Toast.makeText(context, "Riwayat dibersihkan", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                icon = { Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Pengaturan N2 IOT", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Atur pengalaman penggunaan aplikasi.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(if (darkMode) Icons.Default.DarkMode else Icons.Default.LightMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Tema gelap", fontWeight = FontWeight.SemiBold)
                                    Text(if (darkMode) "Dark Premium Turquoise aktif" else "Mode terang aktif", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = darkMode, onCheckedChange = { darkMode = it })
                            }
                        }
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Monitoring perangkat", fontWeight = FontWeight.SemiBold)
                                    Text("Interval monitoring diatur pada konfigurasi masing-masing ESP.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Text("N2 IOT • Multi ESP Controller", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Selesai") } },
                dismissButton = {
                    if (selectedDevice != null) {
                        TextButton(onClick = {
                            showSettings = false
                            editingDevice = selectedDevice
                            editorOpen = true
                        }) { Text("Konfigurasi ESP") }
                    }
                },
                shape = RoundedCornerShape(26.dp)
            )
        }

        if (editorOpen) {
            DeviceConfigDialog(
                initialDevice = editingDevice,
                saving = saving,
                onDismiss = {
                    if (!saving) editorOpen = false
                },
                onSave = { input ->
                    scope.launch {
                        saving = true

                        try {
                            val existing = editingDevice
                            if (existing != null) communication.disconnect(existing.id)

                            val entity = EspDeviceEntity(
                                id = existing?.id ?: 0L,
                                deviceId = input.deviceId,
                                name = input.name,
                                location = input.location,
                                protocol = input.protocol,
                                relayCount = input.relayCount,
                                relayNames = input.relayNames,
                                blynkTokenEncrypted = SecureStorage.encrypt(input.blynkToken),
                                blynkVirtualPins = input.blynkVirtualPins,
                                mqttHost = input.mqttHost,
                                mqttPort = input.mqttPort,
                                mqttUsername = input.mqttUsername,
                                mqttPasswordEncrypted = SecureStorage.encrypt(input.mqttPassword),
                                mqttClientId = input.mqttClientId,
                                mqttTls = input.mqttTls,
                                mqttTopics = input.mqttTopics,
                                monitoringIntervalSec = input.monitoringIntervalSec
                            )

                            if (existing == null) {
                                selectedDeviceId = dao.insert(entity)
                            } else {
                                dao.update(entity)
                                selectedDeviceId = existing.id
                            }

                            Toast.makeText(
                                context,
                                "Konfigurasi berhasil disimpan",
                                Toast.LENGTH_SHORT
                            ).show()

                            editorOpen = false

                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Gagal menyimpan: ${e.message ?: "Kesalahan"}",
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            saving = false
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun LocalWebViewScreen(ipAddress: String, refreshKey: Int, modifier: Modifier = Modifier, onEditAddress: () -> Unit) {
    val context = LocalContext.current
    val host = ipAddress.substringBefore(':')
    val port = ipAddress.substringAfter(':', "80")
    val targetUrl = "http://$host" + if (port == "80") "" else ":$port"
    var pageError by remember(ipAddress, refreshKey) { mutableStateOf<String?>(null) }
    var loading by remember(ipAddress, refreshKey) { mutableStateOf(true) }

    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Koneksi Lokal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(targetUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = onEditAddress) { Text("Ubah IP") }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (pageError != null) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dashboard ESP32 belum dapat dibuka", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(pageError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Pastikan HP terhubung ke Wi-Fi ESP32/router yang sama dan alamat IP benar.", style = MaterialTheme.typography.bodySmall)
            }
        }
        key(ipAddress, refreshKey) {
            AndroidView(modifier = Modifier.fillMaxSize(), factory = {
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val uri = request.url
                            return !(uri.scheme == "http" && uri.host == host)
                        }
                        override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                            loading = true
                            pageError = null
                        }
                        override fun onPageFinished(view: WebView, url: String?) { loading = false }
                        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                            if (request.isForMainFrame) {
                                loading = false
                                pageError = "Tidak dapat terhubung ke $targetUrl (${error.description})."
                            }
                        }
                    }
                    loadUrl(targetUrl)
                }
            })
        }
    }
}

@Composable
private fun FleetMonitoringOverview(
    devices: List<EspDeviceEntity>,
    connectivity: Map<Long, Boolean>,
    lastPoll: Map<Long, Long>,
    relayStates: Map<String, Boolean>,
    recentEvents: List<RelayEventEntity>
) {
    val onlineCount = devices.count { connectivity[it.id] == true }
    val offlineCount = devices.count { connectivity[it.id] == false }
    val checkingCount = devices.size - onlineCount - offlineCount
    val relayTotal = devices.sumOf { it.relayCount }
    val relayOn = devices.sumOf { device ->
        (0 until device.relayCount).count { relayStates["${device.id}:$it"] == true }
    }
    val relayKnown = devices.sumOf { device ->
        (0 until device.relayCount).count { relayStates.containsKey("${device.id}:$it") }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("PUSAT MONITORING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("Ringkasan seluruh ESP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Default.Hub, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MonitoringMetric(Modifier.weight(1f), Icons.Default.Cloud, "Online", onlineCount.toString(), MaterialTheme.colorScheme.secondary)
                    MonitoringMetric(Modifier.weight(1f), Icons.Default.ErrorOutline, "Offline", offlineCount.toString(), MaterialTheme.colorScheme.error)
                    MonitoringMetric(Modifier.weight(1f), Icons.Default.Schedule, "Cek", checkingCount.toString(), MaterialTheme.colorScheme.tertiary)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("RELAY AKTIF", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$relayOn / $relayTotal ON", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text("Data terbaca $relayKnown/$relayTotal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (relayTotal > 0) {
                    val progress = (relayOn.toFloat() / relayTotal.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("STATUS PERANGKAT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                if (devices.isEmpty()) {
                    Text("Belum ada perangkat terdaftar.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                } else devices.forEach { device ->
                    val online = connectivity[device.id]
                    val tint = when (online) { true -> MaterialTheme.colorScheme.secondary; false -> MaterialTheme.colorScheme.error; null -> MaterialTheme.colorScheme.tertiary }
                    val status = when (online) { true -> "ONLINE"; false -> "OFFLINE"; null -> "MEMERIKSA" }
                    val last = lastPoll[device.id]?.let { DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(it)) } ?: "Belum ada data"
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)).padding(horizontal = 11.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(tint))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(device.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${device.relayCount} relay • Update $last", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(status, color = tint, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("AKTIVITAS TERBARU", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("${recentEvents.size} tercatat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (recentEvents.isEmpty()) {
                    Text("Belum ada aktivitas relay yang tercatat.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else recentEvents.take(5).forEach { event ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text("${event.deviceName} • ${event.relayName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(event.detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(event.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PowerMonitorPanel(
    devices: List<EspDeviceEntity>,
    snapshots: List<RelayPowerSnapshot>,
    sessions: List<PowerSession>,
    tariff: Double,
    onSetWatt: (Long, Int, Double) -> Unit,
    onReset: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    val activeWatt = snapshots.filter { it.isOn }.sumOf { it.watt }
    val totalWh = snapshots.sumOf { it.energyWh }
    val totalCost = totalWh / 1000.0 * tariff
    val rupiah = java.text.NumberFormat.getNumberInstance(java.util.Locale("id", "ID"))
    val deviceNames = devices.associate { it.id to it.name }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("POWER MONITOR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                    Text("Estimasi konsumsi listrik", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text("MANUAL RESET", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                PowerMetric(Modifier.weight(1f), "Beban aktif", "${"%.1f".format(activeWatt)} W")
                PowerMetric(Modifier.weight(1f), "Energi akumulasi", "${"%.4f".format(totalWh / 1000.0)} kWh")
            }
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ESTIMASI BIAYA TOTAL RUMAH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    Text("Rp ${rupiah.format(totalCost)}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                    Text("Tarif asumsi Rp${rupiah.format(tariff)}/kWh • dihitung dari watt konfigurasi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("KONFIGURASI BEBAN PER RELAY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            snapshots.forEach { item ->
                RelayWattConfigRow(
                    snapshot = item,
                    deviceName = deviceNames[item.deviceId].orEmpty(),
                    onSave = { watt -> onSetWatt(item.deviceId, item.relayIndex, watt) }
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("RIWAYAT SESI RELAY", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("${sessions.size} terakhir", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (sessions.isEmpty()) {
                Text("Belum ada sesi ON–OFF yang tercatat. Riwayat muncul setelah relay menyala lalu mati.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                sessions.forEach { session ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(session.relayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${"%.4f".format(session.energyWh / 1000.0)} kWh", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Text("${deviceNames[session.deviceId] ?: "Perangkat ${session.deviceId}"} • ${session.watt} W • ${DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(session.startedAt))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            OutlinedButton(onClick = { showResetConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Reset akumulasi & riwayat")
            }
            Text("Catatan: angka merupakan estimasi berdasarkan watt yang dimasukkan, bukan hasil pengukuran meter PLN. Saat status relay tidak terbaca, perhitungan menunggu pembacaan berikutnya.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset konsumsi listrik?") },
            text = { Text("Total energi dan riwayat semua relay akan dihapus. Konfigurasi watt tetap tersimpan. Relay yang sedang ON akan mulai dihitung dari waktu reset.") },
            confirmButton = {
                TextButton(onClick = { onReset(); showResetConfirm = false }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun PowerMetric(modifier: Modifier, label: String, value: String) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RelayWattConfigRow(snapshot: RelayPowerSnapshot, deviceName: String, onSave: (Double) -> Unit) {
    var wattText by remember(snapshot.deviceId, snapshot.relayIndex) { mutableStateOf(if (snapshot.watt == 0.0) "" else snapshot.watt.toString()) }
    var error by remember(snapshot.deviceId, snapshot.relayIndex) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(snapshot.relayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("$deviceName • ${if (snapshot.isOn) "ON" else "OFF"} • ${"%.5f".format(snapshot.energyWh / 1000.0)} kWh • Rp ${java.text.NumberFormat.getNumberInstance(java.util.Locale("id", "ID")).format(snapshot.costRupiah)}", style = MaterialTheme.typography.labelSmall, color = if (snapshot.isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedTextField(
                value = wattText,
                onValueChange = { input -> wattText = input.filter { it.isDigit() || it == '.' || it == ',' }; error = false },
                modifier = Modifier.width(104.dp),
                label = { Text("Watt") },
                suffix = { Text("W") },
                singleLine = true,
                isError = error,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = {
                val parsed = wattText.replace(',', '.').toDoubleOrNull()
                if (parsed == null || parsed !in 0.0..10000.0) error = true else { onSave(parsed); error = false }
            }) { Icon(Icons.Default.CheckCircle, contentDescription = "Simpan watt relay", tint = MaterialTheme.colorScheme.primary) }
        }
        if (error) Text("Masukkan watt antara 0–10000.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun DeviceMonitoringPanel(
    device: EspDeviceEntity,
    online: Boolean?,
    lastPollMillis: Long?,
    relayCount: Int,
    knownRelayCount: Int,
    timerDeadlines: Map<String, Long>,
    timerTargets: Map<String, Boolean>,
    scheduleOnTimes: Map<String, String>,
    scheduleOffTimes: Map<String, String>,
    scheduleEnabled: Map<String, Boolean>,
    clockNow: Long
) {
    val protocolName = when (device.protocol) {
        BLYNK -> "Cloudflare HTTP API"
        BLYNK_MQTT -> "Blynk MQTT"
        BLYNK_MQTT_CONVERTER -> "Blynk MQTT Converter"
        MQTT_BROKER -> "MQTT Broker"
        else -> device.protocol
    }
    val statusColor = when (online) {
        true -> MaterialTheme.colorScheme.secondary
        false -> MaterialTheme.colorScheme.error
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusText = when (online) {
        true -> "TERHUBUNG"
        false -> "OFFLINE / GAGAL BACA"
        null -> "MENUNGGU DATA"
    }
    val lastUpdate = lastPollMillis?.let { DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(it)) } ?: "Belum ada data"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("MONITORING REAL-TIME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                    Text("Status koneksi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(50), color = statusColor.copy(alpha = 0.14f)) {
                    Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                        Text(statusText, color = statusColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                MonitoringMetric(Modifier.weight(1f), Icons.Default.Cloud, "Koneksi", if (online == true) "Aktif" else if (online == false) "Terputus" else "Checking", statusColor)
                MonitoringMetric(Modifier.weight(1f), Icons.Default.Schedule, "Interval", "${device.monitoringIntervalSec} detik", MaterialTheme.colorScheme.primary)
                MonitoringMetric(Modifier.weight(1f), Icons.Default.Memory, "Data relay", "$knownRelayCount/$relayCount", MaterialTheme.colorScheme.secondary)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("PROTOKOL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(protocolName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("UPDATE TERAKHIR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(lastUpdate, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            AutomationStatusSummary(device, timerDeadlines, timerTargets, scheduleOnTimes, scheduleOffTimes, scheduleEnabled, clockNow)
            Text(
                if (device.protocol.startsWith("BLYNK")) "Status Blynk ditentukan dari keberhasilan pembacaan datastream/relay, bukan heartbeat khusus." else "Status koneksi ditentukan dari keberhasilan pembacaan status relay pada broker.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MonitoringMetric(modifier: Modifier, icon: ImageVector, label: String, value: String, tint: Color) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AutomationPanel(
    device: EspDeviceEntity,
    section: Int,
    communication: DeviceCommunicationManager,
    timerDeadlines: MutableMap<String, Long>,
    timerTargets: MutableMap<String, Boolean>,
    scheduleOnTimes: MutableMap<String, String>,
    scheduleOffTimes: MutableMap<String, String>,
    scheduleEnabled: MutableMap<String, Boolean>
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val names = device.relayNames.split(',')
    var busyChannel by remember(device.id, section) { mutableIntStateOf(-1) }
    val durations = remember(device.id) { mutableStateListOf("60", "60", "60", "60") }
    val targets = remember(device.id) { mutableStateListOf(true, true, true, true) }
    val onTimes = remember(device.id) { mutableStateListOf("08:00", "08:00", "08:00", "08:00") }
    val offTimes = remember(device.id) { mutableStateListOf("17:00", "17:00", "17:00", "17:00") }
    val enabled = remember(device.id) { mutableStateListOf(false, false, false, false) }
    var clockNow by remember(device.id) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(device.id) {
        while (isActive) {
            clockNow = System.currentTimeMillis()
            delay(1000)
        }
    }

    LaunchedEffect(device.id, section) {
        if (section == 2 && (device.protocol == BLYNK || device.protocol == BLYNK_MQTT_CONVERTER)) {
            for (i in 0 until minOf(device.relayCount, 4)) {
                communication.readAutomationPin(device, 8 + i).onSuccess { raw ->
                    val minutes = raw.trim().toIntOrNull()
                    if (minutes != null && minutes in 0..1439) onTimes[i] = "%02d:%02d".format(minutes / 60, minutes % 60)
                    scheduleOnTimes["${device.id}:$i"] = onTimes[i]
                }
                communication.readAutomationPin(device, 12 + i).onSuccess { raw ->
                    val minutes = raw.trim().toIntOrNull()
                    if (minutes != null && minutes in 0..1439) offTimes[i] = "%02d:%02d".format(minutes / 60, minutes % 60)
                    scheduleOffTimes["${device.id}:$i"] = offTimes[i]
                }
                communication.readAutomationPin(device, 16 + i).onSuccess { raw -> enabled[i] = raw.trim().trim('[', ']', '\"') == "1"; scheduleEnabled["${device.id}:$i"] = enabled[i] }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (section == 1) "Timer Otomatis" else "Jadwal Harian", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Perangkat: ${device.name}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (device.protocol != BLYNK && device.protocol != BLYNK_MQTT_CONVERTER) {
            Text("Fitur ini memerlukan koneksi Blynk HTTPS.", color = MaterialTheme.colorScheme.error)
        }
        (0 until minOf(device.relayCount, 4)).forEach { index ->
            val channelName = names.getOrNull(index)?.trim().orEmpty().ifBlank { "CH${index + 1}" }
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${channelName} • Channel ${index + 1}", fontWeight = FontWeight.Bold)
                    if (section == 1) {
                        val timerKey = "${device.id}:$index"
                        val remaining = ((timerDeadlines[timerKey] ?: 0L) - clockNow).coerceAtLeast(0L) / 1000L
                        val timerRunning = (timerDeadlines[timerKey] ?: 0L) > clockNow
                        if (!timerRunning && timerDeadlines.containsKey(timerKey)) timerDeadlines.remove(timerKey)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = (if (timerRunning) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceVariant).copy(alpha = 0.18f)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(if (timerRunning) "TIMER AKTIF" else "TIMER NONAKTIF", color = if (timerRunning) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                    Text(if (timerRunning) "Aksi akhir: ${if (targets[index]) "ON" else "OFF"}" else "Belum ada timer berjalan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(if (timerRunning) formatCountdown(remaining) else "—:—:—", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedTextField(
                            value = durations[index], onValueChange = { v -> durations[index] = v.filter(Char::isDigit).take(7) },
                            label = { Text("Durasi (detik)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = targets[index], onClick = { targets[index] = true }, label = { Text("Akhirnya ON") })
                            FilterChip(selected = !targets[index], onClick = { targets[index] = false }, label = { Text("Akhirnya OFF") })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = busyChannel != index, onClick = {
                                val seconds = durations[index].toLongOrNull() ?: 0L
                                if (seconds !in 1..604800) { Toast.makeText(context, "Durasi harus 1–604800 detik", Toast.LENGTH_SHORT).show() }
                                else scope.launch { busyChannel = index; communication.writeAutomationPin(device, 4 + index, "${if (targets[index]) "ON" else "OFF"},$seconds").onFailure { Toast.makeText(context, "Gagal: ${it.message}", Toast.LENGTH_LONG).show() }.onSuccess { timerDeadlines["${device.id}:$index"] = System.currentTimeMillis() + seconds * 1000L; timerTargets["${device.id}:$index"] = targets[index]; Toast.makeText(context, "Timer CH${index + 1} dikirim", Toast.LENGTH_SHORT).show() }; busyChannel = -1 }
                            }) { Text("Mulai timer") }
                            OutlinedButton(enabled = busyChannel != index, onClick = {
                                scope.launch { busyChannel = index; communication.writeAutomationPin(device, 4 + index, "CANCEL").onFailure { Toast.makeText(context, "Gagal: ${it.message}", Toast.LENGTH_LONG).show() }.onSuccess { timerDeadlines.remove("${device.id}:$index"); timerTargets.remove("${device.id}:$index"); Toast.makeText(context, "Timer dibatalkan", Toast.LENGTH_SHORT).show() }; busyChannel = -1 }
                            }) { Text("Batalkan") }
                        }
                    } else {
                        val scheduleCountdown = remember(clockNow, onTimes[index], offTimes[index], enabled[index]) {
                            nextScheduleCountdown(onTimes[index], offTimes[index], enabled[index], clockNow)
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = (if (enabled[index]) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceVariant).copy(alpha = 0.18f)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(if (enabled[index]) "JADWAL AKTIF" else "JADWAL NONAKTIF", color = if (enabled[index]) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                    Text(if (enabled[index]) "Menuju ${scheduleCountdown.second}" else "Aktifkan untuk menjalankan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(if (enabled[index]) formatCountdown(scheduleCountdown.first) else "—:—:—", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedTextField(value = onTimes[index], onValueChange = { onTimes[index] = it.take(5); scheduleOnTimes["${device.id}:$index"] = onTimes[index] }, label = { Text("Waktu ON (HH:mm)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = offTimes[index], onValueChange = { offTimes[index] = it.take(5); scheduleOffTimes["${device.id}:$index"] = offTimes[index] }, label = { Text("Waktu OFF (HH:mm)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(if (enabled[index]) "Jadwal aktif" else "Jadwal nonaktif")
                            Switch(checked = enabled[index], onCheckedChange = { enabled[index] = it; scheduleEnabled["${device.id}:$index"] = it })
                        }
                        Button(enabled = busyChannel != index, modifier = Modifier.fillMaxWidth(), onClick = {
                            fun minute(value: String): Int? {
                                val parts = value.split(":")
                                if (parts.size != 2) return null
                                val h = parts[0].toIntOrNull() ?: return null
                                val m = parts[1].toIntOrNull() ?: return null
                                return if (h in 0..23 && m in 0..59) h * 60 + m else null
                            }
                            val on = minute(onTimes[index]); val off = minute(offTimes[index])
                            if (on == null || off == null || on == off) { Toast.makeText(context, "Isi jam HH:mm yang valid dan waktu ON/OFF harus berbeda", Toast.LENGTH_LONG).show() }
                            else scope.launch {
                                busyChannel = index
                                val result = communication.writeAutomationPin(device, 8 + index, on.toString()).mapCatching { communication.writeAutomationPin(device, 12 + index, off.toString()).getOrThrow() }.mapCatching { communication.writeAutomationPin(device, 16 + index, if (enabled[index]) "1" else "0").getOrThrow() }
                                result.onSuccess { Toast.makeText(context, "Jadwal CH${index + 1} tersimpan di ESP32", Toast.LENGTH_SHORT).show() }.onFailure { Toast.makeText(context, "Gagal menyimpan: ${it.message}", Toast.LENGTH_LONG).show() }
                                busyChannel = -1
                            }
                        }) { Text("Simpan jadwal") }
                    }
                }
            }
        }
        Text("Catatan: jadwal yang dikirim memakai waktu lokal ESP32 (NTP). Saat ini firmware mendukung rentang ON/OFF harian, termasuk melewati tengah malam.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AutomationStatusSummary(
    device: EspDeviceEntity,
    timerDeadlines: Map<String, Long>,
    timerTargets: Map<String, Boolean>,
    scheduleOnTimes: Map<String, String>,
    scheduleOffTimes: Map<String, String>,
    scheduleEnabled: Map<String, Boolean>,
    clockNow: Long
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("STATUS TIMER & JADWAL", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        (0 until minOf(device.relayCount, 4)).forEach { index ->
            AutomationRelayStatus(device, index, timerDeadlines, timerTargets, scheduleOnTimes, scheduleOffTimes, scheduleEnabled, clockNow)
        }
    }
}

@Composable
private fun AutomationRelayStatus(
    device: EspDeviceEntity,
    index: Int,
    timerDeadlines: Map<String, Long>,
    timerTargets: Map<String, Boolean>,
    scheduleOnTimes: Map<String, String>,
    scheduleOffTimes: Map<String, String>,
    scheduleEnabled: Map<String, Boolean>,
    clockNow: Long
) {
    val key = "${device.id}:$index"
    val timerDeadline = timerDeadlines[key] ?: 0L
    val timerActive = timerDeadline > clockNow
    val timerRemaining = ((timerDeadline - clockNow).coerceAtLeast(0L) / 1000L)
    val enabled = scheduleEnabled[key] ?: false
    val onTime = scheduleOnTimes[key] ?: "08:00"
    val offTime = scheduleOffTimes[key] ?: "17:00"
    val nextSchedule = nextScheduleCountdown(onTime, offTime, enabled, clockNow)
    val name = device.relayNames.split(',').getOrNull(index)?.trim().orEmpty().ifBlank { "Relay ${index + 1}" }
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Timer: ${if (timerActive) "AKTIF → ${if (timerTargets[key] == true) "ON" else "OFF"}" else "NONAKTIF"}", style = MaterialTheme.typography.labelSmall, color = if (timerActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(if (timerActive) formatCountdown(timerRemaining) else "—:—:—", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Jadwal: ${if (enabled) "$onTime ON · $offTime OFF" else "NONAKTIF"}", style = MaterialTheme.typography.labelSmall, color = if (enabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(if (enabled) "${formatCountdown(nextSchedule.first)} → ${nextSchedule.second}" else "—:—:—", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatCountdown(totalSeconds: Long): String {
    val seconds = totalSeconds.coerceAtLeast(0L)
    val days = seconds / 86400
    val hours = (seconds % 86400) / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (days > 0) "%d hari %02d:%02d:%02d".format(days, hours, minutes, secs)
    else "%02d:%02d:%02d".format(hours, minutes, secs)
}

private fun nextScheduleCountdown(onTime: String, offTime: String, active: Boolean, nowMillis: Long): Pair<Long, String> {
    if (!active) return 0L to "—"
    fun parse(value: String): java.time.LocalTime? = runCatching { java.time.LocalTime.parse(value) }.getOrNull()
    val now = java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(nowMillis), java.time.ZoneId.systemDefault())
    val candidates = listOfNotNull(
        parse(onTime)?.let { now.toLocalDate().atTime(it).let { t -> if (t.isAfter(now)) t else t.plusDays(1) } to "ON" },
        parse(offTime)?.let { now.toLocalDate().atTime(it).let { t -> if (t.isAfter(now)) t else t.plusDays(1) } to "OFF" }
    )
    val next = candidates.minByOrNull { java.time.Duration.between(now, it.first).seconds } ?: return 0L to "Waktu belum valid"
    return java.time.Duration.between(now, next.first).seconds.coerceAtLeast(0L) to next.second
}

@Composable
private fun DashboardSummaryHeader(
    modifier: Modifier = Modifier,
    totalDevices: Int,
    onlineDevices: Int,
    activeRelays: Int,
    totalRelays: Int
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                 .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Ringkasan Sistem",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )

                }

            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Router,
                    label = "Online",
                    value = "$onlineDevices/$totalDevices",
                    accentColor = MaterialTheme.colorScheme.secondary
                )
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Bolt,
                    label = "Relay Aktif",
                    value = "$activeRelays/$totalRelays",
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun StatChipCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column {
                Text(
                    value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyDeviceState(onAddClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Devices,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Belum Ada Perangkat ESP32",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Tambahkan node ESP32 pertama Anda untuk mulai mengontrol relay melalui Blynk HTTPS, Blynk MQTT, atau Broker Mandiri.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Tambah Perangkat Sekarang")
            }
        }
    }
}

@Composable
private fun SimpleSwitchPanel(
    device: EspDeviceEntity,
    relayStates: Map<String, Boolean>,
    relayBusy: Map<String, Boolean>,
    onRelayToggle: (Int, Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Saklar Relay", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Kontrol ON/OFF langsung", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        repeat(device.relayCount) { index ->
            val key = "${device.id}:$index"
            val known = relayStates.containsKey(key)
            val name = device.relayNames.split(',').getOrNull(index)?.trim().orEmpty().ifBlank { "Channel ${index + 1}" }
            RelayControlRow(
                index = index,
                relayName = name,
                known = known,
                isOn = relayStates[key] == true,
                isBusy = relayBusy[key] == true,
                onTurnOn = { onRelayToggle(index, true) },
                onTurnOff = { onRelayToggle(index, false) }
            )
        }
    }
}

@Composable
fun DeviceCard(
    device: EspDeviceEntity,
    relayStates: Map<String, Boolean>,
    relayBusy: Map<String, Boolean> = emptyMap(),
    timerDeadlines: Map<String, Long>,
    timerTargets: Map<String, Boolean>,
    scheduleOnTimes: Map<String, String>,
    scheduleOffTimes: Map<String, String>,
    scheduleEnabled: Map<String, Boolean>,
    clockNow: Long,
    online: Boolean?,
    onRelayToggle: (Int, Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember(device.id) { mutableStateOf(true) }

    val statusColor by animateColorAsState(
        targetValue = when (online) {
            true -> MaterialTheme.colorScheme.secondary
            false -> MaterialTheme.colorScheme.error
            null -> MaterialTheme.colorScheme.tertiary
        },
        label = "statusColor"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (online == true) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Memory,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            device.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                device.location.ifBlank { "Lokasi belum diatur" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    // Online Status Badge
                    Surface(
                        shape = CircleShape,
                        color = statusColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .alpha(if (online == true) pulseAlpha else 1f)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Text(
                                when (online) {
                                    true -> "ONLINE"
                                    false -> "OFFLINE"
                                    null -> "MENUNGGU"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = statusColor
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Protocol Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            when (device.protocol) {
                                BLYNK -> "CLOUDFLARE HTTP API"
                                MQTT_BROKER, BLYNK_MQTT -> "MIGRASI HTTPS"
                                BLYNK_MQTT_CONVERTER -> "CLOUDFLARE HTTP API"
                                else -> "HTTPS DIPERLUKAN"
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Metadata Pill Strip
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetaTag(icon = Icons.Default.Cloud, text = "ID: ${device.deviceId.take(8)}")
                MetaTag(icon = Icons.Default.Tune, text = "${device.relayCount} Channel")
                MetaTag(icon = Icons.Default.Schedule, text = "${device.monitoringIntervalSec}s")
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        (0 until device.relayCount).forEach { index ->
                            val relayName = device.relayNames.split(',').getOrNull(index)?.trim()
                                ?.takeIf { it.isNotBlank() } ?: "Relay ${index + 1}"
                            val key = "${device.id}:$index"
                            val known = relayStates.containsKey(key)
                            val isOn = relayStates[key] ?: false
                            val isBusy = relayBusy[key] == true

                            RelayControlRow(
                                index = index,
                                relayName = relayName,
                                known = known,
                                isOn = isOn,
                                isBusy = isBusy,
                                onTurnOn = { onRelayToggle(index, true) },
                                onTurnOff = { onRelayToggle(index, false) }
                            )
                            AutomationRelayStatus(device, index, timerDeadlines, timerTargets, scheduleOnTimes, scheduleOffTimes, scheduleEnabled, clockNow)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Footer Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        if (expanded) "Sembunyikan Channel" else "Tampilkan ${device.relayCount} Channel",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Hapus",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus", style = MaterialTheme.typography.labelMedium)
                    }

                    FilledTonalIconButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Atur perangkat",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaTag(icon: ImageVector, text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RelayControlRow(
    index: Int,
    relayName: String,
    known: Boolean,
    isOn: Boolean,
    isBusy: Boolean,
    onTurnOn: () -> Unit,
    onTurnOff: () -> Unit
) {
    val rowBg by animateColorAsState(
        targetValue = when {
            known && isOn -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        label = "relayRowBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            known && isOn -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "relayBorderColor"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = rowBg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (known && isOn) {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PowerSettingsNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (known && isOn) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            relayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "#${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        when {
                            isBusy -> "Mengirim perintah..."
                            !known -> "Menunggu status aktual"
                            isOn -> "Aktif (ON)"
                            else -> "Nonaktif (OFF)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isBusy -> MaterialTheme.colorScheme.primary
                            known && isOn -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(
                    checked = known && isOn,
                    onCheckedChange = { enabled ->
                        if (enabled) onTurnOn() else onTurnOff()
                    },
                    enabled = !isBusy,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
                        checkedTrackColor = MaterialTheme.colorScheme.secondary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
                if (isBusy) {
                    Text("Mengirim", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                } else {
                    Text(if (known && isOn) "ON" else "OFF", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (known && isOn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun HistoryDialog(
    events: List<RelayEventEntity>,
    onDismiss: () -> Unit,
    onClear: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                Icons.Default.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                "Riwayat Aktivitas Relay",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            if (events.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Belum ada aktivitas tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(events, key = { it.id }) { event ->
                        val isCommand = event.eventType == "COMMAND"
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    if (isCommand) Icons.Default.Bolt else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isCommand) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${event.deviceName} · ${event.relayName}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        "${if (isCommand) "Perintah" else "Status"}: ${event.detail}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        DateFormat.getDateTimeInstance().format(Date(event.timestamp)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Tutup")
            }
        },
        dismissButton = {
            if (events.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text("Bersihkan", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    )
}

@Composable
fun DeviceConfigDialog(
    initialDevice: EspDeviceEntity?,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (DeviceInput) -> Unit
) {
    val old = initialDevice

    var deviceId by remember(old?.id) {
        mutableStateOf(old?.deviceId ?: UUID.randomUUID().toString())
    }

    var name by remember(old?.id) {
        mutableStateOf(old?.name ?: "")
    }

    var location by remember(old?.id) {
        mutableStateOf(old?.location ?: "")
    }

    var protocol by remember(old?.id) {
        mutableStateOf(BLYNK)
    }

    var relayCount by remember(old?.id) {
        mutableStateOf((old?.relayCount ?: 4).toString())
    }

    var relayNames by remember(old?.id) {
        mutableStateOf(
            (old?.relayNames ?: "Lampu Ruang Tamu,Lampu Kamar,Kipas,Pompa Air")
                .split(',').map { it.trim() }
        )
    }

    var token by remember(old?.id) {
        mutableStateOf(
            old?.let {
                runCatching {
                    SecureStorage.decrypt(it.blynkTokenEncrypted)
                }.getOrDefault("")
            } ?: ""
        )
    }

    var pins by remember(old?.id) {
        mutableStateOf(
            old?.blynkVirtualPins?.takeIf { value ->
                value.split(',').all { it.trim().matches(Regex("(?i)^v\\d+$")) }
            } ?: "V0,V1,V2,V3"
        )
    }

    var host by remember(old?.id) {
        mutableStateOf(old?.mqttHost ?: "")
    }

    var port by remember(old?.id) {
        mutableStateOf((old?.mqttPort ?: 1883).toString())
    }

    var username by remember(old?.id) {
        mutableStateOf(old?.mqttUsername ?: "")
    }

    var password by remember(old?.id) {
        mutableStateOf(
            old?.let {
                runCatching {
                    SecureStorage.decrypt(it.mqttPasswordEncrypted)
                }.getOrDefault("")
            } ?: ""
        )
    }

    var clientId by remember(old?.id) {
        mutableStateOf(old?.mqttClientId ?: "")
    }

    var tls by remember(old?.id) {
        mutableStateOf(old?.mqttTls ?: false)
    }

    var topics by remember(old?.id) {
        mutableStateOf(old?.mqttTopics ?: "")
    }
    var monitoringInterval by remember(old?.id) {
        mutableStateOf((old?.monitoringIntervalSec ?: 5).toString())
    }

    val count = relayCount.toIntOrNull() ?: 0
    val validPort = port.toIntOrNull()
    val validMonitoringInterval = monitoringInterval.toIntOrNull()

    val isValid = name.isNotBlank() &&
        count in 1..32 &&
        validPort != null &&
        validPort in 1..65535 &&
        validMonitoringInterval != null && validMonitoringInterval in 1..3600 &&
        deviceId.isNotBlank() &&
        when (protocol) {
            BLYNK -> token.isNotBlank() && host.startsWith("https://") && pins.split(',').count { it.isNotBlank() } >= count
            BLYNK_MQTT -> token.isNotBlank() && host.isNotBlank() && pins.split(',').count { it.isNotBlank() } >= count
            BLYNK_MQTT_CONVERTER -> token.isNotBlank() && host.isNotBlank() && pins.split(',').map { it.trim() }.count { it.matches(Regex("(?i)^v\\d+$")) } >= count
            MQTT_BROKER -> host.isNotBlank() && topics.split(',').count { it.contains('|') && it.substringBefore('|').isNotBlank() && it.substringAfter('|').isNotBlank() } >= count
            else -> false
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                if (old == null) "Tambah Perangkat ESP32" else "Pengaturan Perangkat",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 540.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ConfigSection("INFORMASI PERANGKAT")

                ConfigField(
                    value = name,
                    onChange = { name = it },
                    label = "Nama perangkat"
                )

                ConfigField(
                    value = location,
                    onChange = { location = it },
                    label = "Lokasi perangkat"
                )

                ConfigField(
                    value = deviceId,
                    onChange = { deviceId = it },
                    label = "Device ID"
                )

                ConfigField(
                    value = relayCount,
                    onChange = {
                        if (it.length <= 2 && it.all(Char::isDigit)) {
                            relayCount = it
                        }
                    },
                    label = "Jumlah relay (1–32)",
                    number = true
                )

                ConfigSection("NAMA SETIAP RELAY")
                if (count in 1..32) {
                    repeat(count) { index ->
                        val currentName = relayNames.getOrNull(index)?.takeIf { it.isNotBlank() } ?: "Relay ${index + 1}"
                        ConfigField(
                            value = currentName,
                            onChange = { value ->
                                val updated = relayNames.toMutableList()
                                while (updated.size <= index) updated.add("Relay ${updated.size + 1}")
                                updated[index] = value
                                relayNames = updated
                            },
                            label = "Nama Relay ${index + 1}"
                        )
                    }
                } else {
                    Text(
                        "Masukkan jumlah relay antara 1 dan 32 untuk mengatur nama masing-masing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ConfigSection("PROTOKOL KONEKSI")
                if (old != null && old.protocol != BLYNK && old.protocol != BLYNK_MQTT_CONVERTER) {
                    InfoNoteCard(
                        "Perangkat ini tersimpan dengan konfigurasi MQTT lama. Pilihan MQTT sudah dinonaktifkan. " +
                            "Masukkan Auth Token Blynk dan pastikan Virtual Pin relay benar (misalnya V0,V1,V2,V3), " +
                            "kemudian simpan untuk migrasi ke HTTPS API."
                    )
                }

                ProtocolChoice(
                    protocol = protocol,
                    onChange = {
                        protocol = it
                        if (it == BLYNK_MQTT || it == BLYNK_MQTT_CONVERTER) {
                            if (host.isBlank()) host = "sgp1.blynk.cloud"
                            if (port == "1883") port = "8883"
                            if (username.isBlank()) username = "device"
                            if (it == BLYNK_MQTT && (pins.isBlank() || pins == "V0,V1,V2,V3")) {
                                pins = (0 until (relayCount.toIntOrNull() ?: 4)).joinToString(",") { "Relay${it + 1}" }
                            }
                            if (it == BLYNK_MQTT_CONVERTER && pins.isBlank()) {
                                pins = (0 until (relayCount.toIntOrNull() ?: 4)).joinToString(",") { "V$it" }
                            }
                            tls = true
                        }
                    }
                )

                when (protocol) {
                    BLYNK -> {
                        ConfigSection("CLOUDFLARE HTTP API")

                        ConfigField(
                            value = host,
                            onChange = { host = it },
                            label = "Cloudflare Worker URL (https://...)"
                        )

                        ConfigField(
                            value = token,
                            onChange = { token = it },
                            label = "Device API Key",
                            secret = true
                        )

                        ConfigField(
                            value = pins,
                            onChange = { pins = it },
                            label = "Virtual Pin (contoh V0,V1,V2,V3)"
                        )

                        InfoNoteCard(
                            "APK dan ESP32 memakai Cloudflare Worker HTTPS API yang sama. Device ID harus sama dengan ID yang didaftarkan di D1; API key harus cocok."
                        )
                    }

                    BLYNK_MQTT, BLYNK_MQTT_CONVERTER -> {
                        ConfigSection(if (protocol == BLYNK_MQTT) "BLYNK MQTT DEVICE API" else "BLYNK MQTT DATA CONVERTER")

                        ConfigField(
                            value = host,
                            onChange = { host = it },
                            label = "Blynk MQTT Regional Server (contoh sgp1.blynk.cloud)"
                        )

                        ConfigField(
                            value = port,
                            onChange = { port = it },
                            label = "Port",
                            number = true
                        )

                        InfoNoteCard("Username resmi Blynk: device (otomatis).")

                        ConfigField(
                            value = token,
                            onChange = { token = it },
                            label = "Blynk Auth Token / Password",
                            secret = true
                        )

                        ConfigField(
                            value = clientId,
                            onChange = { clientId = it },
                            label = "Client ID"
                        )

                        if (protocol == BLYNK_MQTT) {
                            ConfigField(
                                value = pins,
                                onChange = { pins = it },
                                label = "Nama Datastream Blynk (contoh Relay1,Relay2)"
                            )
                            InfoNoteCard(
                                "Mode standar memakai ds/NamaDatastream dan downlink/ds/NamaDatastream. Hindari dua sesi MQTT bersamaan memakai Auth Token perangkat yang sama."
                            )
                        } else {
                            ConfigField(
                                value = pins,
                                onChange = { pins = it },
                                label = "Virtual Pin Blynk untuk kontrol APK (V0,V1,V2,V3)"
                            )
                            ConfigField(
                                value = topics,
                                onChange = { topics = it },
                                label = "Catatan mapping Converter (opsional)"
                            )
                            InfoNoteCard(
                                "APK mengontrol dan membaca relay melalui Cloudflare HTTPS API pada Virtual Pin V0–V3. ESP32 memakai MQTT Data Converter. Pemetaan Datastream ke topic MQTT dilakukan oleh script Converter di Blynk Console; kolom catatan mapping di atas tidak dipakai untuk koneksi APK dan boleh dikosongkan."
                            )
                        }
                        TlsOption(tls) { tls = it }
                    }

                    MQTT_BROKER -> {
                        ConfigSection("MQTT BROKER MANDIRI")

                        ConfigField(
                            value = host,
                            onChange = { host = it },
                            label = "Broker Host / IP"
                        )

                        ConfigField(
                            value = port,
                            onChange = { port = it },
                            label = "Broker Port",
                            number = true
                        )

                        ConfigField(
                            value = username,
                            onChange = { username = it },
                            label = "Username"
                        )

                        ConfigField(
                            value = password,
                            onChange = { password = it },
                            label = "Password",
                            secret = true
                        )

                        ConfigField(
                            value = clientId,
                            onChange = { clientId = it },
                            label = "Client ID"
                        )

                        TlsOption(tls) { tls = it }

                        ConfigField(
                            value = topics,
                            onChange = { topics = it },
                            label = "Topic per relay: cmd/relay1|state/relay1, cmd/relay2|state/relay2"
                        )
                    }
                }

                if (!isValid) {
                    val reason = when {
                        name.isBlank() -> "Nama perangkat wajib diisi."
                        count !in 1..32 -> "Jumlah relay harus 1–32."
                        validPort == null || validPort !in 1..65535 -> "Port harus 1–65535."
                        validMonitoringInterval == null || validMonitoringInterval !in 1..3600 -> "Interval monitoring harus 1–3600 detik."
                        deviceId.isBlank() -> "Device ID tidak boleh kosong."
                        protocol == BLYNK_MQTT_CONVERTER && token.isBlank() -> "Blynk Auth Token wajib diisi."
                        protocol == BLYNK_MQTT_CONVERTER && host.isBlank() -> "Host Blynk wajib diisi (sgp1.blynk.cloud)."
                        protocol == BLYNK_MQTT_CONVERTER && pins.split(',').map { it.trim() }.count { it.matches(Regex("(?i)^v\\d+$")) } < count -> "Isi minimal $count Virtual Pin valid: V0,V1,V2,V3."
                        protocol == BLYNK && token.isBlank() -> "Device API Key wajib diisi."
                        protocol == BLYNK && !host.startsWith("https://") -> "Cloudflare Worker URL HTTPS wajib diisi."
                        protocol == BLYNK && pins.split(',').count { it.isNotBlank() } < count -> "Virtual Pin belum lengkap."
                        protocol == BLYNK_MQTT && (token.isBlank() || host.isBlank()) -> "Host dan Auth Token Blynk wajib diisi."
                        protocol == BLYNK_MQTT && pins.split(',').count { it.isNotBlank() } < count -> "Nama Datastream belum lengkap."
                        protocol == MQTT_BROKER && host.isBlank() -> "Host MQTT wajib diisi."
                        protocol == MQTT_BROKER -> "Mapping topic MQTT belum lengkap."
                        else -> "Periksa kembali kolom wajib."
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                reason,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                ConfigSection("MONITORING")
                ConfigField(
                    value = monitoringInterval,
                    onChange = { value -> if (value.length <= 4 && value.all(Char::isDigit)) monitoringInterval = value },
                    label = "Interval monitoring (detik, 1–3600)",
                    number = true
                )

                ConfigSection("KEAMANAN")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "Token dan password dienkripsi AES-256 GCM sebelum disimpan. Untuk Blynk Data Converter, APK menggunakan HTTPS API dan Virtual Pin; pemetaan topic MQTT dikelola oleh script Converter di Blynk Console.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isValid && !saving,
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    onSave(
                        DeviceInput(
                            deviceId = deviceId.trim(),
                            name = name.trim(),
                            location = location.trim(),
                            protocol = protocol,
                            relayCount = count,
                            relayNames = (0 until count).joinToString(",") { index ->
                                relayNames.getOrNull(index)?.trim()?.takeIf { it.isNotBlank() } ?: "Relay ${index + 1}"
                            },
                            blynkToken = token,
                            blynkVirtualPins = pins.trim(),
                            mqttHost = host.trim(),
                            mqttPort = validPort ?: 1883,
                            mqttUsername = username.trim(),
                            mqttPassword = password,
                            mqttClientId = clientId.trim(),
                            mqttTls = tls,
                            mqttTopics = topics.trim(),
                            monitoringIntervalSec = validMonitoringInterval ?: 5
                        )
                    )
                }
            ) {
                Text(if (saving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !saving
            ) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun InfoNoteCard(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(10.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ConfigSection(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        ),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
fun ConfigField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    number: Boolean = false,
    secret: Boolean = false
) {
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = !label.contains("Topic", ignoreCase = true) &&
            !label.contains("Nama relay", ignoreCase = true),
        visualTransformation = if (secret && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = if (secret) {
            {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) "Sembunyikan" else "Tampilkan"
                    )
                }
            }
        } else null,
        keyboardOptions = if (number) {
            KeyboardOptions(keyboardType = KeyboardType.Number)
        } else {
            KeyboardOptions.Default
        }
    )
}

@Composable
fun ProtocolChoice(
    protocol: String,
    onChange: (String) -> Unit
) {
    // MQTT choices are intentionally retired from the UI. Legacy values remain
    // in the Room schema only so existing installations can be migrated safely.
    val options = listOf(BLYNK to "Cloudflare HTTP API")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (key, label) ->
            val selected = protocol == key
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onChange(key) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                },
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = null
                    )
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun TlsOption(
    enabled: Boolean,
    onChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "TLS / SSL",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    "Gunakan koneksi terenkripsi",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = onChange
            )
        }
    }
}
