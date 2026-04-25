package com.lorekeeper.backend

import com.lorekeeper.backend.config.AppConfig
import com.lorekeeper.backend.data.repository.ExposedItemRepository
import com.lorekeeper.backend.data.repository.ExposedSessionRepository
import com.lorekeeper.backend.data.repository.ExposedUniverseRepository
import com.lorekeeper.backend.data.repository.ExposedUserRepository
import com.lorekeeper.backend.db.DatabaseFactory
import com.lorekeeper.backend.service.AuthService
import com.lorekeeper.backend.service.LoreService
import com.lorekeeper.backend.web.configureRouting
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module).start(wait = true)
}

fun Application.module() {
    val cfg = AppConfig.from(environment.config)
    DatabaseFactory.init(cfg.database)

    val userRepo = ExposedUserRepository()
    val sessionRepo = ExposedSessionRepository()
    val universeRepo = ExposedUniverseRepository()
    val itemRepo = ExposedItemRepository()

    val authService = AuthService(userRepo, sessionRepo)
    val loreService = LoreService(universeRepo, itemRepo)

    install(CallLogging)
    install(ContentNegotiation) { json() }
    install(CORS) {
        anyHost()
        allowHeader(io.ktor.http.HttpHeaders.Authorization)
        allowHeader(io.ktor.http.HttpHeaders.ContentType)
        allowMethod(io.ktor.http.HttpMethod.Get)
        allowMethod(io.ktor.http.HttpMethod.Post)
        allowMethod(io.ktor.http.HttpMethod.Delete)
    }
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(
                io.ktor.http.HttpStatusCode.InternalServerError,
                com.lorekeeper.backend.web.dto.ApiError(cause.message ?: "Internal server error")
            )
        }
    }

    configureRouting(authService, loreService)
}
