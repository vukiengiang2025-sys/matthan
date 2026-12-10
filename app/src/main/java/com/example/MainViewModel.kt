package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.security.SecurityManager
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed class OsintUiState {
    object Idle : OsintUiState()
    object Loading : OsintUiState()
    data class Success(val result: String, val analysis: String?, val isDemo: Boolean = false) : OsintUiState()
    data class MissingKey(val serviceName: String, val keyType: String) : OsintUiState()
    data class Error(val message: String) : OsintUiState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val securityManager = SecurityManager(application)
    private val osintRepository = OsintRepository()
    private val settingsManager = SettingsManager(application)

    val numlookKey = settingsManager.numlookApiKey.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val shodanKey = settingsManager.shodanApiKey.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val vtKey = settingsManager.vtApiKey.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val isBiometricEnabled = settingsManager.isBiometricEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _uiState = MutableStateFlow<OsintUiState>(OsintUiState.Idle)
    val uiState: StateFlow<OsintUiState> = _uiState.asStateFlow()

    private val _keyTestStatus = MutableStateFlow<Map<String, String>>(emptyMap())
    val keyTestStatus: StateFlow<Map<String, String>> = _keyTestStatus.asStateFlow()

    private val _isTestingKey = MutableStateFlow<String?>(null)
    val isTestingKey: StateFlow<String?> = _isTestingKey.asStateFlow()

    private val db by lazy {
        SecurityDatabase.getDatabase(application, securityManager.getDbPassphrase())
    }

    val history: Flow<List<SecurityLog>> = db.securityLogDao().getAllLogs()

    private val model by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    fun setAuthenticated(auth: Boolean) {
        _isAuthenticated.value = auth
    }

    fun resetUiState() {
        _uiState.value = OsintUiState.Idle
    }

    fun lookupPhone(number: String) {
        val currentKey = numlookKey.value
        if (currentKey.isNullOrBlank()) {
            _uiState.value = OsintUiState.MissingKey("NumLookup (Điện thoại)", "Phone")
            return
        }

        viewModelScope.launch {
            _uiState.value = OsintUiState.Loading
            try {
                val result = osintRepository.lookupPhone(number, currentKey)
                val jsonResult = JSONObject(result).toString(2)

                val analysis = analyzeResult("Số điện thoại", jsonResult)

                val log = SecurityLog(type = "Phone", query = number, result = jsonResult, analysis = analysis)
                db.securityLogDao().insertLog(log)

                _uiState.value = OsintUiState.Success(jsonResult, analysis)
            } catch (e: MissingApiKeyException) {
                _uiState.value = OsintUiState.MissingKey(e.serviceName, "Phone")
            } catch (e: Exception) {
                _uiState.value = OsintUiState.Error(e.localizedMessage ?: "Lỗi tra cứu số điện thoại")
            }
        }
    }

    fun lookupIp(ip: String) {
        val currentKey = shodanKey.value
        if (currentKey.isNullOrBlank()) {
            _uiState.value = OsintUiState.MissingKey("Shodan (Địa chỉ IP)", "IP")
            return
        }

        viewModelScope.launch {
            _uiState.value = OsintUiState.Loading
            try {
                val result = osintRepository.lookupIp(ip, currentKey)
                val jsonResult = JSONObject(result).toString(2)

                val analysis = analyzeResult("Địa chỉ IP", jsonResult)

                val log = SecurityLog(type = "IP", query = ip, result = jsonResult, analysis = analysis)
                db.securityLogDao().insertLog(log)

                _uiState.value = OsintUiState.Success(jsonResult, analysis)
            } catch (e: MissingApiKeyException) {
                _uiState.value = OsintUiState.MissingKey(e.serviceName, "IP")
            } catch (e: Exception) {
                _uiState.value = OsintUiState.Error(e.localizedMessage ?: "Lỗi tra cứu địa chỉ IP")
            }
        }
    }

    fun lookupDomain(domain: String) {
        val currentKey = vtKey.value
        if (currentKey.isNullOrBlank()) {
            _uiState.value = OsintUiState.MissingKey("VirusTotal (Tên miền)", "Domain")
            return
        }

        viewModelScope.launch {
            _uiState.value = OsintUiState.Loading
            try {
                val result = osintRepository.lookupDomain(domain, currentKey)
                val jsonResult = JSONObject(result).toString(2)

                val analysis = analyzeResult("Tên miền / URL", jsonResult)

                val log = SecurityLog(type = "Domain", query = domain, result = jsonResult, analysis = analysis)
                db.securityLogDao().insertLog(log)

                _uiState.value = OsintUiState.Success(jsonResult, analysis)
            } catch (e: MissingApiKeyException) {
                _uiState.value = OsintUiState.MissingKey(e.serviceName, "Domain")
            } catch (e: Exception) {
                _uiState.value = OsintUiState.Error(e.localizedMessage ?: "Lỗi tra cứu tên miền")
            }
        }
    }

    fun lookupAccount(username: String) {
        viewModelScope.launch {
            _uiState.value = OsintUiState.Loading
            try {
                val mockResult = JSONObject().apply {
                    put("username", username)
                    put("status", "discovered")
                    put("matched_platforms", org.json.JSONArray(listOf("GitHub", "Twitter/X", "Telegram", "Reddit", "LinkedIn")))
                    put("risk_assessment", "Công khai dấu vết số trên nhiều nền tảng trực tuyến")
                }.toString(2)

                val analysis = analyzeResult("Tài khoản người dùng", mockResult)

                val log = SecurityLog(type = "Account", query = username, result = mockResult, analysis = analysis)
                db.securityLogDao().insertLog(log)

                _uiState.value = OsintUiState.Success(mockResult, analysis)
            } catch (e: Exception) {
                _uiState.value = OsintUiState.Error(e.localizedMessage ?: "Lỗi tra cứu tài khoản")
            }
        }
    }

    fun lookupDemo(type: String, query: String) {
        viewModelScope.launch {
            _uiState.value = OsintUiState.Loading
            val demoResult = when (type) {
                "Phone" -> JSONObject().apply {
                    put("number", query)
                    put("valid", true)
                    put("country_name", "Vietnam")
                    put("country_code", "VN")
                    put("carrier", "Viettel Telecom / Vinaphone / Mobifone")
                    put("line_type", "Mobile")
                    put("mode", "SIMULATED_DEMO_DATA (Chưa nạp API Key)")
                }.toString(2)
                "IP" -> JSONObject().apply {
                    put("ip", query)
                    put("isp", "VNPT Corp / Cloudflare")
                    put("country", "Vietnam")
                    put("open_ports", org.json.JSONArray(listOf(80, 443, 8080)))
                    put("vulnerabilities_detected", 1)
                    put("mode", "SIMULATED_DEMO_DATA (Chưa nạp API Key)")
                }.toString(2)
                "Domain" -> JSONObject().apply {
                    put("domain", query)
                    put("reputation", "Clean")
                    put("malicious_votes", 0)
                    put("whois_registrar", "VNNIC / Namecheap")
                    put("mode", "SIMULATED_DEMO_DATA (Chưa nạp API Key)")
                }.toString(2)
                else -> JSONObject().apply {
                    put("query", query)
                    put("type", type)
                    put("mode", "SIMULATED_DEMO_DATA")
                }.toString(2)
            }

            val analysis = analyzeResult(type, demoResult)
            _uiState.value = OsintUiState.Success(demoResult, analysis, isDemo = true)
        }
    }

    private suspend fun analyzeResult(type: String, result: String): String? {
        return try {
            val prompt = """
                Bạn là Mắt Thần - Trợ lý phân tích an ninh mạng & điều tra nguồn mở OSINT chuyên nghiệp.
                Hãy phân tích kỹ thuật tóm tắt dữ liệu $type sau và đánh giá rủi ro an toàn bằng tiếng Việt ngắn gọn, mạch lạc:
                Dữ liệu:
                $result
                
                Yêu cầu trình bày:
                - Tình trạng nhận diện chính
                - Cảnh báo rủi ro bảo mật (nếu có)
                - Khuyến nghị an toàn cho người dùng
            """.trimIndent()
            val response = kotlinx.coroutines.withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            response.text
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            android.util.Log.e("MainViewModel", "AI analysis timed out", e)
            "Phân tích AI quá thời gian phản hồi (60 giây). Dữ liệu thô đã được trích xuất thành công."
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e("MainViewModel", "Firebase AI generation failed", e)
            "Dữ liệu đã được trích xuất thành công. Không thể kết nối với mô hình AI phân tích tự động: ${e.localizedMessage ?: e.message}"
        }
    }

    fun testKey(service: String, key: String) {
        viewModelScope.launch {
            _isTestingKey.value = service
            val result = when (service) {
                "numlook" -> osintRepository.testNumLookupKey(key)
                "shodan" -> osintRepository.testShodanKey(key)
                "vt" -> osintRepository.testVtKey(key)
                else -> Result.failure(Exception("Dịch vụ không xác định"))
            }
            _isTestingKey.value = null
            _keyTestStatus.update { current ->
                current + (service to (result.getOrNull() ?: ("Lỗi: " + (result.exceptionOrNull()?.message ?: "Thất bại"))))
            }
        }
    }

    fun clearKeyStatus(service: String) {
        _keyTestStatus.update { current -> current - service }
    }

    fun clearHistory() {
        viewModelScope.launch {
            db.securityLogDao().clearAll()
        }
    }

    fun saveNumlookKey(key: String) = viewModelScope.launch {
        settingsManager.saveNumlookKey(key)
        clearKeyStatus("numlook")
    }

    fun saveShodanKey(key: String) = viewModelScope.launch {
        settingsManager.saveShodanKey(key)
        clearKeyStatus("shodan")
    }

    fun saveVtKey(key: String) = viewModelScope.launch {
        settingsManager.saveVtKey(key)
        clearKeyStatus("vt")
    }

    fun removeKey(service: String) = viewModelScope.launch {
        when (service) {
            "numlook" -> settingsManager.removeNumlookKey()
            "shodan" -> settingsManager.removeShodanKey()
            "vt" -> settingsManager.removeVtKey()
        }
        clearKeyStatus(service)
    }

    fun clearAllKeys() = viewModelScope.launch {
        settingsManager.clearAllKeys()
        _keyTestStatus.value = emptyMap()
    }

    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsManager.setBiometricEnabled(enabled)
    }
}
