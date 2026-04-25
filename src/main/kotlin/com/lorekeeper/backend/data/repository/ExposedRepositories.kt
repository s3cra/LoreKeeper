package com.lorekeeper.backend.data.repository

import com.lorekeeper.backend.db.DatabaseFactory.dbQuery
import com.lorekeeper.backend.db.ItemsTable
import com.lorekeeper.backend.db.SessionsTable
import com.lorekeeper.backend.db.UniversesTable
import com.lorekeeper.backend.db.UsersTable
import com.lorekeeper.backend.db.toUuid
import com.lorekeeper.backend.domain.model.ItemType
import com.lorekeeper.backend.domain.model.LoreItem
import com.lorekeeper.backend.domain.model.Universe
import com.lorekeeper.backend.domain.model.User
import com.lorekeeper.backend.domain.repository.ItemRepository
import com.lorekeeper.backend.domain.repository.SessionRepository
import com.lorekeeper.backend.domain.repository.UniverseRepository
import com.lorekeeper.backend.domain.repository.UserRepository
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.like
import org.jetbrains.exposed.sql.andWhere
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import java.util.UUID

class ExposedUserRepository : UserRepository {
    override suspend fun create(email: String, password: String): User = dbQuery {
        val id = UUID.randomUUID()
        UsersTable.insert {
            it[UsersTable.id] = id
            it[UsersTable.email] = email
            it[UsersTable.password] = password
        }
        User(id = id.toString(), email = email, password = password)
    }

    override suspend fun findByEmail(email: String): User? = dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.email eq email }
            .limit(1)
            .firstOrNull()
            ?.toUser()
    }

    override suspend fun findById(id: String): User? = dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.id eq id.toUuid() }
            .limit(1)
            .firstOrNull()
            ?.toUser()
    }
}

class ExposedSessionRepository : SessionRepository {
    override suspend fun createSession(userId: String): String = dbQuery {
        val token = UUID.randomUUID().toString()
        SessionsTable.insert {
            it[SessionsTable.token] = token
            it[SessionsTable.userId] = userId.toUuid()
        }
        token
    }

    override suspend fun findUserIdByToken(token: String): String? = dbQuery {
        SessionsTable.selectAll()
            .where { SessionsTable.token eq token }
            .limit(1)
            .firstOrNull()
            ?.get(SessionsTable.userId)
            ?.toString()
    }
}

class ExposedUniverseRepository : UniverseRepository {
    override suspend fun findByOwner(ownerId: String): List<Universe> = dbQuery {
        UniversesTable.selectAll()
            .where { UniversesTable.ownerId eq ownerId.toUuid() }
            .map { it.toUniverse() }
            .sortedBy { it.name.lowercase() }
    }

    override suspend fun findById(id: String): Universe? = dbQuery {
        UniversesTable.selectAll()
            .where { UniversesTable.id eq id.toUuid() }
            .limit(1)
            .firstOrNull()
            ?.toUniverse()
    }

    override suspend fun create(name: String, description: String, ownerId: String): Universe = dbQuery {
        val id = UUID.randomUUID()
        UniversesTable.insert {
            it[UniversesTable.id] = id
            it[UniversesTable.name] = name
            it[UniversesTable.description] = description
            it[UniversesTable.ownerId] = ownerId.toUuid()
        }
        Universe(id = id.toString(), name = name, description = description, ownerId = ownerId)
    }
}

class ExposedItemRepository : ItemRepository {
    override suspend fun create(
        title: String,
        details: String,
        universeId: String,
        tags: List<String>,
        type: ItemType,
        timelineYear: Int?,
        ownerId: String
    ): LoreItem = dbQuery {
        val id = UUID.randomUUID()
        ItemsTable.insert {
            it[ItemsTable.id] = id
            it[ItemsTable.title] = title
            it[ItemsTable.details] = details
            it[ItemsTable.universeId] = universeId.toUuid()
            it[ItemsTable.ownerId] = ownerId.toUuid()
            it[ItemsTable.type] = type.name
            it[ItemsTable.timelineYear] = timelineYear
            it[ItemsTable.tags] = tags.joinToString(",")
        }
        LoreItem(
            id = id.toString(),
            title = title,
            details = details,
            universeId = universeId,
            tags = tags,
            type = type,
            timelineYear = timelineYear,
            ownerId = ownerId
        )
    }

    override suspend fun findByUniverse(
        ownerId: String,
        universeId: String,
        type: ItemType?,
        tag: String?
    ): List<LoreItem> = dbQuery {
        val query = ItemsTable.selectAll().where { ItemsTable.ownerId eq ownerId.toUuid() }
        query.andWhere { ItemsTable.universeId eq universeId.toUuid() }
        if (type != null) query.andWhere { ItemsTable.type eq type.name }
        if (!tag.isNullOrBlank()) query.andWhere { ItemsTable.tags like "%$tag%" }

        query.map { it.toLoreItem() }.sortedBy { it.title.lowercase() }
    }

    override suspend fun timelineByUniverse(ownerId: String, universeId: String): List<LoreItem> = dbQuery {
        val query = ItemsTable.selectAll().where { ItemsTable.ownerId eq ownerId.toUuid() }
        query.andWhere { ItemsTable.universeId eq universeId.toUuid() }
        query.andWhere { ItemsTable.type eq ItemType.EVENT.name }
        query.map { it.toLoreItem() }.filter { it.timelineYear != null }.sortedBy { it.timelineYear }
    }

    override suspend fun findById(id: String): LoreItem? = dbQuery {
        ItemsTable.selectAll()
            .where { ItemsTable.id eq id.toUuid() }
            .limit(1)
            .firstOrNull()
            ?.toLoreItem()
    }

    override suspend fun delete(id: String): Boolean = dbQuery {
        ItemsTable.deleteWhere { ItemsTable.id eq id.toUuid() } > 0
    }
}

private fun org.jetbrains.exposed.sql.ResultRow.toUser(): User = User(
    id = this[UsersTable.id].toString(),
    email = this[UsersTable.email],
    password = this[UsersTable.password]
)

private fun org.jetbrains.exposed.sql.ResultRow.toUniverse(): Universe = Universe(
    id = this[UniversesTable.id].toString(),
    name = this[UniversesTable.name],
    description = this[UniversesTable.description],
    ownerId = this[UniversesTable.ownerId].toString()
)

private fun org.jetbrains.exposed.sql.ResultRow.toLoreItem(): LoreItem = LoreItem(
    id = this[ItemsTable.id].toString(),
    title = this[ItemsTable.title],
    details = this[ItemsTable.details],
    universeId = this[ItemsTable.universeId].toString(),
    tags = this[ItemsTable.tags].split(",").map { it.trim() }.filter { it.isNotBlank() },
    type = ItemType.valueOf(this[ItemsTable.type]),
    timelineYear = this[ItemsTable.timelineYear],
    ownerId = this[ItemsTable.ownerId].toString()
)
