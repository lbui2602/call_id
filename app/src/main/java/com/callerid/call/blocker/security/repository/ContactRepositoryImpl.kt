package com.callerid.call.blocker.security.repository

import android.util.Log
import com.callerid.call.blocker.security.models.SearchNumberInfoRequest
import com.callerid.call.blocker.security.network.ApiService
import com.callerid.call.blocker.security.network.handle.Resource
import com.callerid.call.blocker.security.network.handle.ResponseHandler
import com.callerid.call.blocker.security.network.response.NumberInfoResponse
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val responseHandler: ResponseHandler
) : ContactRepository {
    override suspend fun getContactNameByPhoneNumber(request: SearchNumberInfoRequest): Resource<NumberInfoResponse> {
        return try {
            val response = apiService.searchNumberInfo(request)
            responseHandler.handleSuccess(response)
        } catch (e: Exception) {
            Log.d("vtn", "getContactNameByPhoneNumber: Ex: ${e.message}")
            responseHandler.handleException(e)
        }

    }
}