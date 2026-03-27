package com.dragos.test.repository

import com.dragos.test.UnauthenticatedException
import com.dragos.test.model.AuthToken
import com.dragos.test.model.Privilege
import kotlinx.coroutines.flow.Flow

interface PrivilegesRepository {

    /**
     * Gets a [Flow] of [Privilege]s that are associated with the provided [AuthToken].
     *
     * @param authToken the auth token to get privileges for
     * @return the privileges associated with the provided auth token
     * @throws UnauthenticatedException if the auth token is unknown
     */
    @Throws(UnauthenticatedException::class)
    suspend fun getPrivileges(authToken: AuthToken): Flow<Privilege>
}
