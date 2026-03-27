package com.dragos.test

import com.dragos.test.model.Customer
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.datatest.withData
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.jackson.jackson
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.TestApplication
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.sync.Semaphore

object ComponentTests : BehaviorSpec({
    isolationMode = IsolationMode.SingleInstance

    data class CreateCustomerTestData(
        val description: String,
        val authToken: String,
        val name: String?,
        val expectedCode: HttpStatusCode,
    )

    lateinit var application: TestApplication
    lateinit var client: HttpClient

    beforeSpec {
        application = TestApplication {
            environment {
                config = MapApplicationConfig(
                    "app.lockTimeTo" to "1234567890",
                    "app.examplePrivilegesYamlPath" to "examplePrivileges.yml",
                )
            }
            application {
                module()
            }
        }

        client = application.createClient {
            install(ContentNegotiation) {
                jackson {
                    registerModules(JavaTimeModule())
                }
            }
        }
    }

    afterSpec {
        application.stop()
        client.close()
    }

    withData(
        nameFn = { test -> "try to create with ${test.description}" },
        CreateCustomerTestData(
            description = "no name",
            authToken = "example-readwrite",
            name = null,
            expectedCode = HttpStatusCode.BadRequest,
        ),
        CreateCustomerTestData(
            description = "no auth token",
            authToken = "",
            name = "John",
            expectedCode = HttpStatusCode.Unauthorized,
        ),
        CreateCustomerTestData(
            description = "invalid auth token",
            authToken = "blah",
            name = "John",
            expectedCode = HttpStatusCode.Unauthorized,
        ),
        CreateCustomerTestData(
            description = "insufficient privileges",
            authToken = "example-readonly",
            name = "John",
            expectedCode = HttpStatusCode.Forbidden,
        ),
    ) { (_, authToken, name, expectedCode) ->
        When("creating customer") {
            val response = client.post("api/v1/customer") {
                header("AuthToken", authToken)
                contentType(ContentType.Application.Json)
                setBody(mapOf("name" to name))
            }

            Then("Status code should be $expectedCode") {
                response.status shouldBe expectedCode
            }
        }

        When("get customers") {
            val response = client.get("api/v1/customer") {
                accept(ContentType.Application.Json)
                header("AuthToken", "example-readonly")
            }
            Then("no customers") {
                response.status shouldBe HttpStatusCode.OK
                response.body<List<Customer>>() shouldHaveSize 0
            }
        }
    }

    Context("successfully create") {
        When("creating customer") {
            val response = client.post("api/v1/customer") {
                header("AuthToken", "example-readwrite")
                contentType(ContentType.Application.Json)
                setBody(mapOf("name" to "abc"))
            }

            Then("customer should have been created") {
                response.status shouldBe HttpStatusCode.OK
            }
        }
    }

    Context("create many") {
        Given("limited parallelism") {
            val semaphore = Semaphore(8)
            When("Create 100 customers") {
                val createdCustomerIds = (1..100).map {
                    async {
                        semaphore.acquire()
                        client.post("api/v1/customer") {
                            header("AuthToken", "example-readwrite")
                            contentType(ContentType.Application.Json)
                            setBody(mapOf("name" to "abc"))
                        }.body<Customer>().id.also { semaphore.release() }
                    }
                }.awaitAll().toSet()

                Then("100 IDs should have been created") {
                    createdCustomerIds.size shouldBe 100
                }
            }
        }
    }
})
