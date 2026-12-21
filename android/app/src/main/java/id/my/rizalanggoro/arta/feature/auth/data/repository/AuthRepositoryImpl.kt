package id.my.rizalanggoro.arta.feature.auth.data.repository

import id.my.rizalanggoro.arta.core.data.AuthPrefs
import id.my.rizalanggoro.arta.core.extension.authorization
import id.my.rizalanggoro.arta.core.extension.errorMessage
import id.my.rizalanggoro.arta.feature.auth.domain.AuthSession
import id.my.rizalanggoro.arta.feature.auth.domain.repository.AuthRepository
import id.my.rizalanggoro.arta.openapi.apis.AuthApi
import id.my.rizalanggoro.arta.openapi.models.LoginReq
import id.my.rizalanggoro.arta.openapi.models.RegisterReq
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val authPrefs: AuthPrefs,
) : AuthRepository {

    override suspend fun login(email: String, password: String): AuthSession {
        val response = authApi.apiAuthLoginPost(
            LoginReq(email = email, password = password)
        )
        if (!response.isSuccessful) {
            throw IllegalStateException(response.errorMessage())
        }
        val loginRes = response.body() ?: throw IllegalStateException("Respons server kosong")
        val session = AuthSession(
            userId = loginRes.userId,
            email = loginRes.email,
            name = loginRes.name,
            token = loginRes.token,
        )
        authPrefs.setSession(session)
        return session
    }

    override suspend fun register(name: String, email: String, password: String): AuthSession {
        val response = authApi.apiAuthRegisterPost(
            RegisterReq(name = name, email = email, password = password)
        )
        if (!response.isSuccessful) {
            throw IllegalStateException("Registrasi gagal")
        }
        val registerRes = response.body() ?: throw IllegalStateException("Respons server kosong")
        val session = AuthSession(
            userId = registerRes.userId,
            email = registerRes.email,
            name = registerRes.name,
            token = registerRes.token,
        )
        authPrefs.setSession(session)
        return session
    }

    override suspend fun logout() {
        val response = authApi.logout(authorization = authPrefs.authorization())
        if (!response.isSuccessful) {
            throw IllegalStateException(response.errorMessage())
        }
        response.body() ?: throw IllegalStateException("Respons server kosong")
        authPrefs.clear()
    }
}
