package tiea207.projekti.services

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal object AppHttpClient {
    val client = HttpClient(Android) {
        install(HttpTimeout) {
            requestTimeoutMillis = 10000
            connectTimeoutMillis = 10000
            socketTimeoutMillis = 10000
        }

        install(ContentNegotiation) {
            json(Json {
                // Use prettyPrint only for debug builds for better performance
                prettyPrint = true //BuildConfig.DEBUG
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }
}