package com.callerid.call.blocker.security.network.handle

import com.callerid.call.blocker.security.network.response.Response
import com.google.gson.Gson
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

enum class ErrorCodes(val code: Int) {
    SocketTimeOut(-1),
    NetWorkError(-2)
}

class ResponseHandler @Inject constructor() {
    fun <T : Any> handleSuccess(data: T): Resource<T> {
        return Resource.success(data)
    }

    fun <T : Any> handleException(e: Throwable): Resource<T> {
        return when (e) {
            is HttpException -> {
                // handle messageId error from server
                try {
                    val body = e.response()?.errorBody()?.string()
                    val gson = Gson()
                    val bodyJson = gson.fromJson(body, Response::class.java)
                    Resource.error(bodyJson.message, null, e.code())
                } catch (exception: Exception) {
                    Resource.error(getErrorMessage(e.code()), null, e.code())
                }
            }

            is SocketTimeoutException -> Resource.error(
                getErrorMessage(ErrorCodes.SocketTimeOut.code),
                null,
                ErrorCodes.SocketTimeOut.code
            )

            is UnknownHostException -> Resource.error(
                getErrorMessage(ErrorCodes.NetWorkError.code),
                null,
                ErrorCodes.NetWorkError.code
            )

            else -> Resource.error(getErrorMessage(Int.MAX_VALUE), null, null)
        }
    }

    private fun getErrorMessage(code: Int): String {
        return when (code) {
            ErrorCodes.SocketTimeOut.code -> "The network may not be connected, or the system may be under maintenance. System maintenance usually finishes within an hour, so please try again later.\n\nWe sincerely apologize for the inconvenience."

            ErrorCodes.NetWorkError.code -> "The network may not be connected, or the system may be under maintenance. System maintenance usually finishes within an hour, so please try again later.\n\nWe sincerely apologize for the inconvenience."

            401 -> "Unauthorized"
            404 -> "Not found"
            else -> "Something went wrong"
        }
    }
}