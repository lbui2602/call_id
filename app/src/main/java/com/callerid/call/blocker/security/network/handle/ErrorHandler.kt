package com.callerid.call.blocker.security.network.handle

import com.callerid.call.blocker.security.network.response.Response
import com.google.gson.Gson
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorHandler {
    companion object {
        fun handleException(e: Throwable): ErrorData {
            return when (e) {
                is HttpException -> {
                    try {
                        val body = e.response()?.errorBody()?.string()
                        val gson = Gson()
                        val bodyJson = gson.fromJson(body, Response::class.java)
                        ErrorData(bodyJson.status, bodyJson.message)
                    } catch (exception: Exception) {
                        ErrorData(-3, "Something went wrong")
                    }
                }

                is SocketTimeoutException -> ErrorData(-1, "Timeout")
                is UnknownHostException -> ErrorData(
                    -2,
                    "ネットワークに接続されていないか、システムメンテナンスの可能性があります。システムメンテナンスは通常1時間以内に終了しますので、しばらくたってからお試しください。\n\nご利用のお客様におかれましては、大変ご迷惑をお掛けして申し訳ございません。"
                )

                else -> ErrorData(-3, "Something went wrong")
            }
        }
    }
}