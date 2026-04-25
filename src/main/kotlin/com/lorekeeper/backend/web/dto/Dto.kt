package com.lorekeeper.backend.web.dto

import com.lorekeeper.backend.domain.model.ItemType
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(val email: String, val password: String)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class ResetRequest(val email: String)

@Serializable
data class AuthResponse(val token: String, val userId: String, val email: String)

@Serializable
data class UniverseCreateRequest(val name: String, val description: String)

@Serializable
data class ItemCreateRequest(
    val title: String,
    val details: String,
    val tags: List<String> = emptyList(),
    val type: ItemType,
    val timelineYear: Int? = null
)

@Serializable
data class ApiMessage(val message: String)

@Serializable
data class ApiError(val error: String)
