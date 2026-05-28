package com.callerid.call.blocker.security.ultil

import android.content.Context
import android.view.LayoutInflater
import android.view.Window
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentManager
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.LayoutDialogBlockContactBinding
import com.callerid.call.blocker.security.databinding.LayoutDialogDeleteBinding
import com.callerid.call.blocker.security.dialog.DialogAdd
import com.callerid.call.blocker.security.dialog.DialogBlockCallType
import com.callerid.call.blocker.security.dialog.DialogBlockContact
import com.callerid.call.blocker.security.dialog.DialogCountryPickerFragment
import com.callerid.call.blocker.security.dialog.DialogDelete
import com.callerid.call.blocker.security.dialog.DialogPermissionData
import com.callerid.call.blocker.security.models.Country
import com.callerid.call.blocker.security.ultil.popup.BlockCallType

object DialogUtils {
    private var dialogBlockContact: DialogBlockContact? = null
    private var dialogDelete: DialogDelete? = null
    private var dialogPermissionData: DialogPermissionData? = null
    private var dialogAdd: DialogAdd? = null

    fun showBlockContactDialog(
        context: Context,
        title: String = "",
        content: String = "",
        btnYes: String = "",
        btnNo: String = "",
        done: (() -> (Unit))? = null
    ) {
        val bindDialog =
            LayoutDialogBlockContactBinding.inflate(LayoutInflater.from(context))
        dialogBlockContact = DialogBlockContact(context, bindDialog, R.style.dialog)
        dialogBlockContact?.let {
            it.requestWindowFeature(Window.FEATURE_NO_TITLE)
            if (title.isEmpty().not()) {
                it.binding.txtTitle.text = title
            }
            if (content.isEmpty().not()) {
                it.binding.txtContent.text = content
            }
            if (btnYes.isEmpty().not()) {
                it.binding.btnYes.text = btnYes
            }
            if (btnNo.isEmpty().not()) {
                it.binding.btnNo.text = btnNo
            }
        }

        dialogBlockContact?.listenerYes = {
            done?.invoke()
            dialogBlockContact?.dismiss()
        }
        dialogBlockContact?.listenerNo = {
            dialogBlockContact?.dismiss()
        }
        dialogBlockContact?.show()
    }

    fun showDeleteDialog(
        context: Context,
        title: String = "",
        content: String = "",
        btnYes: String = "",
        btnNo: String = "",
        isShowIcon: Boolean = true,
        dismiss: (() -> (Unit))? = null,
        done: (() -> (Unit))? = null,
    ) {
        val bindDialog =
            LayoutDialogDeleteBinding.inflate(LayoutInflater.from(context))
        dialogDelete = DialogDelete(context, bindDialog, R.style.dialog)
        dialogDelete?.let {
            it.requestWindowFeature(Window.FEATURE_NO_TITLE)

            it.binding.imgDelete.isVisible = isShowIcon
            it.binding.txtTitle.isVisible = isShowIcon.not()

            if (title.isEmpty().not()) {
                it.binding.txtTitle.text = title
            }
            if (content.isEmpty().not()) {
                it.binding.txtContent.text = content
            }
            if (btnYes.isEmpty().not()) {
                it.binding.btnYes.text = btnYes
            }
            if (btnNo.isEmpty().not()) {
                it.binding.btnNo.text = btnNo
            }
        }

        dialogDelete?.listenerYes = {
            done?.invoke()
            dialogDelete?.dismiss()
        }
        dialogDelete?.listenerNo = {
            dismiss?.invoke()
            dialogDelete?.dismiss()
        }
        dialogDelete?.show()
    }

    fun showAddDialog(
        context: Context,
        supportFragmentManager: FragmentManager,
        done: ((String) -> (Unit))? = null,
        cancel: (() -> (Unit))? = null
    ) {

        dialogAdd = DialogAdd()


        dialogAdd?.listenerYes = { number ->
            if (number.isNotEmpty() && verifyPhoneNumber(number.trim())) {
                done?.invoke(number)
            } else {
                Toast.makeText(context, context.getString(R.string.add_failed), Toast.LENGTH_SHORT)
                    .show()
            }
            dialogAdd?.dismiss()
        }
        dialogAdd?.listenerNo = {
            cancel?.invoke()
            dialogAdd?.dismiss()
        }
        dialogAdd?.show(supportFragmentManager, "AddDialog")
    }

    fun showPermissionDialog(
        supportFragmentManager: FragmentManager,
        done: (() -> (Unit))? = null,
        cancel: (() -> (Unit))? = null
    ) {
        dialogPermissionData = DialogPermissionData()

        dialogPermissionData?.listenerYes = {
            done?.invoke()
            dialogPermissionData?.dismiss()
        }
        dialogPermissionData?.listenerNo = {
            cancel?.invoke()
            dialogPermissionData?.dismiss()
        }
        dialogPermissionData?.show(supportFragmentManager, "AddDialog")
    }


    private var dialogCountryPicker: DialogCountryPickerFragment? = null

    fun showCountryPickerDialog(
        context: Context,
        supportFragmentManager: FragmentManager,
        done: ((country: Country) -> Unit)? = null
    ) {
        dialogCountryPicker = DialogCountryPickerFragment()


        dialogCountryPicker?.onCountrySelected = { selectedCountry ->
            done?.invoke(selectedCountry)
            Toast.makeText(
                context,
                "Selected: ${selectedCountry.name} ${selectedCountry.phoneCode}",
                Toast.LENGTH_SHORT
            ).show()

            dialogCountryPicker?.dismiss() // Đóng dialog sau khi chọn
        }

        dialogCountryPicker?.show(supportFragmentManager, "CountryPickerDialog")
    }


    private var dialogBlockCallType: DialogBlockCallType? = null

    fun showBlockCallTypeDialog(
        context: Context,
        typeSelected: BlockCallType,
        supportFragmentManager: FragmentManager,
        done: ((BlockCallType) -> Unit)? = null
    ) {
        dialogBlockCallType = DialogBlockCallType(typeSelected)


        dialogBlockCallType?.onBlockTypeClicked = { type ->
            done?.invoke(type)
            Toast.makeText(
                context,
                "Selected: ${type.name}",
                Toast.LENGTH_SHORT
            ).show()

            dialogBlockCallType?.dismiss() // Đóng dialog sau khi chọn
        }

        dialogBlockCallType?.show(supportFragmentManager, "BlockCallTypeDialog")
    }


}