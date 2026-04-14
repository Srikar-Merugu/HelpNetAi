package com.niraj.helpnetai.ui.home

import android.annotation.SuppressLint
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.core.content.getSystemService
import androidx.fragment.app.Fragment
import com.niraj.helpnetai.R
import com.niraj.helpnetai.data.repository.ContactsRepository
import com.niraj.helpnetai.data.repository.LocationRepository
import com.niraj.helpnetai.databinding.FragmentHomeBinding
import com.niraj.helpnetai.util.Constants
import com.niraj.helpnetai.util.PermissionHelper
import com.niraj.helpnetai.util.SmsHelper

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var locationRepository: LocationRepository
    private val contactsRepository = ContactsRepository()

    private var sosPressed = false
    private var sosHandler = Handler(Looper.getMainLooper())
    private var sosRunnable: Runnable? = null
    private var safeWalkTimer: CountDownTimer? = null
    private var safeWalkActive = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        locationRepository = LocationRepository(requireContext())

        setupSOSButton()
        setupCategoryButtons()
        setupSafeWalk()
        startPulseAnimations()
        updateLocation()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupSOSButton() {
        binding.sosButton.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    sosPressed = true
                    // Start shrink animation
                    v.animate()
                        .scaleX(0.92f)
                        .scaleY(0.92f)
                        .setDuration(200)
                        .start()

                    // Vibrate on touch
                    vibrateDevice(100)

                    // Update instruction text
                    binding.tvSosInstruction.text = "Hold… 3 seconds"

                    // Start 3-second countdown
                    sosRunnable = Runnable {
                        if (sosPressed) {
                            triggerSOS()
                        }
                    }
                    sosHandler.postDelayed(sosRunnable!!, Constants.SOS_HOLD_DURATION_MS)

                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    sosPressed = false
                    // Cancel if released early
                    sosRunnable?.let { sosHandler.removeCallbacks(it) }

                    // Restore button
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(200)
                        .start()

                    binding.tvSosInstruction.text = getString(R.string.press_hold_3_seconds)

                    true
                }

                else -> false
            }
        }
    }

    private fun triggerSOS() {
        // Strong vibration feedback
        vibrateDevice(500)

        // Visual feedback
        binding.sosButton.animate()
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(100)
            .withEndAction {
                binding.sosButton.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()

        binding.tvSosInstruction.text = "🚨 Sending SOS…"

        // Check permissions
        if (!PermissionHelper.hasLocationPermission(requireContext())) {
            Toast.makeText(requireContext(), getString(R.string.sos_no_location), Toast.LENGTH_LONG).show()
            PermissionHelper.requestLocationPermission(requireActivity())
            binding.tvSosInstruction.text = getString(R.string.press_hold_3_seconds)
            return
        }

        // Get location and send SMS
        locationRepository.getCurrentLocation(
            onSuccess = { location ->
                sendSOSToContacts(location)
            },
            onFailure = {
                // Fallback to last known location
                locationRepository.getLastKnownLocation(
                    onSuccess = { location ->
                        sendSOSToContacts(location)
                    },
                    onFailure = {
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.sos_no_location),
                            Toast.LENGTH_LONG
                        ).show()
                        binding.tvSosInstruction.text = getString(R.string.press_hold_3_seconds)
                    }
                )
            }
        )
    }

    private fun sendSOSToContacts(location: Location) {
        contactsRepository.getContacts(
            onSuccess = { contacts ->
                if (contacts.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.sos_no_contacts),
                        Toast.LENGTH_LONG
                    ).show()
                    binding.tvSosInstruction.text = getString(R.string.press_hold_3_seconds)
                    return@getContacts
                }

                val phoneNumbers = contacts.map { it.phone }

                if (PermissionHelper.hasSmsPermission(requireContext())) {
                    SmsHelper.sendSOSSms(
                        context = requireContext(),
                        phoneNumbers = phoneNumbers,
                        latitude = location.latitude,
                        longitude = location.longitude
                    ) { successCount, failCount ->
                        activity?.runOnUiThread {
                            if (successCount > 0) {
                                Toast.makeText(
                                    requireContext(),
                                    getString(R.string.sos_sent, successCount),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            if (failCount > 0) {
                                Toast.makeText(
                                    requireContext(),
                                    getString(R.string.sos_failed),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            binding.tvSosInstruction.text = "✅ SOS Sent!"
                            sosHandler.postDelayed({
                                binding.tvSosInstruction.text = getString(R.string.press_hold_3_seconds)
                            }, 3000)
                        }
                    }
                } else {
                    PermissionHelper.requestSmsPermission(requireActivity())
                    binding.tvSosInstruction.text = getString(R.string.press_hold_3_seconds)
                }
            },
            onFailure = {
                Toast.makeText(requireContext(), "Failed to load contacts", Toast.LENGTH_SHORT).show()
                binding.tvSosInstruction.text = getString(R.string.press_hold_3_seconds)
            }
        )
    }

    private fun setupCategoryButtons() {
        binding.btnMedical.setOnClickListener { SmsHelper.openDialer(requireContext(), "102") }
        binding.btnFire.setOnClickListener { SmsHelper.openDialer(requireContext(), "101") }
        binding.btnAccident.setOnClickListener { SmsHelper.openDialer(requireContext(), "112") }
        binding.btnPolice.setOnClickListener { SmsHelper.openDialer(requireContext(), "100") }
        binding.btnRescue.setOnClickListener { SmsHelper.openDialer(requireContext(), "108") }
        binding.btnDisaster.setOnClickListener { SmsHelper.openDialer(requireContext(), "108") }
    }

    private fun setupSafeWalk() {
        binding.btnSafeWalk.setOnClickListener {
            if (safeWalkActive) {
                deactivateSafeWalk()
            } else {
                activateSafeWalk()
            }
        }
    }

    private fun activateSafeWalk() {
        safeWalkActive = true
        binding.btnSafeWalk.text = getString(R.string.deactivate_checkin)
        binding.btnSafeWalk.setBackgroundColor(resources.getColor(R.color.warning_orange, null))

        val totalMs = Constants.DEFAULT_SAFE_WALK_MINUTES * 60 * 1000L
        safeWalkTimer = object : CountDownTimer(totalMs, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                binding.tvSafeWalkTimer.text = String.format("0:%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                // Timer expired - trigger SOS
                binding.tvSafeWalkTimer.text = "0:00:00"
                vibrateDevice(1000)
                triggerSOS()
                deactivateSafeWalk()
            }
        }.start()
    }

    private fun deactivateSafeWalk() {
        safeWalkActive = false
        safeWalkTimer?.cancel()
        binding.btnSafeWalk.text = getString(R.string.activate_checkin)
        binding.btnSafeWalk.setBackgroundColor(resources.getColor(R.color.safety_green, null))
        binding.tvSafeWalkTimer.text = "0:30:00"
    }

    private fun startPulseAnimations() {
        val pulse = AnimationUtils.loadAnimation(requireContext(), R.anim.pulse)
        binding.pulseRing1.startAnimation(pulse)

        // Delayed second pulse ring
        sosHandler.postDelayed({
            if (_binding != null) {
                val pulse2 = AnimationUtils.loadAnimation(requireContext(), R.anim.pulse)
                binding.pulseRing2.startAnimation(pulse2)
            }
        }, 400)
    }

    private fun updateLocation() {
        if (!PermissionHelper.hasLocationPermission(requireContext())) {
            binding.tvLocation.text = "Location permission needed"
            return
        }

        locationRepository.getLastKnownLocation(
            onSuccess = { location ->
                val address = locationRepository.getAddressFromLocation(location)
                activity?.runOnUiThread {
                    binding.tvLocation.text = address
                }
            },
            onFailure = {
                binding.tvLocation.text = "Unable to get location"
            }
        )
    }

    private fun vibrateDevice(durationMs: Long) {
        val vibrator = requireContext().getSystemService<Vibrator>()
        vibrator?.vibrate(
            VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sosRunnable?.let { sosHandler.removeCallbacks(it) }
        safeWalkTimer?.cancel()
        _binding = null
    }
}
