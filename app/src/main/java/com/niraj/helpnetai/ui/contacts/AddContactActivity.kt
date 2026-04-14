package com.niraj.helpnetai.ui.contacts

import android.app.Activity
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.niraj.helpnetai.R
import com.niraj.helpnetai.data.model.EmergencyContact
import com.niraj.helpnetai.data.repository.ContactsRepository
import com.niraj.helpnetai.databinding.ActivityAddContactBinding
import com.niraj.helpnetai.util.Constants
import com.niraj.helpnetai.util.PermissionHelper

class AddContactActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddContactBinding
    private val contactsRepository = ContactsRepository()

    private val relationships = arrayOf("Family", "Friend", "Neighbor", "Doctor", "Other")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddContactBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRelationshipDropdown()
        setupClickListeners()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRelationshipDropdown() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, relationships)
        binding.actvRelationship.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        binding.btnPickContact.setOnClickListener {
            if (PermissionHelper.hasContactsPermission(this)) {
                pickContact()
            } else {
                PermissionHelper.requestContactsPermission(this)
            }
        }

        binding.btnSaveContact.setOnClickListener {
            saveContact()
        }
    }

    private fun pickContact() {
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
        @Suppress("DEPRECATION")
        startActivityForResult(intent, Constants.RC_PICK_CONTACT)
    }

    @Deprecated("Use ActivityResultLauncher")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == Constants.RC_PICK_CONTACT && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                extractContactInfo(uri)
            }
        }
    }

    private fun extractContactInfo(uri: Uri) {
        val cursor: Cursor? = contentResolver.query(
            uri,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            null,
            null,
            null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                if (nameIndex >= 0) {
                    binding.etName.setText(it.getString(nameIndex))
                }
                if (numberIndex >= 0) {
                    binding.etPhone.setText(it.getString(numberIndex))
                }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Constants.RC_CONTACTS) {
            if (grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                pickContact()
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveContact() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val relationship = binding.actvRelationship.text.toString().trim()

        // Validation
        var hasError = false

        if (name.isEmpty()) {
            binding.tilName.error = "Name is required"
            hasError = true
        } else {
            binding.tilName.error = null
        }

        if (phone.isEmpty()) {
            binding.tilPhone.error = "Phone number is required"
            hasError = true
        } else if (phone.length < 10) {
            binding.tilPhone.error = "Enter a valid phone number"
            hasError = true
        } else {
            binding.tilPhone.error = null
        }

        if (hasError) return

        showLoading(true)

        val contact = EmergencyContact(
            name = name,
            phone = phone,
            relationship = relationship.ifEmpty { "Other" }
        )

        contactsRepository.addContact(
            contact = contact,
            onSuccess = {
                showLoading(false)
                Toast.makeText(this, "Contact saved!", Toast.LENGTH_SHORT).show()
                finish()
            },
            onFailure = { e ->
                showLoading(false)
                Toast.makeText(this, "Failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSaveContact.isEnabled = !show
    }
}
