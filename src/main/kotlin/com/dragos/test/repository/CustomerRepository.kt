package com.dragos.test.repository

import com.dragos.test.model.Customer
import com.dragos.test.model.CustomerCreate
import com.dragos.test.model.CustomerFindCriteria
import com.dragos.test.model.CustomerId
import com.dragos.test.model.CustomerUpdate
import kotlinx.coroutines.flow.Flow
import java.time.OffsetDateTime

interface CustomerRepository {

    /**
     * Inserts a new [Customer].
     *
     * @param create customer data
     * @param now    the current time
     * @return the created [Customer]
     */
    suspend fun insert(create: CustomerCreate, now: OffsetDateTime): Customer

    /**
     * Finds one [Customer] by ID.
     *
     * @param id the customer's ID
     * @return the [Customer] (null if not found)
     */
    suspend fun findOne(id: CustomerId): Customer?

    /**
     * Finds [Customer]s by [CustomerFindCriteria].
     *
     * @param criteria the criteria to find customers that match
     * @return a [Flow] of customers (empty if none match the criteria)
     */
    suspend fun find(criteria: CustomerFindCriteria): Flow<Customer>

    /**
     * Updates one [Customer] by ID with [CustomerUpdate].
     *
     * @param id     the customer's ID
     * @param update the update fields
     * @return the updated [Customer] (null if not found)
     */
    suspend fun update(id: CustomerId, update: CustomerUpdate): Customer?

    /**
     * Deletes one [Customer] by ID.
     *
     * @param id the customer's ID
     * @return the deleted [Customer] (null if not found)
     */
    suspend fun delete(id: CustomerId): Customer?
}
