package com.lorekeeper.backend.config

import io.ktor.server.config.ApplicationConfig

data class DatabaseConfig(
    val jdbcUrl: String,
    val user: String,
    val password: String,
    val driver: String,
    val maxPoolSize: Int
)

data class AppConfig(val database: DatabaseConfig) {
    companion object {
        fun from(config: ApplicationConfig): AppConfig {
            val db = runCatching { config.config("database") }.getOrNull()
            fun read(key: String, env: String, fallback: String): String {
                val fromConfig = runCatching { db?.property(key)?.getString() }.getOrNull()
                return fromConfig
                    ?: System.getenv(env)
                    ?: fallback
            }
            return AppConfig(
                database = DatabaseConfig(
                    jdbcUrl = read("jdbcUrl", "DB_JDBC_URL", "jdbc:postgresql://localhost:5432/lorekeeper"),
                    user = read("user", "DB_USER", "postgres"),
                    password = read("password", "DB_PASSWORD", "postgres"),
                    driver = read("driver", "DB_DRIVER", "org.postgresql.Driver"),
                    maxPoolSize = read("maxPoolSize", "DB_POOL_SIZE", "10").toInt()
                )
            )
        }
    }
}
