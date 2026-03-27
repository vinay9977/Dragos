package com.dragos.test

import com.fasterxml.jackson.databind.JsonMappingException
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.JsonConvertException
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.response.respondText

private val log = KotlinLogging.logger {}

object ErrorHandler {
    suspend fun handleError(call: ApplicationCall, cause: Throwable) {
        val code = when (cause) {
            is BadRequestException,
            is IllegalArgumentException,
            is IllegalStateException,
            is JsonConvertException,
            is JsonMappingException,
            -> {
                log.info(if (log.isDebugEnabled()) cause else null) { "400: ${cause.message}" }
                HttpStatusCode.BadRequest
            }

            is UnauthenticatedException -> {
                log.info(if (log.isDebugEnabled()) cause else null) { "401: ${cause.message}" }
                HttpStatusCode.Unauthorized
            }

            is UnauthorizedException -> {
                log.warn(if (log.isDebugEnabled()) cause else null) { "403: ${cause.message}" }
                HttpStatusCode.Forbidden
            }

            is NotFoundException -> {
                log.info(if (log.isDebugEnabled()) cause else null) { "404: ${cause.message}" }
                HttpStatusCode.NotFound
            }

            is ContentConvertException -> {
                log.info(if (log.isDebugEnabled()) cause else null) { "415: ${cause.message}" }
                HttpStatusCode.UnsupportedMediaType
            }

            else -> {
                log.error(cause) { "500: ${cause.message}" }
                HttpStatusCode.InternalServerError
            }
        }

        call.respondText(cause.message ?: "", status = code)
    }
}
