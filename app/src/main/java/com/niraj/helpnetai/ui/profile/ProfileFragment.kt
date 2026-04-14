package com.niraj.helpnetai.ui.profile

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.niraj.helpnetai.R
import com.niraj.helpnetai.data.model.UserProfile
import com.niraj.helpnetai.data.repository.AuthRepository
import com.niraj.helpnetai.databinding.FragmentProfileBinding
import com.niraj.helpnetai.ui.auth.LoginActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authRepository = AuthRepository()
    private var currentProfile: UserProfile? = null
    private var isEditingMedical = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadProfile()
        setupClickListeners()
    }

    private fun loadProfile() {
        authRepository.getUserProfile(
            onSuccess = { profile ->
                currentProfile = profile
                activity?.runOnUiThread { displayProfile(profile) }
            },
            onFailure = { e ->
                val user = authRepository.currentUser
                if (user != null) {
                    activity?.runOnUiThread {
                        binding.tvUserName.text = user.displayName ?: "User"
                        binding.tvUserEmail.text = user.email ?: ""
                        binding.tvUserPhone.text = user.phoneNumber ?: ""
                        binding.tvAvatarInitial.text = (user.displayName?.firstOrNull() ?: 'U').uppercase()
                    }
                }
            }
        )
    }

    private fun displayProfile(profile: UserProfile) {
        binding.tvUserName.text = profile.fullName.ifEmpty { "User" }
        binding.tvUserEmail.text = profile.email
        binding.tvUserPhone.text = profile.phone.ifEmpty { "No phone" }
        binding.tvAvatarInitial.text = (profile.fullName.firstOrNull() ?: 'U').uppercase()

        binding.etBloodType.setText(profile.bloodType ?: "")
        binding.etAllergies.setText(profile.allergies ?: "")
        binding.etConditions.setText(profile.medicalConditions ?: "")
    }

    private fun setupClickListeners() {
        binding.tvEditMedical.setOnClickListener {
            toggleMedicalEdit()
        }

        binding.btnSaveMedical.setOnClickListener {
            saveMedicalInfo()
        }

        binding.btnPrivacyPolicy.setOnClickListener {
            showPrivacyPolicyDialog()
        }

        binding.btnAbout.setOnClickListener {
            showAboutDialog()
        }

        binding.btnSignOut.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out") { _, _ ->
                    authRepository.signOut()
                    navigateToLogin()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.btnDeleteAccount.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Account")
                .setMessage("This action cannot be undone. All your data will be permanently deleted.")
                .setPositiveButton("Delete") { _, _ ->
                    authRepository.currentUser?.delete()
                        ?.addOnSuccessListener {
                            Toast.makeText(requireContext(), "Account deleted", Toast.LENGTH_SHORT).show()
                            navigateToLogin()
                        }
                        ?.addOnFailureListener { e ->
                            Toast.makeText(requireContext(), "Failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun getThemeTextColor(): Int {
        val typedValue = TypedValue()
        requireContext().theme.resolveAttribute(android.R.attr.textColorPrimary, typedValue, true)
        return requireContext().getColor(typedValue.resourceId)
    }

    private fun showPrivacyPolicyDialog() {
        val scrollView = ScrollView(requireContext()).apply {
            setPadding(48, 32, 48, 16)
        }

        val textView = TextView(requireContext()).apply {
            text = Html.fromHtml(getPrivacyPolicyContent(), Html.FROM_HTML_MODE_COMPACT)
            textSize = 14f
            setTextColor(getThemeTextColor())
            setLineSpacing(8f, 1f)
        }

        scrollView.addView(textView)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("🔒 Privacy Policy")
            .setView(scrollView)
            .setPositiveButton("I Understand", null)
            .show()
    }

    private fun showAboutDialog() {
        val scrollView = ScrollView(requireContext()).apply {
            setPadding(48, 32, 48, 16)
        }

        val textView = TextView(requireContext()).apply {
            text = Html.fromHtml(getAboutContent(), Html.FROM_HTML_MODE_COMPACT)
            textSize = 14f
            setTextColor(getThemeTextColor())
            setLineSpacing(8f, 1f)
        }

        scrollView.addView(textView)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("ℹ️ About HelpNet")
            .setView(scrollView)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun getPrivacyPolicyContent(): String {
        return """
            <b>Privacy Policy for HelpNet Emergency SOS</b><br/>
            <i>Last Updated: April 12, 2026</i><br/><br/>

            Welcome to HelpNet ("we," "our," or "us"). We are committed to protecting your personal information and your right to privacy. This Privacy Policy explains how we collect, use, disclose, and safeguard your information when you use our HelpNet Emergency SOS mobile application ("the App").<br/><br/>

            <b>1. INFORMATION WE COLLECT</b><br/><br/>

            <b>1.1 Personal Information</b><br/>
            When you register and use HelpNet, we may collect the following personal information:<br/>
            • Full name and email address<br/>
            • Phone number<br/>
            • Profile photo (optional)<br/>
            • Emergency medical information (blood type, allergies, medical conditions) — provided voluntarily by you<br/>
            • Emergency contact details (names, phone numbers, relationships)<br/><br/>

            <b>1.2 Location Data</b><br/>
            With your explicit permission, we collect your precise GPS location data <b>only when you actively trigger the SOS alert</b> or enable the Safe-Walk Check-in feature. We do <b>not</b> track your location in the background without your knowledge.<br/><br/>

            <b>1.3 Device Information</b><br/>
            We may automatically collect device information including device model, operating system version, unique device identifiers, and mobile network information for app functionality and troubleshooting.<br/><br/>

            <b>1.4 Authentication Data</b><br/>
            When you sign in using Google, we receive your Google account name and email address. We do not access your Google contacts, calendar, or any other Google services data.<br/><br/>

            <b>2. HOW WE USE YOUR INFORMATION</b><br/><br/>

            We use the information we collect to:<br/>
            • Provide and maintain the emergency SOS functionality<br/>
            • Send your location to your designated emergency contacts via SMS when you trigger an SOS alert<br/>
            • Authenticate your identity and secure your account<br/>
            • Store your emergency contacts and medical information for quick access during emergencies<br/>
            • Improve app performance and user experience<br/>
            • Comply with legal obligations<br/><br/>

            <b>3. DATA STORAGE AND SECURITY</b><br/><br/>

            Your data is stored securely using Google Firebase services, which employ industry-standard encryption and security measures. We implement the following protections:<br/>
            • End-to-end encryption for data transmission<br/>
            • Firebase Authentication for secure account access<br/>
            • Firestore Security Rules ensuring users can only access their own data<br/>
            • No third-party access to your personal data<br/><br/>

            <b>4. DATA SHARING AND DISCLOSURE</b><br/><br/>

            We do <b>not</b> sell, trade, or rent your personal information to third parties. Your information may be shared only in the following circumstances:<br/>
            • <b>Emergency Contacts:</b> When you trigger an SOS alert, your current location is shared with your pre-saved emergency contacts via SMS<br/>
            • <b>Legal Requirements:</b> We may disclose your information if required by law, court order, or governmental regulation<br/>
            • <b>Safety:</b> To protect the safety of our users or the public when we believe disclosure is necessary<br/><br/>

            <b>5. SMS PERMISSIONS</b><br/><br/>

            HelpNet requests SMS permission solely to send emergency SOS alerts containing your location to your pre-saved emergency contacts. We do <b>not</b> read, store, or access your SMS messages. SMS is sent only when you explicitly trigger the SOS alert by long-pressing the SOS button.<br/><br/>

            <b>6. LOCATION PERMISSIONS</b><br/><br/>

            HelpNet requests location permission to:<br/>
            • Determine your precise location when an SOS alert is triggered<br/>
            • Share your live location with emergency contacts during emergencies<br/>
            • Display your current location on the home screen for your reference<br/><br/>

            Location data is <b>not</b> collected continuously in the background. It is accessed only when you actively use emergency features.<br/><br/>

            <b>7. PHONE AND CONTACTS PERMISSIONS</b><br/><br/>

            • <b>Phone Permission:</b> Used solely to enable quick-dial functionality for government emergency services (Police, Fire, Ambulance)<br/>
            • <b>Contacts Permission:</b> Used solely to allow you to pick emergency contacts from your device's contact list. We do not upload or store your entire contact list.<br/><br/>

            <b>8. YOUR RIGHTS</b><br/><br/>

            You have the right to:<br/>
            • Access your personal data stored in the app<br/>
            • Update or correct your personal information at any time<br/>
            • Delete your account and all associated data permanently<br/>
            • Withdraw consent for location and SMS permissions through device settings<br/>
            • Request a copy of your data by contacting us<br/><br/>

            <b>9. CHILDREN'S PRIVACY</b><br/><br/>

            HelpNet is not intended for children under the age of 13. We do not knowingly collect personal information from children under 13. If you are a parent or guardian and believe your child has provided us with personal information, please contact us, and we will take steps to delete such information.<br/><br/>

            <b>10. DATA RETENTION</b><br/><br/>

            We retain your personal data only for as long as your account is active. When you delete your account, all associated data (profile, emergency contacts, medical information) is permanently deleted from our servers within 30 days.<br/><br/>

            <b>11. THIRD-PARTY SERVICES</b><br/><br/>

            HelpNet uses the following third-party services:<br/>
            • <b>Google Firebase:</b> For authentication, data storage, and analytics (subject to Google's Privacy Policy)<br/>
            • <b>Google Maps:</b> For generating location links in SOS messages (subject to Google's Privacy Policy)<br/><br/>

            <b>12. CHANGES TO THIS PRIVACY POLICY</b><br/><br/>

            We may update this Privacy Policy from time to time. We will notify you of any material changes by posting the updated policy within the app. Your continued use of the app after changes are posted constitutes your acceptance of the revised policy.<br/><br/>

            <b>13. CONTACT US</b><br/><br/>

            If you have questions or concerns about this Privacy Policy or our data practices, please contact us at:<br/><br/>

            📧 <b>Email:</b> support@helpnetai.com<br/>
            🌐 <b>Website:</b> www.helpnetai.com<br/>
            📍 <b>Developer:</b> HelpNet AI Team<br/><br/>

            <i>By using HelpNet, you acknowledge that you have read and understood this Privacy Policy and agree to the collection and use of your information as described herein.</i>
        """.trimIndent()
    }

    private fun getAboutContent(): String {
        return """
            <b>HelpNet Emergency SOS</b><br/>
            <i>Version 1.0.0</i><br/><br/>

            <b>🛡️ Your Safety, Our Priority</b><br/><br/>

            HelpNet is a comprehensive emergency safety application designed to protect you and your loved ones during critical situations. With just a long-press of the SOS button, your live GPS location is instantly shared with your pre-saved emergency contacts via SMS — ensuring help reaches you when every second counts.<br/><br/>

            <b>✨ Key Features</b><br/><br/>

            <b>🆘 One-Touch SOS Alert</b><br/>
            Long-press the SOS button for 3 seconds to instantly send your live GPS location to all your emergency contacts via SMS. No internet connection required for SMS delivery.<br/><br/>

            <b>📞 Government Emergency Dial</b><br/>
            Quick-access buttons to call government emergency services including Police (100), Fire Brigade (101), Ambulance (102), National Emergency (112), Women Helpline (1091), and Disaster Management (108).<br/><br/>

            <b>👥 Emergency Contacts</b><br/>
            Save up to multiple emergency contacts with their name, phone number, and relationship. Pick contacts directly from your phone book or add them manually.<br/><br/>

            <b>⏱️ Safe-Walk & Check-In</b><br/>
            Activate the safety timer when walking alone, commuting in a taxi, or traveling through an unfamiliar area. If you don't check in before the timer expires, an automatic SOS alert is triggered to your emergency contacts.<br/><br/>

            <b>🩺 Medical Information</b><br/>
            Store critical medical details like blood type, allergies, and medical conditions in your profile — accessible to first responders during emergencies.<br/><br/>

            <b>📚 Safety Tips & First Aid</b><br/>
            Learn life-saving first aid procedures for CPR, bleeding control, burn treatment, and emergency preparedness for earthquakes, fires, and floods.<br/><br/>

            <b>🔐 Secure & Private</b><br/>
            Your data is encrypted and stored securely using Google Firebase. Only you can access your information. We never sell or share your data with third parties.<br/><br/>

            <b>🏗️ Built With</b><br/><br/>

            • <b>Platform:</b> Android (Kotlin)<br/>
            • <b>Backend:</b> Google Firebase (Auth, Firestore)<br/>
            • <b>Location:</b> Google Play Services (FusedLocationProvider)<br/>
            • <b>Design:</b> Material Design 3<br/>
            • <b>Minimum Android:</b> Android 8.0 (Oreo) and above<br/><br/>

            <b>👨‍💻 Development Team</b><br/><br/>

            HelpNet is designed and developed by the <b>HelpNet AI Team</b> with the mission of making personal safety accessible to everyone. We believe that technology can save lives, and we are committed to continuously improving our emergency response capabilities.<br/><br/>

            <b>📬 Get In Touch</b><br/><br/>

            We would love to hear your feedback, suggestions, and feature requests!<br/><br/>

            📧 <b>Email:</b> support@helpnetai.com<br/>
            🌐 <b>Website:</b> www.helpnetai.com<br/>
            ⭐ <b>Rate Us:</b> If HelpNet has helped you feel safer, please leave us a review on the Google Play Store!<br/><br/>

            <b>📜 Legal</b><br/><br/>

            © 2026 HelpNet AI. All rights reserved.<br/>
            This application is provided "as is" without warranty of any kind. In case of a real emergency, always dial your local emergency number directly.<br/><br/>

            <i>Thank you for choosing HelpNet. Stay safe! 🛡️</i>
        """.trimIndent()
    }

    private fun toggleMedicalEdit() {
        isEditingMedical = !isEditingMedical

        binding.etBloodType.isEnabled = isEditingMedical
        binding.etAllergies.isEnabled = isEditingMedical
        binding.etConditions.isEnabled = isEditingMedical
        binding.btnSaveMedical.visibility = if (isEditingMedical) View.VISIBLE else View.GONE
        binding.tvEditMedical.text = if (isEditingMedical) "Cancel" else "Edit"

        if (isEditingMedical) {
            binding.etBloodType.requestFocus()
        }
    }

    private fun saveMedicalInfo() {
        val updatedProfile = (currentProfile ?: UserProfile(
            uid = authRepository.currentUser?.uid ?: "",
            email = authRepository.currentUser?.email ?: ""
        )).copy(
            bloodType = binding.etBloodType.text.toString().trim(),
            allergies = binding.etAllergies.text.toString().trim(),
            medicalConditions = binding.etConditions.text.toString().trim()
        )

        authRepository.updateUserProfile(
            profile = updatedProfile,
            onSuccess = {
                activity?.runOnUiThread {
                    currentProfile = updatedProfile
                    toggleMedicalEdit()
                    Toast.makeText(requireContext(), "Medical info saved!", Toast.LENGTH_SHORT).show()
                }
            },
            onFailure = { e ->
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(), "Failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        activity?.finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
