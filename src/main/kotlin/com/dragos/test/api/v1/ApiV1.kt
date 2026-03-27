package com.dragos.test.api.v1

import com.dragos.test.UnauthenticatedException
import com.dragos.test.domain.CustomerService
import com.dragos.test.model.AuthToken
import com.dragos.test.model.CustomerCreate
import com.dragos.test.model.CustomerFindCriteria
import com.dragos.test.model.CustomerUpdate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingContext
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.OffsetDateTime

object ApiV1 : KoinComponent {
    private val customerService: CustomerService by inject()

    private val RoutingContext.authToken: AuthToken
        get() = call.request.headers["AuthToken"] ?: throw UnauthenticatedException("must provide an AuthToken header")

    fun Route.apiV1() {
        route("customer") {
            post(createCustomer)
            get(getManyCustomers)

            route("{id}") {
                get(getOneCustomer)
                put(updateCustomer)
                delete(deleteCustomer)
            }
        }
    }

    private val createCustomer: suspend RoutingContext.() -> Unit = {
        val customerCreate = call.receive<CustomerCreate>()
        call.respond(customerService.create(customerCreate, authToken))
    }

    private val getManyCustomers: suspend RoutingContext.() -> Unit = {
        val findCriteria = CustomerFindCriteria(
            nameStartsWith = call.request.queryParameters["nameStartsWith"],
            createdBefore = call.request.queryParameters["createdBefore"]?.let(OffsetDateTime::parse),
            createdAfter = call.request.queryParameters["createdAfter"]?.let(OffsetDateTime::parse),
            lastLoggedInBefore = call.request.queryParameters["lastLoggedInBefore"]?.let(OffsetDateTime::parse),
            lastLoggedInAfter = call.request.queryParameters["lastLoggedInAfter"]?.let(OffsetDateTime::parse),
        )

        call.respond(customerService.getMany(findCriteria, authToken))
    }

    private val getOneCustomer: suspend RoutingContext.() -> Unit = {
        call.respond(customerService.getOne(call.parameters["id"]!!.toLong(), authToken))
    }

    private val updateCustomer: suspend RoutingContext.() -> Unit = {
        val customerUpdate = call.receive<CustomerUpdate>()
        call.respond(customerService.update(call.parameters["id"]!!.toLong(), customerUpdate, authToken))
    }

    private val deleteCustomer: suspend RoutingContext.() -> Unit = {
        call.respond(customerService.delete(call.parameters["id"]!!.toLong(), authToken))
    }
}
