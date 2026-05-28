package com.callerid.call.blocker.security.network

import com.callerid.call.blocker.security.models.SearchNumberInfoRequest
import com.callerid.call.blocker.security.network.response.NumberInfoResponse
import retrofit2.http.Body
import retrofit2.http.POST


interface ApiService {
    @POST("search")
    suspend fun searchNumberInfo(@Body request: SearchNumberInfoRequest): NumberInfoResponse
}