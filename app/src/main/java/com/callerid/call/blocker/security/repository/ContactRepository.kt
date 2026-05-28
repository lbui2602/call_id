package com.callerid.call.blocker.security.repository

import com.callerid.call.blocker.security.models.SearchNumberInfoRequest
import com.callerid.call.blocker.security.network.handle.Resource
import com.callerid.call.blocker.security.network.response.NumberInfoResponse

interface ContactRepository {
    suspend fun getContactNameByPhoneNumber(request: SearchNumberInfoRequest): Resource<NumberInfoResponse>
}