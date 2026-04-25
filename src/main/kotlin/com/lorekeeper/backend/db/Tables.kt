package com.lorekeeper.backend.db

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object UsersTable : Table("users") {
    val id = uuid("id")
    val email = varchar("email", 255).uniqueIndex()
    val password = varchar("password", 255)
    override val primaryKey = PrimaryKey(id)
}

object SessionsTable : Table("sessions") {
    val token = varchar("token", 255)
    val userId = uuid("user_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    override val primaryKey = PrimaryKey(token)
}

object UniversesTable : Table("universes") {
    val id = uuid("id")
    val name = varchar("name", 255)
    val description = text("description")
    val ownerId = uuid("owner_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    override val primaryKey = PrimaryKey(id)
}

object ItemsTable : Table("items") {
    val id = uuid("id")
    val title = varchar("title", 255)
    val details = text("details")
    val universeId = uuid("universe_id").references(UniversesTable.id, onDelete = ReferenceOption.CASCADE)
    val ownerId = uuid("owner_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val type = varchar("type", 32)
    val timelineYear = integer("timeline_year").nullable()
    val tags = text("tags")
    override val primaryKey = PrimaryKey(id)
}
