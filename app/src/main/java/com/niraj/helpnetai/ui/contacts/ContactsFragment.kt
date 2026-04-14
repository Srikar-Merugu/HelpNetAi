package com.niraj.helpnetai.ui.contacts

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.niraj.helpnetai.data.model.EmergencyContact
import com.niraj.helpnetai.data.repository.ContactsRepository
import com.niraj.helpnetai.databinding.FragmentContactsBinding
import com.niraj.helpnetai.util.SmsHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration

class ContactsFragment : Fragment() {

    private var _binding: FragmentContactsBinding? = null
    private val binding get() = _binding!!

    private val contactsRepository = ContactsRepository()
    private lateinit var contactAdapter: ContactAdapter
    private var contactsListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupEmergencyDials()
        setupFab()
        listenToContacts()
    }

    private fun setupRecyclerView() {
        contactAdapter = ContactAdapter(
            onCallClick = { contact ->
                SmsHelper.openDialer(requireContext(), contact.phone)
            },
            onSmsClick = { contact ->
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = android.net.Uri.parse("sms:${contact.phone}")
                }
                startActivity(intent)
            },
            onLongPress = { contact ->
                showDeleteDialog(contact)
            }
        )

        binding.rvContacts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = contactAdapter
        }
    }

    private fun setupEmergencyDials() {
        binding.btnDialPolice.setOnClickListener { SmsHelper.openDialer(requireContext(), "100") }
        binding.btnDialFire.setOnClickListener { SmsHelper.openDialer(requireContext(), "101") }
        binding.btnDialAmbulance.setOnClickListener { SmsHelper.openDialer(requireContext(), "102") }
        binding.btnDialNational.setOnClickListener { SmsHelper.openDialer(requireContext(), "112") }
        binding.btnDialWomen.setOnClickListener { SmsHelper.openDialer(requireContext(), "1091") }
        binding.btnDialDisaster.setOnClickListener { SmsHelper.openDialer(requireContext(), "108") }
    }

    private fun setupFab() {
        binding.fabAddContact.setOnClickListener {
            startActivity(Intent(requireContext(), AddContactActivity::class.java))
        }
    }

    private fun listenToContacts() {
        contactsListener = contactsRepository.listenToContacts(
            onUpdate = { contacts ->
                updateUI(contacts)
            },
            onError = { e ->
                Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun updateUI(contacts: List<EmergencyContact>) {
        contactAdapter.submitList(contacts)
        binding.tvContactCount.text = "${contacts.size} contacts"

        if (contacts.isEmpty()) {
            binding.emptyState.visibility = View.VISIBLE
            binding.rvContacts.visibility = View.GONE
        } else {
            binding.emptyState.visibility = View.GONE
            binding.rvContacts.visibility = View.VISIBLE
        }
    }

    private fun showDeleteDialog(contact: EmergencyContact) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Contact")
            .setMessage("Remove ${contact.name} from emergency contacts?")
            .setPositiveButton("Delete") { _, _ ->
                contactsRepository.deleteContact(
                    contactId = contact.id,
                    onSuccess = {
                        Toast.makeText(requireContext(), "Contact deleted", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        Toast.makeText(requireContext(), "Failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        contactsListener?.remove()
        _binding = null
    }
}
