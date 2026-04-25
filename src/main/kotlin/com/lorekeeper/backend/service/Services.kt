package com.lorekeeper.backend.service

import com.lorekeeper.backend.domain.model.ItemType
import com.lorekeeper.backend.domain.model.LoreItem
import com.lorekeeper.backend.domain.model.Universe
import com.lorekeeper.backend.domain.repository.ItemRepository
import com.lorekeeper.backend.domain.repository.SessionRepository
import com.lorekeeper.backend.domain.repository.UniverseRepository
import com.lorekeeper.backend.domain.repository.UserRepository
import com.lorekeeper.backend.web.dto.AuthResponse

class AuthService(
    private val userRepo: UserRepository,
    private val sessionRepo: SessionRepository
) {
    suspend fun register(email: String, password: String): AuthResponse {
        require(email.isNotBlank()) { "Email is required" }
        require(password.length >= 6) { "Password must be at least 6 chars" }

        val normalized = email.trim().lowercase()
        if (userRepo.findByEmail(normalized) != null) error("User already exists")

        val user = userRepo.create(normalized, password)
        val token = sessionRepo.createSession(user.id)
        return AuthResponse(token = token, userId = user.id, email = user.email)
    }

    suspend fun login(email: String, password: String): AuthResponse {
        val normalized = email.trim().lowercase()
        val user = userRepo.findByEmail(normalized) ?: error("Invalid credentials")
        if (user.password != password) error("Invalid credentials")

        val token = sessionRepo.createSession(user.id)
        return AuthResponse(token = token, userId = user.id, email = user.email)
    }

    suspend fun resolveUserId(token: String): String? = sessionRepo.findUserIdByToken(token)
}

class LoreService(
    private val universeRepo: UniverseRepository,
    private val itemRepo: ItemRepository
) {
    suspend fun listUniverses(userId: String): List<Universe> = universeRepo.findByOwner(userId)

    suspend fun createUniverse(userId: String, name: String, description: String): Universe {
        require(name.isNotBlank()) { "Universe name is required" }
        return universeRepo.create(name.trim(), description.trim(), userId)
    }

    suspend fun listItems(
        userId: String,
        universeId: String,
        type: ItemType?,
        tag: String?
    ): List<LoreItem> {
        ensureUniverseOwned(userId, universeId)
        return itemRepo.findByUniverse(userId, universeId, type, tag?.trim())
    }

    suspend fun createItem(
        userId: String,
        universeId: String,
        title: String,
        details: String,
        tags: List<String>,
        type: ItemType,
        timelineYear: Int?
    ): LoreItem {
        ensureUniverseOwned(userId, universeId)
        require(title.isNotBlank()) { "Item title is required" }
        return itemRepo.create(
            title = title.trim(),
            details = details.trim(),
            universeId = universeId,
            tags = tags.map { it.trim() }.filter { it.isNotBlank() }.distinct(),
            type = type,
            timelineYear = timelineYear,
            ownerId = userId
        )
    }

    suspend fun timeline(userId: String, universeId: String): List<LoreItem> {
        ensureUniverseOwned(userId, universeId)
        return itemRepo.timelineByUniverse(userId, universeId)
    }

    suspend fun deleteItem(userId: String, itemId: String): Boolean {
        val item = itemRepo.findById(itemId) ?: return false
        if (item.ownerId != userId) return false
        return itemRepo.delete(itemId)
    }

    private suspend fun ensureUniverseOwned(userId: String, universeId: String) {
        val universe = universeRepo.findById(universeId) ?: error("Universe not found")
        if (universe.ownerId != userId) error("Universe not found")
    }
}
