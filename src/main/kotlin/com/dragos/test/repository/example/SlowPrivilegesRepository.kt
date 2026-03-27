package com.dragos.test.repository.example

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.decodeFromStream
import com.dragos.test.UnauthenticatedException
import com.dragos.test.model.AuthToken
import com.dragos.test.model.Privilege
import com.dragos.test.repository.PrivilegesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow

/**
 * An example [PrivilegesRepository] implementation that simulates a slow call to an external service to resolve the
 * [Privilege]s for an [AuthToken]. In reality this is just loading data from an example YAML file at initialization
 * and then upon being called, waits a second before returning.
 */
class SlowPrivilegesRepository(exampleDataSourceYmlClasspath: String) : PrivilegesRepository {
    // loads privileges by auth token mappings from a YAML file on the classpath
    private val data: Map<AuthToken, Set<Privilege>> =
        javaClass.classLoader.getResourceAsStream(exampleDataSourceYmlClasspath)?.let { yamlStream ->
            Yaml.default.decodeFromStream(yamlStream)
        } ?: emptyMap()

    /**
     * Waits a second then returns a [Flow] of [Privilege]s that are associated with the provided [AuthToken].
     *
     * @see [PrivilegesRepository.getPrivileges]
     */
    @Throws(UnauthenticatedException::class)
    override suspend fun getPrivileges(authToken: AuthToken): Flow<Privilege> {
        delay(1000)
        return data[authToken]?.asFlow() ?: throw UnauthenticatedException("invalid auth token")
    }
}
