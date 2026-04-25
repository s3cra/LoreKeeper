package com.lorekeeper.backend.web

import com.lorekeeper.backend.domain.model.ItemType
import com.lorekeeper.backend.service.AuthService
import com.lorekeeper.backend.service.LoreService
import com.lorekeeper.backend.web.dto.ApiError
import com.lorekeeper.backend.web.dto.ApiMessage
import com.lorekeeper.backend.web.dto.ItemCreateRequest
import com.lorekeeper.backend.web.dto.LoginRequest
import com.lorekeeper.backend.web.dto.RegisterRequest
import com.lorekeeper.backend.web.dto.ResetRequest
import com.lorekeeper.backend.web.dto.UniverseCreateRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.configureRouting(authService: AuthService, loreService: LoreService) {
    routing {
        get("/") {
            call.respond(ApiMessage("LoreKeeper backend is running"))
        }

        route("/auth") {
            post("/register") {
                val req = call.receive<RegisterRequest>()
                runCatching { authService.register(req.email, req.password) }
                    .onSuccess { call.respond(HttpStatusCode.Created, it) }
                    .onFailure { call.respond(HttpStatusCode.BadRequest, ApiError(it.message ?: "Register failed")) }
            }

            post("/login") {
                val req = call.receive<LoginRequest>()
                runCatching { authService.login(req.email, req.password) }
                    .onSuccess { call.respond(it) }
                    .onFailure { call.respond(HttpStatusCode.Unauthorized, ApiError(it.message ?: "Invalid credentials")) }
            }

            post("/reset") {
                val req = call.receive<ResetRequest>()
                if (req.email.isBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ApiError("Email is required"))
                    return@post
                }
                call.respond(ApiMessage("Password reset instructions sent (mock)"))
            }
        }

        route("/universes") {
            get {
                val userId = call.requireUserId(authService) ?: return@get
                call.respond(loreService.listUniverses(userId))
            }

            post {
                val userId = call.requireUserId(authService) ?: return@post
                val req = call.receive<UniverseCreateRequest>()
                runCatching { loreService.createUniverse(userId, req.name, req.description) }
                    .onSuccess { call.respond(HttpStatusCode.Created, it) }
                    .onFailure { call.respond(HttpStatusCode.BadRequest, ApiError(it.message ?: "Create universe failed")) }
            }

            get("/{id}/items") {
                val userId = call.requireUserId(authService) ?: return@get
                val universeId = call.parameters["id"]
                if (universeId.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ApiError("Universe id is required"))
                    return@get
                }
                val type = call.request.queryParameters["type"]?.uppercase()?.let { runCatching { ItemType.valueOf(it) }.getOrNull() }
                val tag = call.request.queryParameters["tag"]

                runCatching { loreService.listItems(userId, universeId, type, tag) }
                    .onSuccess { call.respond(it) }
                    .onFailure {
                        val status = if ((it.message ?: "").contains("not found", true)) HttpStatusCode.NotFound else HttpStatusCode.BadRequest
                        call.respond(status, ApiError(it.message ?: "List items failed"))
                    }
            }

            post("/{id}/items") {
                val userId = call.requireUserId(authService) ?: return@post
                val universeId = call.parameters["id"]
                if (universeId.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ApiError("Universe id is required"))
                    return@post
                }
                val req = call.receive<ItemCreateRequest>()
                runCatching {
                    loreService.createItem(
                        userId = userId,
                        universeId = universeId,
                        title = req.title,
                        details = req.details,
                        tags = req.tags,
                        type = req.type,
                        timelineYear = req.timelineYear
                    )
                }.onSuccess { call.respond(HttpStatusCode.Created, it) }
                    .onFailure {
                        val status = if ((it.message ?: "").contains("not found", true)) HttpStatusCode.NotFound else HttpStatusCode.BadRequest
                        call.respond(status, ApiError(it.message ?: "Create item failed"))
                    }
            }

            get("/{id}/timeline") {
                val userId = call.requireUserId(authService) ?: return@get
                val universeId = call.parameters["id"]
                if (universeId.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ApiError("Universe id is required"))
                    return@get
                }
                runCatching { loreService.timeline(userId, universeId) }
                    .onSuccess { call.respond(it) }
                    .onFailure {
                        val status = if ((it.message ?: "").contains("not found", true)) HttpStatusCode.NotFound else HttpStatusCode.BadRequest
                        call.respond(status, ApiError(it.message ?: "Timeline failed"))
                    }
            }
        }

        delete("/items/{id}") {
            val userId = call.requireUserId(authService) ?: return@delete
            val itemId = call.parameters["id"]
            if (itemId.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, ApiError("Item id is required"))
                return@delete
            }
            val deleted = loreService.deleteItem(userId, itemId)
            if (!deleted) {
                call.respond(HttpStatusCode.NotFound, ApiError("Item not found"))
                return@delete
            }
            call.respond(ApiMessage("Item deleted"))
        }
    }
}

suspend fun io.ktor.server.application.ApplicationCall.requireUserId(authService: AuthService): String? {
    val header = request.headers[HttpHeaders.Authorization]
    if (header.isNullOrBlank() || !header.startsWith("Bearer ")) {
        respond(HttpStatusCode.Unauthorized, ApiError("Missing bearer token"))
        return null
    }
    val token = header.removePrefix("Bearer ").trim()
    val userId = authService.resolveUserId(token)
    if (userId == null) {
        respond(HttpStatusCode.Unauthorized, ApiError("Invalid token"))
        return null
    }
    return userId
}
