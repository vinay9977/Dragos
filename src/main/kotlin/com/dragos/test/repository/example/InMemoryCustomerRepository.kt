package com.dragos.test.repository.example

import com.dragos.test.model.Customer
import com.dragos.test.model.CustomerCreate
import com.dragos.test.model.CustomerFindCriteria
import com.dragos.test.model.CustomerId
import com.dragos.test.model.CustomerUpdate
import com.dragos.test.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import java.time.OffsetDateTime

class InMemoryCustomerRepository : CustomerRepository {
    private var nextId: CustomerId = 1
    private val data = mutableMapOf<CustomerId, Customer>()

    override suspend fun insert(create: CustomerCreate, now: OffsetDateTime): Customer = Customer(
        id = nextId++,
        name = create.name,
        createdAt = now,
        lastLoggedInAt = now,
    ).also { data[it.id] = it }

    override suspend fun findOne(id: CustomerId): Customer? = data[id]

    override suspend fun find(criteria: CustomerFindCriteria): Flow<Customer> = data.values
        .filter { customer ->
            criteria.nameStartsWith?.let { nameStartsWith -> customer.name.startsWith(nameStartsWith) } != false &&
                criteria.createdBefore?.let { createdBefore -> customer.createdAt < createdBefore } != false &&
                criteria.createdAfter?.let { createdAfter -> customer.createdAt < createdAfter } != false &&
                criteria.lastLoggedInBefore?.let { lastLoggedInBefore -> customer.lastLoggedInAt < lastLoggedInBefore } != false &&
                criteria.lastLoggedInAfter?.let { lastLoggedInAfter -> customer.lastLoggedInAt < lastLoggedInAfter } != false
        }.asFlow()

    override suspend fun update(id: CustomerId, update: CustomerUpdate): Customer? = data[id]?.let { existing ->
        existing.copy(name = update.name ?: existing.name).also { data[it.id] = it }
    }

    override suspend fun delete(id: CustomerId): Customer? = data.remove(id)
}
