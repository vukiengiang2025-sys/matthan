package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "security_logs")
@Serializable
data class SecurityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // Phone, IP, Domain, Username
    val query: String,
    val result: String, // JSON result
    val analysis: String? = null, // AI analysis
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class ApiKeys(
    val numlook: String = "",
    val shodan: String = "",
    val vt: String = "",
    val etherscan: String = ""
)
