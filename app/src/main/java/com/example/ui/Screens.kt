package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.MainViewModel
import com.example.OsintUiState
import com.example.R
import com.example.data.SecurityLog
import com.example.security.SecurityManager
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AuthScreen(viewModel: MainViewModel, activity: FragmentActivity, onAuthenticated: () -> Unit) {
    val context = LocalContext.current
    val securityManager = remember { SecurityManager(context) }
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()
    var error by remember { mutableStateOf("") }

    LaunchedEffect(isBiometricEnabled) {
        if (!isBiometricEnabled) {
            viewModel.setAuthenticated(true)
            onAuthenticated()
        } else if (securityManager.canAuthenticate()) {
            securityManager.authenticate(activity,
                onSuccess = {
                    viewModel.setAuthenticated(true)
                    onAuthenticated()
                },
                onError = { error = it }
            )
        } else {
            viewModel.setAuthenticated(true)
            onAuthenticated()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidian),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(NeonCyan.copy(alpha = 0.1f))
                    .border(2.dp, NeonCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(50.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "MẮT THẦN SECURITY",
                color = NeonCyan,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                "Hệ thống điều tra số & OSINT",
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            if (error.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberPink.copy(alpha = 0.15f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberPink.copy(alpha = 0.5f))
                ) {
                    Text(
                        error,
                        color = CyberPink,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        error = ""
                        securityManager.authenticate(activity,
                            onSuccess = {
                                viewModel.setAuthenticated(true)
                                onAuthenticated()
                            },
                            onError = { error = it }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = DeepObsidian)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Xác thực lại", color = DeepObsidian, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: MainViewModel, navController: NavController) {
    val numlookKey by viewModel.numlookKey.collectAsStateWithLifecycle()
    val shodanKey by viewModel.shodanKey.collectAsStateWithLifecycle()
    val vtKey by viewModel.vtKey.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle(initialValue = emptyList())

    val totalConfiguredKeys = listOf(numlookKey, shodanKey, vtKey).count { !it.isNullOrBlank() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("MẮT THẦN", color = NeonCyan, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Cài đặt", tint = NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = DeepObsidian)
            )
        },
        bottomBar = { BottomNav(navController) },
        containerColor = DeepObsidian
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.hero_banner_matthan),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, DeepObsidian.copy(alpha = 0.9f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                "MẮT THẦN OSINT COMMAND",
                                color = NeonCyan,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Thu thập & phân tích tình báo mạng tích hợp AI",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // Card trạng thái nạp API Keys
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("settings") },
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (totalConfiguredKeys == 3) MatrixGreen.copy(alpha = 0.5f) else NeonCyan.copy(alpha = 0.4f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "KHOÁ API TRONG CÀI ĐẶT",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                color = if (totalConfiguredKeys > 0) MatrixGreen.copy(alpha = 0.15f) else CyberPink.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "ĐÃ NẠP $totalConfiguredKeys/3 KHOÁ",
                                    color = if (totalConfiguredKeys > 0) MatrixGreen else CyberPink,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            KeyMiniStatusBadge("NumLookup", !numlookKey.isNullOrBlank())
                            KeyMiniStatusBadge("Shodan", !shodanKey.isNullOrBlank())
                            KeyMiniStatusBadge("VirusTotal", !vtKey.isNullOrBlank())
                        }

                        if (totalConfiguredKeys < 3) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "👉 Bấm vào đây để nạp thêm khoá API trong Cài đặt",
                                color = NeonCyan,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                SecurityStatusCard()
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }

            item {
                Text("CÔNG CỤ ĐIỀU TRA", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ToolCard(
                            title = "Điện thoại",
                            subtitle = if (!numlookKey.isNullOrBlank()) "Đã sẵn sàng" else "Cần nạp key",
                            icon = Icons.Default.Phone,
                            color = NeonCyan,
                            modifier = Modifier.weight(1f)
                        ) {
                            navController.navigate("osint")
                        }
                        ToolCard(
                            title = "Địa chỉ IP",
                            subtitle = if (!shodanKey.isNullOrBlank()) "Đã sẵn sàng" else "Cần nạp key",
                            icon = Icons.Default.Public,
                            color = MatrixGreen,
                            modifier = Modifier.weight(1f)
                        ) {
                            navController.navigate("osint")
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ToolCard(
                            title = "Tài khoản",
                            subtitle = "Tra cứu mở",
                            icon = Icons.Default.AccountCircle,
                            color = CyberPink,
                            modifier = Modifier.weight(1f)
                        ) {
                            navController.navigate("osint")
                        }
                        ToolCard(
                            title = "Tên miền",
                            subtitle = if (!vtKey.isNullOrBlank()) "Đã sẵn sàng" else "Cần nạp key",
                            icon = Icons.Default.Language,
                            color = NeonCyan,
                            modifier = Modifier.weight(1f)
                        ) {
                            navController.navigate("osint")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("HOẠT ĐỘNG GẦN ĐÂY", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    if (history.isNotEmpty()) {
                        Text(
                            "Xem tất cả (${history.size})",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { navController.navigate("history") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (history.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Chưa có lịch sử tra cứu nào", color = TextSecondary, fontSize = 13.sp)
                            Text("Thực hiện tra cứu đầu tiên trong mục Tra Cứu", color = TextSecondary.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                    }
                }
            } else {
                val latest = history.take(2)
                items(latest) { log ->
                    RecentHistoryItem(log)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun KeyMiniStatusBadge(label: String, isConfigured: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isConfigured) MatrixGreen else CyberPink)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            label,
            color = if (isConfigured) TextPrimary else TextSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
fun SecurityStatusCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MatrixGreen)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("HỆ THỐNG MẮT THẦN: HOẠT ĐỘNG", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Bảo mật & mã hóa cục bộ trên thiết bị", color = TextSecondary, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun ToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(105.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TextSecondary.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
            }
            Column {
                Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun RecentHistoryItem(log: SecurityLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.8f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = when (log.type) {
                "Phone" -> Icons.Default.Phone
                "IP" -> Icons.Default.Public
                "Domain" -> Icons.Default.Language
                else -> Icons.Default.AccountCircle
            }
            val color = when (log.type) {
                "Phone" -> NeonCyan
                "IP" -> MatrixGreen
                "Domain" -> NeonCyan
                else -> CyberPink
            }
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(log.query, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(log.type, color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OsintHubScreen(viewModel: MainViewModel, navController: NavController) {
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Phone") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val numlookKey by viewModel.numlookKey.collectAsStateWithLifecycle()
    val shodanKey by viewModel.shodanKey.collectAsStateWithLifecycle()
    val vtKey by viewModel.vtKey.collectAsStateWithLifecycle()

    val clipboardManager = LocalClipboardManager.current

    val hasKeyForCurrentType = when (selectedType) {
        "Phone" -> !numlookKey.isNullOrBlank()
        "IP" -> !shodanKey.isNullOrBlank()
        "Domain" -> !vtKey.isNullOrBlank()
        else -> true // Account doesn't require third-party key
    }

    val currentServiceName = when (selectedType) {
        "Phone" -> "NumLookup API"
        "IP" -> "Shodan API"
        "Domain" -> "VirusTotal API"
        else -> ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OSINT HUB", color = NeonCyan, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Trở về", tint = NeonCyan)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.VpnKey, contentDescription = "Cài đặt khoá", tint = NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepObsidian)
            )
        },
        bottomBar = { BottomNav(navController) },
        containerColor = DeepObsidian
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OsintChip(selected = selectedType == "Phone", onClick = { selectedType = "Phone"; viewModel.resetUiState() }, label = "Điện thoại", color = NeonCyan)
                    OsintChip(selected = selectedType == "IP", onClick = { selectedType = "IP"; viewModel.resetUiState() }, label = "Địa chỉ IP", color = MatrixGreen)
                    OsintChip(selected = selectedType == "Account", onClick = { selectedType = "Account"; viewModel.resetUiState() }, label = "Tài khoản", color = CyberPink)
                    OsintChip(selected = selectedType == "Domain", onClick = { selectedType = "Domain"; viewModel.resetUiState() }, label = "Tên miền", color = NeonCyan)
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }

            // Banner trạng thái Key tương ứng
            item {
                if (selectedType != "Account") {
                    if (hasKeyForCurrentType) {
                        Surface(
                            color = MatrixGreen.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MatrixGreen.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Đã nạp $currentServiceName trong Cài đặt", color = MatrixGreen, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CyberPink.copy(alpha = 0.12f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyberPink.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = CyberPink, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Chưa nạp $currentServiceName", color = CyberPink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Để tra cứu dữ liệu thật từ $currentServiceName, hãy nạp khoá trong Cài đặt, hoặc chạy chế độ mô phỏng.",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { navController.navigate("settings") },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                        modifier = Modifier.height(34.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                    ) {
                                        Icon(Icons.Default.VpnKey, contentDescription = null, tint = DeepObsidian, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Nạp Key Ngay", color = DeepObsidian, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val sample = when (selectedType) {
                                                "Phone" -> "0901234567"
                                                "IP" -> "1.1.1.1"
                                                "Domain" -> "example.com"
                                                else -> "admin"
                                            }
                                            query = sample
                                            viewModel.lookupDemo(selectedType, sample)
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MatrixGreen),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, MatrixGreen.copy(alpha = 0.5f)),
                                        modifier = Modifier.height(34.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                    ) {
                                        Icon(Icons.Default.Science, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Thử Demo", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            item {
                val placeholderText = when (selectedType) {
                    "Phone" -> "Nhập số điện thoại (VD: 84901234567 hoặc 0901234567)"
                    "IP" -> "Nhập địa chỉ IPv4/IPv6 (VD: 8.8.8.8)"
                    "Account" -> "Nhập tên đăng nhập/username (VD: security_admin)"
                    "Domain" -> "Nhập tên miền (VD: google.com, vnexpress.net)"
                    else -> "Nhập dữ liệu..."
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Mục tiêu tra cứu ($selectedType)", color = TextSecondary) },
                    placeholder = { Text(placeholderText, color = Color.Gray, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Xoá", tint = TextSecondary)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.4f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            when (selectedType) {
                                "Phone" -> viewModel.lookupPhone(query)
                                "IP" -> viewModel.lookupIp(query)
                                "Account" -> viewModel.lookupAccount(query)
                                "Domain" -> viewModel.lookupDomain(query)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        enabled = query.isNotBlank() && uiState !is OsintUiState.Loading
                    ) {
                        if (uiState is OsintUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DeepObsidian, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ĐANG QUÉT & PHÂN TÍCH...", color = DeepObsidian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Search, contentDescription = null, tint = DeepObsidian)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("TRA CỨU NGAY", color = DeepObsidian, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!hasKeyForCurrentType && selectedType != "Account") {
                        IconButton(
                            onClick = {
                                if (query.isNotBlank()) {
                                    viewModel.lookupDemo(selectedType, query)
                                } else {
                                    query = "demo_target"
                                    viewModel.lookupDemo(selectedType, "demo_target")
                                }
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MatrixGreen.copy(alpha = 0.15f))
                                .border(1.dp, MatrixGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Default.Science, contentDescription = "Chạy thử Demo", tint = MatrixGreen)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }

            item {
                AnimatedContent(targetState = uiState) { state ->
                    when (state) {
                        is OsintUiState.MissingKey -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CyberPink)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.VpnKeyOff, contentDescription = null, tint = CyberPink)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("CHƯA CÓ KHOÁ API", color = CyberPink, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Dịch vụ ${state.serviceName} cần người dùng nạp khoá API cá nhân trước khi sử dụng.",
                                        color = TextPrimary,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { navController.navigate("settings") },
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                        ) {
                                            Text("Vào Cài Đặt Nạp Key", color = DeepObsidian, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { viewModel.lookupDemo(state.keyType, query.ifBlank { "demo" }) },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MatrixGreen)
                                        ) {
                                            Text("Dùng Thử Demo")
                                        }
                                    }
                                }
                            }
                        }
                        is OsintUiState.Success -> {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                if (state.isDemo) {
                                    Surface(
                                        color = Color(0xFFFFA000).copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFA000))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Kết quả giả lập (Demo Mode). Hãy nạp API Key trong Cài đặt để lấy dữ liệu thực.", color = Color(0xFFFFA000), fontSize = 11.sp)
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MatrixGreen.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Psychology, contentDescription = null, tint = MatrixGreen)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("ĐÁNH GIÁ AN TOÀN TỪ AI", color = MatrixGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            state.analysis ?: "Chưa có đánh giá",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.6f)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("DỮ LIỆU JSON CHI TIẾT", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            IconButton(
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(state.result))
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Sao chép", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SelectionContainerText(state.result)
                                    }
                                }
                            }
                        }
                        is OsintUiState.Error -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CyberPink.copy(alpha = 0.15f)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CyberPink)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = CyberPink)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("THÔNG BÁO LỖI", color = CyberPink, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(state.message, color = TextPrimary, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        "Mẹo: Nếu lỗi do khoá API không hợp lệ hoặc hết hạn ngạch, hãy kiểm tra lại khoá trong Cài đặt.",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                        else -> {
                            // Idle state
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.TravelExplore, contentDescription = null, tint = NeonCyan.copy(alpha = 0.5f), modifier = Modifier.size(40.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Nhập mục tiêu và bấm Tra Cứu để bắt đầu", color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SelectionContainerText(text: String) {
    androidx.compose.foundation.text.selection.SelectionContainer {
        Text(
            text = text,
            color = TextSecondary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            lineHeight = 16.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: MainViewModel, navController: NavController) {
    val history by viewModel.history.collectAsStateWithLifecycle(initialValue = emptyList())
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NHẬT KÝ BẢO MẬT", color = NeonCyan, fontWeight = FontWeight.Bold) },
                actions = {
                    if (history.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearHistory() }) {
                            Icon(Icons.Default.Delete, contentDescription = "Xoá lịch sử", tint = CyberPink)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepObsidian)
            )
        },
        bottomBar = { BottomNav(navController) },
        containerColor = DeepObsidian
    ) { padding ->
        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.HistoryToggleOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(50.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Chưa có bản ghi tra cứu nào", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(history) { log ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val icon = when (log.type) {
                                    "Phone" -> Icons.Default.Phone
                                    "IP" -> Icons.Default.Public
                                    "Domain" -> Icons.Default.Language
                                    else -> Icons.Default.AccountCircle
                                }
                                val color = when (log.type) {
                                    "Phone" -> NeonCyan
                                    "IP" -> MatrixGreen
                                    "Domain" -> NeonCyan
                                    else -> CyberPink
                                }
                                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(log.query, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(sdf.format(Date(log.timestamp)), color = TextSecondary, fontSize = 10.sp)
                            }
                            if (!log.analysis.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(log.analysis, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel, navController: NavController) {
    val numlookKey by viewModel.numlookKey.collectAsStateWithLifecycle()
    val shodanKey by viewModel.shodanKey.collectAsStateWithLifecycle()
    val vtKey by viewModel.vtKey.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()

    val testStatusMap by viewModel.keyTestStatus.collectAsStateWithLifecycle()
    val isTestingKey by viewModel.isTestingKey.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CÀI ĐẶT & NẠP KHOÁ API", color = NeonCyan, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Trở về", tint = NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepObsidian)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { BottomNav(navController) },
        containerColor = DeepObsidian
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header box giải thích
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.VpnKey, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "QUẢN LÝ KHOÁ API CÁ NHÂN",
                            color = NeonCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Các khoá API được bạn tự nạp và lưu trữ hoàn toàn cục bộ trên máy qua DataStore bảo mật. Không có server trung gian nào lưu trữ khoá của bạn.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Text("DANH SÁCH DỊCH VỤ OSINT", color = MatrixGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)

            // 1. Thẻ NumLookup API
            ApiKeyManagementCard(
                title = "NumLookup API",
                purpose = "Định danh số điện thoại, nhà mạng viễn thông & quốc gia",
                serviceId = "numlook",
                currentSavedKey = numlookKey,
                onSaveKey = { newKey ->
                    viewModel.saveNumlookKey(newKey)
                    coroutineScope.launch { snackbarHostState.showSnackbar("Đã lưu khoá NumLookup thành công!") }
                },
                onRemoveKey = {
                    viewModel.removeKey("numlook")
                    coroutineScope.launch { snackbarHostState.showSnackbar("Đã xoá khoá NumLookup.") }
                },
                onTestKey = { key -> viewModel.testKey("numlook", key) },
                isTesting = isTestingKey == "numlook",
                testResult = testStatusMap["numlook"],
                registerUrl = "https://numlookupapi.com/"
            )

            // 2. Thẻ Shodan API
            ApiKeyManagementCard(
                title = "Shodan API",
                purpose = "Quét thông tin máy chủ IP, cổng mở, dịch vụ mạng & IoT",
                serviceId = "shodan",
                currentSavedKey = shodanKey,
                onSaveKey = { newKey ->
                    viewModel.saveShodanKey(newKey)
                    coroutineScope.launch { snackbarHostState.showSnackbar("Đã lưu khoá Shodan thành công!") }
                },
                onRemoveKey = {
                    viewModel.removeKey("shodan")
                    coroutineScope.launch { snackbarHostState.showSnackbar("Đã xoá khoá Shodan.") }
                },
                onTestKey = { key -> viewModel.testKey("shodan", key) },
                isTesting = isTestingKey == "shodan",
                testResult = testStatusMap["shodan"],
                registerUrl = "https://account.shodan.io/register"
            )

            // 3. Thẻ VirusTotal API
            ApiKeyManagementCard(
                title = "VirusTotal API",
                purpose = "Phân tích tên miền độc hại, URL, cảnh báo lừa đảo & mã độc",
                serviceId = "vt",
                currentSavedKey = vtKey,
                onSaveKey = { newKey ->
                    viewModel.saveVtKey(newKey)
                    coroutineScope.launch { snackbarHostState.showSnackbar("Đã lưu khoá VirusTotal thành công!") }
                },
                onRemoveKey = {
                    viewModel.removeKey("vt")
                    coroutineScope.launch { snackbarHostState.showSnackbar("Đã xoá khoá VirusTotal.") }
                },
                onTestKey = { key -> viewModel.testKey("vt", key) },
                isTesting = isTestingKey == "vt",
                testResult = testStatusMap["vt"],
                registerUrl = "https://www.virustotal.com/gui/join-us"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("BẢO MẬT ỨNG DỤNG", color = MatrixGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)

            // Card Biometric switch
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Khoá sinh trắc học khi mở app", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Yêu cầu vân tay / khuôn mặt khi mở Mắt Thần", color = TextSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = isBiometricEnabled,
                        onCheckedChange = { viewModel.setBiometricEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepObsidian,
                            checkedTrackColor = NeonCyan,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = SurfaceDark
                        )
                    )
                }
            }

            // Nút xoá toàn bộ khoá
            OutlinedButton(
                onClick = {
                    viewModel.clearAllKeys()
                    coroutineScope.launch { snackbarHostState.showSnackbar("Đã xoá toàn bộ các khoá API đã nạp.") }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberPink),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberPink.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = CyberPink)
                Spacer(modifier = Modifier.width(8.dp))
                Text("XOÁ TOÀN BỘ KHOÁ API ĐÃ NẠP")
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun ApiKeyManagementCard(
    title: String,
    purpose: String,
    serviceId: String,
    currentSavedKey: String?,
    onSaveKey: (String) -> Unit,
    onRemoveKey: () -> Unit,
    onTestKey: (String) -> Unit,
    isTesting: Boolean,
    testResult: String?,
    registerUrl: String
) {
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current

    var inputKey by remember(currentSavedKey) { mutableStateOf(currentSavedKey ?: "") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    val isKeyConfigured = !currentSavedKey.isNullOrBlank()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isKeyConfigured) MatrixGreen.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(purpose, color = TextSecondary, fontSize = 11.sp)
                }
                Surface(
                    color = if (isKeyConfigured) MatrixGreen.copy(alpha = 0.15f) else CyberPink.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isKeyConfigured) "ĐÃ NẠP" else "CHƯA NẠP",
                        color = if (isKeyConfigured) MatrixGreen else CyberPink,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ô nhập Key
            OutlinedTextField(
                value = inputKey,
                onValueChange = { inputKey = it },
                label = { Text("Khoá API ($title)", fontSize = 12.sp) },
                placeholder = { Text("Dán khoá API của bạn vào đây...", color = Color.Gray, fontSize = 11.sp) },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Hiện/Ẩn",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = {
                            val clip = clipboardManager.getText()?.text
                            if (!clip.isNullOrBlank()) {
                                inputKey = clip.trim()
                            }
                        }) {
                            Icon(Icons.Default.ContentPaste, contentDescription = "Dán", tint = NeonCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = if (isKeyConfigured) MatrixGreen.copy(alpha = 0.5f) else TextSecondary.copy(alpha = 0.3f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(8.dp)
            )

            // Dòng kết quả kiểm tra
            if (testResult != null) {
                Spacer(modifier = Modifier.height(8.dp))
                val isSuccess = !testResult.startsWith("Lỗi")
                Surface(
                    color = if (isSuccess) MatrixGreen.copy(alpha = 0.12f) else CyberPink.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        testResult,
                        color = if (isSuccess) MatrixGreen else CyberPink,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row các nút thao tác
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Nút Lưu khoá
                Button(
                    onClick = { onSaveKey(inputKey) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    modifier = Modifier.weight(1f).height(38.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = DeepObsidian, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("LƯU KHOÁ", color = DeepObsidian, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Nút Kiểm tra (Test)
                OutlinedButton(
                    onClick = { onTestKey(inputKey) },
                    enabled = inputKey.isNotBlank() && !isTesting,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MatrixGreen),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MatrixGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.height(38.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = MatrixGreen, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("TEST", fontSize = 11.sp)
                    }
                }

                // Nút Xoá khoá
                if (isKeyConfigured) {
                    IconButton(
                        onClick = {
                            inputKey = ""
                            onRemoveKey()
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyberPink.copy(alpha = 0.15f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Xoá", tint = CyberPink, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Link lấy key miễn phí
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { uriHandler.openUri(registerUrl) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.OpenInNew, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Lấy khoá API $title miễn phí tại đây",
                    color = NeonCyan,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun OsintChip(selected: Boolean, onClick: () -> Unit, label: String, color: Color) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color,
            selectedLabelColor = DeepObsidian,
            labelColor = color,
            containerColor = Color.Transparent
        ),
        border = FilterChipDefaults.filterChipBorder(
            selected = selected,
            enabled = true,
            borderColor = color.copy(alpha = 0.4f),
            selectedBorderColor = color
        )
    )
}

@Composable
fun BottomNav(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = DeepObsidian) {
        NavigationBarItem(
            selected = currentRoute == "dashboard",
            onClick = { navController.navigate("dashboard") { launchSingleTop = true } },
            icon = { Icon(Icons.Default.Home, contentDescription = "Trang chủ") },
            label = { Text("Trang chủ", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NeonCyan,
                selectedTextColor = NeonCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = NeonCyan.copy(alpha = 0.15f)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "osint",
            onClick = { navController.navigate("osint") { launchSingleTop = true } },
            icon = { Icon(Icons.Default.Search, contentDescription = "Tra cứu") },
            label = { Text("Tra cứu", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NeonCyan,
                selectedTextColor = NeonCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = NeonCyan.copy(alpha = 0.15f)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "history",
            onClick = { navController.navigate("history") { launchSingleTop = true } },
            icon = { Icon(Icons.Default.History, contentDescription = "Nhật ký") },
            label = { Text("Nhật ký", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NeonCyan,
                selectedTextColor = NeonCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = NeonCyan.copy(alpha = 0.15f)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "settings",
            onClick = { navController.navigate("settings") { launchSingleTop = true } },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Cài đặt") },
            label = { Text("Cài đặt", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NeonCyan,
                selectedTextColor = NeonCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = NeonCyan.copy(alpha = 0.15f)
            )
        )
    }
}
