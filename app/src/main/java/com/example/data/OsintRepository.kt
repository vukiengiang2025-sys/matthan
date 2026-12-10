package com.example.data

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

class MissingApiKeyException(val serviceName: String) : Exception(
    "Chưa nạp khóa API $serviceName. Vui lòng vào Cài đặt để nạp khóa trước khi tra cứu."
)

interface NumLookupService {
    @GET("v1/validate/{number}")
    suspend fun validateNumber(
        @Path("number") number: String,
        @Query("apikey") apiKey: String
    ): Map<String, Any>
}

interface ShodanService {
    @GET("shodan/host/{ip}")
    suspend fun getHostInfo(
        @Path("ip") ip: String,
        @Query("key") apiKey: String
    ): Map<String, Any>

    @GET("api-info")
    suspend fun getApiInfo(
        @Query("key") apiKey: String
    ): Map<String, Any>
}

interface VirusTotalService {
    @GET("api/v3/domains/{domain}")
    suspend fun getDomainReport(
        @Path("domain") domain: String,
        @Header("x-apikey") apiKey: String
    ): Map<String, Any>
}

class OsintRepository {
    private val numLookupRetrofit = Retrofit.Builder()
        .baseUrl("https://api.numlookupapi.com/")
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    private val shodanRetrofit = Retrofit.Builder()
        .baseUrl("https://api.shodan.io/")
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    private val vtRetrofit = Retrofit.Builder()
        .baseUrl("https://www.virustotal.com/")
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val numLookupService: NumLookupService = numLookupRetrofit.create(NumLookupService::class.java)
    val shodanService: ShodanService = shodanRetrofit.create(ShodanService::class.java)
    val vtService: VirusTotalService = vtRetrofit.create(VirusTotalService::class.java)

    suspend fun lookupPhone(number: String, apiKey: String?): Map<String, Any> {
        val key = apiKey?.trim()
        if (key.isNullOrEmpty()) {
            throw MissingApiKeyException("NumLookup (Điện thoại)")
        }
        return numLookupService.validateNumber(number, key)
    }

    suspend fun lookupIp(ip: String, apiKey: String?): Map<String, Any> {
        val key = apiKey?.trim()
        if (key.isNullOrEmpty()) {
            throw MissingApiKeyException("Shodan (Địa chỉ IP)")
        }
        return shodanService.getHostInfo(ip, key)
    }

    suspend fun lookupDomain(domain: String, apiKey: String?): Map<String, Any> {
        val key = apiKey?.trim()
        if (key.isNullOrEmpty()) {
            throw MissingApiKeyException("VirusTotal (Tên miền)")
        }
        return vtService.getDomainReport(domain, key)
    }

    suspend fun testNumLookupKey(key: String): Result<String> {
        val cleaned = key.trim()
        if (cleaned.isEmpty()) return Result.failure(Exception("Khoá API không được để trống"))
        return try {
            // Test lookup on an international number format
            val res = numLookupService.validateNumber("84901234567", cleaned)
            if (res.containsKey("valid") || res.containsKey("country_name") || res.containsKey("country_code")) {
                Result.success("Khoá NumLookup hợp lệ! Kết nối thành công.")
            } else {
                Result.success("Kết nối thành công tới NumLookup API.")
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Không thể xác thực khoá NumLookup. Kiểm tra lại khoá."))
        }
    }

    suspend fun testShodanKey(key: String): Result<String> {
        val cleaned = key.trim()
        if (cleaned.isEmpty()) return Result.failure(Exception("Khoá API không được để trống"))
        return try {
            val res = shodanService.getApiInfo(cleaned)
            val plan = res["plan"]?.toString() ?: "Cơ bản"
            Result.success("Khoá Shodan hợp lệ! Gói dịch vụ: $plan")
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Khoá Shodan không đúng hoặc đã hết hạn ngạch."))
        }
    }

    suspend fun testVtKey(key: String): Result<String> {
        val cleaned = key.trim()
        if (cleaned.isEmpty()) return Result.failure(Exception("Khoá API không được để trống"))
        return try {
            val res = vtService.getDomainReport("google.com", cleaned)
            if (res.containsKey("data")) {
                Result.success("Khoá VirusTotal hợp lệ! Kết nối thành công.")
            } else {
                Result.success("Kết nối thành công tới VirusTotal API.")
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Khoá VirusTotal không hợp lệ hoặc bị giới hạn."))
        }
    }
}
