package com.lorekeeper.backend.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ItemType {
    CHARACTER, EVENT, LOCATION, ARTIFACT
}

@Serializable
data class User(
    val id: String,
    val email: String,
    val password: String
)

@Serializable
data class Universe(
    val id: String,
    val name: String,
    val description: String,
    val ownerId: String
)

@Serializable
data class LoreItem(
    val id: String,
    val title: String,
    val details: String,
    val universeId: String,
    val tags: List<String>,
    val type: ItemType,
    val timelineYear: Int? = null,
    val ownerId: String
)
