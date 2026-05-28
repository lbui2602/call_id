package com.callerid.call.blocker.security.ui.home.contact

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.callerid.call.blocker.security.base.BaseViewModel
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.toArrayList
import com.simplemobiletools.commons.extensions.baseConfig
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.helpers.ContactsHelper
import com.simplemobiletools.commons.helpers.Converters
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.SMT_PRIVATE
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class ContactsViewModel @Inject constructor(@ApplicationContext val context: Context) : BaseViewModel() {
    val contacts = MutableLiveData<List<Contact>>()
    val favorites = MutableLiveData<List<Contact>>()

    fun getContact() {
        val contactsList = ArrayList<Contact>()
        val privateCursor = context.getMyContactsCursor(false, true)
        ContactsHelper(context).getContacts(getAll = true, showOnlyContactsWithNumbers = true) { contacts ->
            contactsList.addAll(contacts)

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    contactsList.addAll(privateContacts)
                    contactsList.sort()
                }
            }
            this@ContactsViewModel.contacts.postValue(contactsList.sortedBy { it.getNameToDisplay() }.toArrayList())
        }
    }

    fun getFavorites() {
//        val favoriteList = ArrayList<Contact>()
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
//            favoriteList.addAll(contacts)
            val favoriteList = contacts.filter { it.starred == 1 } as ArrayList<Contact>

            val favoritesListTmp = if (context.config.isCustomOrderSelected) {
                sortByCustomOrder(context, favoriteList)
            } else {
                favoriteList
            }
            favorites.postValue(favoriteList)
        }
    }

    private fun sortByCustomOrder(context: Context, favorites: List<Contact>): ArrayList<Contact> {
        val favoritesOrder = context.config.favoritesContactsOrder

        if (favoritesOrder.isEmpty()) {
            return ArrayList(favorites)
        }

        val orderList = Converters().jsonToStringList(favoritesOrder)
        val map = orderList.withIndex().associate { it.value to it.index }
        val sorted = favorites.sortedBy { map[it.contactId.toString()] }

        return ArrayList(sorted)
    }
}