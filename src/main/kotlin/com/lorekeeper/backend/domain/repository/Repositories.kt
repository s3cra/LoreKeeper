package com.lorekeeper.backend.domain.repository

import com.lorekeeper.backend.domain.model.ItemType
import com.lorekeeper.backend.domain.model.LoreItem
import com.lorekeeper.backend.domain.model.Universe
import com.lorekeeper.backend.domain.model.User

interface UserRepository {
    suspend fun create(email: String, password: String): User
    suspend fun findByEmail(email: String): User?
    suspend fun findById(id: String): User?
}

interface SessionRepository {
    suspend fun createSession(userId: String): String
    suspend fun findUserIdByToken(token: String): String?
}

interface UniverseRepository {
    suspend fun findByOwner(ownerId: String): List<Universe>
    suspend fun findById(id: String): Universe?
    suspend fun create(name: String, description: String, ownerId: String): Universe
}

interface ItemRepository {
    suspend fun create(
        title: String,
        details: String,
        universeId: String,
        tags: List<String>,
        type: ItemType,
        timelineYear: Int?,
        ownerId: String
    ): LoreItem

    suspend fun findByUniverse(
        ownerId: String,
        universeId: String,
        type: ItemType?,
        tag: String?
    ): List<LoreItem>

    suspend fun timelineByUniverse(ownerId: String, universeId: String): List<LoreItem>
    suspend fun findById(id: String): LoreItem?
    suspend fun delete(id: String): Boolean
}
