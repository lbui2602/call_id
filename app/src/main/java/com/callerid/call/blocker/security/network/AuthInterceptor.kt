package com.callerid.call.blocker.security.network

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder().apply {
            tokenManager.token?.let { token ->
                header(
                    "Authorization",
                    "Bearer $token"
                )
            }
        }.build()

        println("REQUEST URL: ${request.url}")
        println("AUTH HEADER: ${request.header("Authorization")}")

        return chain.proceed(request)
    }
}