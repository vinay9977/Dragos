package com.dragos.test.domain

import com.dragos.test.NotFoundException
import com.dragos.test.UnauthorizedException
import com.dragos.test.model.AuthToken
import com.dragos.test.model.CAN_READ_CUSTOMER
import com.dragos.test.model.CAN_WRITE_CUSTOMER
import com.dragos.test.model.Customer
import com.dragos.test.model.CustomerCreate
import com.dragos.test.model.CustomerFindCriteria
import com.dragos.test.model.CustomerId
import com.dragos.test.model.CustomerUpdate
import com.dragos.test.model.Privilege
import com.dragos.test.repository.CustomerRepository
import com.dragos.test.repository.PrivilegesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.onEmpty
import java.time.Clock
import java.time.OffsetDateTime

class CustomerService(
    private val customerRepository: CustomerRepository,
    private val privilegesRepository: PrivilegesRepository,
    private val clock: Clock,
) {
    /**
     * Creates a new [Customer]. [AuthToken] must resolve to having [CAN_WRITE_CUSTOMER] privilege.
     *
     * @param model     customer data
     * @param authToken used to resolve the requester's privileges
     * @return the created [Customer]
     */
    suspend fun create(model: CustomerCreate, authToken: AuthToken): Customer {
        checkPrivilege(authToken, CAN_WRITE_CUSTOMER)
        return customerRepository.insert(model, OffsetDateTime.now(clock))
    }

    /**
     * Gets one [Customer] by ID. [AuthToken] must resolve to having [CAN_READ_CUSTOMER] privilege.
     *
     * @param id        the customer's ID
     * @param authToken used to resolve the requester's privileges
     * @return the [Customer]
     * @throws NotFoundException if no customer found with ID
     */
    @Throws(NotFoundException::class)
    suspend fun getOne(id: CustomerId, authToken: AuthToken): Customer {
        checkPrivilege(authToken, CAN_READ_CUSTOMER)
        return customerRepository.findOne(id) ?: throw NotFoundException("could not find customer with id $id")
    }

    /**
     * Gets many [Customer]s by [CustomerFindCriteria]. [AuthToken] must resolve to having [CAN_READ_CUSTOMER] privilege.
     *
     * @param criteria  the filter criteria
     * @param authToken used to resolve the requester's privileges
     * @return the [Customer]
     * @throws NotFoundException if no customer found with ID
     */
    suspend fun getMany(criteria: CustomerFindCriteria, authToken: AuthToken): Flow<Customer> {
        checkPrivilege(authToken, CAN_READ_CUSTOMER)
        return customerRepository.find(criteria)
    }

    /**
     * Updates one [Customer] by ID. [AuthToken] must resolve to having [CAN_WRITE_CUSTOMER] privilege.
     *
     * @param id        the customer's ID
     * @param authToken used to resolve the requester's privileges
     * @return the [Customer]
     * @throws NotFoundException if no customer found with ID
     */
    @Throws(NotFoundException::class)
    suspend fun update(id: CustomerId, update: CustomerUpdate, authToken: AuthToken): Customer {
        checkPrivilege(authToken, CAN_WRITE_CUSTOMER)
        return customerRepository.update(id, update) ?: throw NotFoundException("could not find customer with id $id")
    }

    /**
     * Deletes one [Customer] by ID. [AuthToken] must resolve to having [CAN_WRITE_CUSTOMER] privilege.
     *
     * @param id        the customer's ID
     * @param authToken used to resolve the requester's privileges
     * @return the [Customer]
     * @throws NotFoundException if no customer found with ID
     */
    @Throws(NotFoundException::class)
    suspend fun delete(id: CustomerId, authToken: AuthToken): Customer {
        checkPrivilege(authToken, CAN_WRITE_CUSTOMER)
        return customerRepository.delete(id) ?: throw NotFoundException("could not find customer with id $id")
    }

    suspend fun checkPrivilege(authToken: AuthToken, requiredPrivilege: Privilege) {
        privilegesRepository.getPrivileges(authToken)
            .filter { it == requiredPrivilege }
            .onEmpty { throw UnauthorizedException("must have '$requiredPrivilege' privilege") }
    }
}
