package com.dragos.test

import com.dragos.test.api.v1.ApiV1.apiV1
import com.dragos.test.domain.CustomerService
import com.dragos.test.repository.CustomerRepository
import com.dragos.test.repository.PrivilegesRepository
import com.dragos.test.repository.example.InMemoryCustomerRepository
import com.dragos.test.repository.example.SlowPrivilegesRepository
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.jackson.jackson
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.ApplicationStopping
import io.ktor.server.application.ServerReady
import io.ktor.server.application.install
import io.ktor.server.plugins.callid.CallId
import io.ktor.server.plugins.callid.callIdMdc
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.forwardedheaders.ForwardedHeaders
import io.ktor.server.plugins.forwardedheaders.XForwardedHeaders
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

private val log = KotlinLogging.logger {}

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    monitor()

    install(ForwardedHeaders)
    install(XForwardedHeaders)
    install(CallId) {
        header(HttpHeaders.XRequestId)
        verify { callId: String ->
            callId.isNotEmpty()
        }
    }
    install(CallLogging) { callIdMdc("call-id") }
    install(ContentNegotiation) {
        jackson {
            registerModules(JavaTimeModule())
            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        }
    }
    install(Koin) {
        slf4jLogger()
        modules(customerModule())
    }
    install(StatusPages) {
        exception<Throwable>(ErrorHandler::handleError)
    }

    routing {
        route("api/v1") {
            apiV1()
        }
    }
}

fun Application.monitor() {
    monitor.subscribe(ServerReady) { log.info { "Server ready to accept connections." } }
    monitor.subscribe(ApplicationStopping) { log.info { "Stopping application..." } }
    monitor.subscribe(ApplicationStopped) { log.info { "Application stopped." } }
}

fun Application.customerModule() = module {
    single<Clock> {
        val lockTimeTo = environment.config.propertyOrNull("app.lockTimeTo")?.getString()?.toLong()

        lockTimeTo?.let { Clock.fixed(Instant.ofEpochSecond(lockTimeTo), ZoneOffset.UTC) } ?: Clock.systemUTC()
    }
    singleOf<CustomerRepository>(::InMemoryCustomerRepository)
    single<PrivilegesRepository> {
        val privilegesYaml =
            checkNotNull(environment.config.propertyOrNull("app.examplePrivilegesYamlPath")?.getString()) {
                "app.examplePrivilegesYamlPath is a required argument"
            }
        SlowPrivilegesRepository(privilegesYaml)
    }
    singleOf(::CustomerService)
}
