package com.callerid.call.blocker.security.network.response


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

//data class NumberInfoResponse(
//    @SerializedName("appuser")
//    var appuser: Boolean?,
//    @SerializedName("appuserresults")
//    var appuserresults: AppUserResults?,
//    @SerializedName("db")
//    var db: String?,
//    @SerializedName("location_info")
//    var locationInfo: String?,
//    @SerializedName("message")
//    var message: String?,
//    @SerializedName("results")
//    var results: Results?,
//    @SerializedName("status")
//    var status: Boolean?
//)

//@Parcelize
//data class AppUserResults(
//    @SerializedName("country_id")
//    var countryId: Int?,
//    @SerializedName("createdAt")
//    var createdAt: String?,
//    @SerializedName("date_of_birth")
//    var dateOfBirth: String?,
//    @SerializedName("device_token")
//    var deviceToken: String?,
//    @SerializedName("email")
//    var email: String?,
//    @SerializedName("first_name")
//    var firstName: String?,
//    @SerializedName("gender")
//    var gender: String?,
//    @SerializedName("id")
//    var id: Int?,
//    @SerializedName("iso2")
//    var iso2: String?,
//    @SerializedName("last_name")
//    var lastName: String?,
//    @SerializedName("mobile_number")
//    var mobileNumber: String?,
//    @SerializedName("name")
//    var name: String?,
//    @SerializedName("profile_url")
//    var profileUrl: String?,
//    @SerializedName("spam_count")
//    var spamCount: Int?,
//    @SerializedName("type")
//    var type: String?,
//    @SerializedName("updatedAt")
//    var updatedAt: String?
//) : Parcelable

//data class Results(
//    val filtered_contact_id: Int,
//    val filtered_contact_name: String,
//    val spam_check: Int,
//    val suggested_names: List<SuggestedName>
//)

data class SuggestedName(
    val count: Int,
    val suggested_name: String
)


data class NumberInfoResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("db")
    val db: String? = null,

    @SerializedName("appuser")
    val appuser: Boolean? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("appuserresults")
    val appuserresults: AppUserResults? = null,

    @SerializedName("results")
    val results: Results? = null,

    @SerializedName("location_info")
    val locationInfo: String? = null,

    @SerializedName("top_spammer")
    val topSpammer: Boolean? = null,

    @SerializedName("spam_type")
    val spamType: String? = null
)

@Parcelize
data class AppUserResults(
    @SerializedName("country_id")     val countryId: Int? = null,
    @SerializedName("createdAt")      val createdAt: String? = null,
    @SerializedName("date_of_birth")  val dateOfBirth: String? = null,
    @SerializedName("device_token")   val deviceToken: String? = null,
    @SerializedName("email")          val email: String? = null,
    @SerializedName("first_name")     var firstName: String? = null,
    @SerializedName("gender")         val gender: String? = null,
    @SerializedName("id")             val id: Int? = null,
    @SerializedName("iso2")           val iso2: String? = null,
    @SerializedName("last_name")      val lastName: String? = null,
    @SerializedName("mobile_number")  val mobileNumber: String? = null,
    @SerializedName("name")           val name: String? = null,
    @SerializedName("profile_url")    val profileUrl: String? = null,
    @SerializedName("spam_count")     val spamCount: Int? = null,
    @SerializedName("type")           val type: String? = null,
    @SerializedName("updatedAt")      val updatedAt: String? = null
) : Parcelable

data class Results(
    @SerializedName("filtered_contact_id")
    val filteredContactId: Int? = null,

    @SerializedName("filtered_contact_name")
    val filteredContactName: String? = null,

    @SerializedName("_id")
    val id: String? = null,

    @SerializedName("mobile_number")
    val mobileNumber: String? = null,

    @SerializedName("country_iso2")
    val countryIso2: String? = null,

    @SerializedName("count")
    val count: Int? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,

    @SerializedName("deleted_at")
    val deletedAt: String? = null,

    @SerializedName("location_info")
    val locationInfo: String? = null,

    @SerializedName("name_check")
    val nameCheck: Int? = null,

    @SerializedName("spam_count")
    val spamCount: Int? = null,

    @SerializedName("spam_check")
    val spamCheck: Int? = null,

    @SerializedName("suggested_names")
    val suggestedNames: List<SuggestedName1>? = null,

    @SerializedName("__v")
    val version: Int? = null
)

data class SuggestedName1(
    @SerializedName("_id")
    val id: String? = null,

    @SerializedName("suggested_name")
    val suggestedName: String? = null,

    @SerializedName("count")
    val count: Int? = null
)