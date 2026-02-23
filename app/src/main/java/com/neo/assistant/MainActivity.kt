package com.neo.assistant

import android.Manifest
import android.content.Intent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.neo.assistant.databinding.ActivityMainBinding
import com.neo.assistant.ui.LogsAdapter
import com.neo.assistant.ui.MainViewModel
import com.neo.assistant.utils.Permissions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Neo's single-screen UI.
 * - Header: App name, tagline, status indicator
 * - 4 action buttons: Accessibility, Permissions, Start Voice, Stop All
 * - Logs section: RecyclerView displaying color-coded log entries
 *
 * Checks accessibility and permission state in onResume.
 * Binds to NeoForegroundService when started.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var logsAdapter: LogsAdapter

    // Permission request launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results: Map<String, Boolean> ->
        // After user responds to permission dialog, refresh state
        refreshPermissionState()
        updateButtonStates()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupLogsRecyclerView()
        setupButtons()
        setupCommandInput()
        observeViewModel()

        // Auto-start service on launch
        startNeoService()
    }

    override fun onResume() {
        super.onResume()
        refreshAccessibilityState()
        refreshPermissionState()
        updateButtonStates()
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // SETUP
    // ═══════════════════════════════════════════════════════════════════════════

    private fun setupLogsRecyclerView() {
        logsAdapter = LogsAdapter()
        binding.rvLogs.apply {
            layoutManager = LinearLayoutManager(this@MainActivity).apply {
                stackFromEnd = true // newest at bottom
            }
            adapter = logsAdapter
        }
    }

    private fun setupButtons() {
        // ─── Accessibility Button ───────────────────────────────────────────
        binding.btnAccessibility.setOnClickListener {
            Permissions.openAccessibilitySettings(this)
            Toast.makeText(this,
                "Find \"Neo\" in the accessibility list and enable it",
                Toast.LENGTH_LONG
            ).show()
        }

        // ─── Permissions Button ─────────────────────────────────────────────
        binding.btnPermissions.setOnClickListener {
            val nextBatch = Permissions.getNextPermissionBatch(this)
            if (nextBatch != null) {
                permissionLauncher.launch(nextBatch)
            } else {
                // All runtime permissions granted — check special permissions
                handleSpecialPermissions()
            }
        }

        // ─── Start Voice Button ─────────────────────────────────────────────
        binding.btnStartVoice.setOnClickListener {
            if (viewModel.canStartService()) {
                startNeoService()
            } else {
                Toast.makeText(this,
                    "Complete all setup steps first",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // ─── Stop All Button ────────────────────────────────────────────────
        binding.btnStopAll.setOnClickListener {
            stopNeoService()
        }

        // ─── Clear Logs ─────────────────────────────────────────────────────
        binding.btnClearLogs.setOnClickListener {
            lifecycleScope.launch {
                viewModel.clearLogs()
            }
        }
    }

    private fun observeViewModel() {
        // Observe logs
        viewModel.logs.observe(this) { logs ->
            logsAdapter.submitList(logs) {
                // Auto-scroll to bottom when new logs arrive
                if (logs.isNotEmpty()) {
                    binding.rvLogs.postDelayed({
                        binding.rvLogs.smoothScrollToPosition(logs.size - 1)
                    }, 100)
                }
            }
        }

        // Observe service state
        viewModel.serviceRunning.observe(this) { running ->
            binding.btnStartVoice.isEnabled = !running && viewModel.canStartService()
            binding.btnStopAll.isEnabled = running
            binding.btnStartVoice.text = if (running) "Service Running" else getString(R.string.btn_start_voice)
        }

        // Observe status text
        viewModel.neoStatus.observe(this) { status ->
            binding.tvStatus.text = status
            updateStatusCircle(status)
        }

        // Observe accessibility state
        viewModel.accessibilityEnabled.observe(this) { enabled ->
            binding.tvAccessibilityStatus.text = if (enabled)
                getString(R.string.label_enabled) else getString(R.string.label_not_enabled)
            binding.tvAccessibilityStatus.setTextColor(
                ContextCompat.getColor(this,
                    if (enabled) R.color.status_green else R.color.status_red)
            )
            updateButtonStates()
        }

        // Observe permission state
        viewModel.permissionsGranted.observe(this) { granted ->
            val total = viewModel.permissionsTotal.value ?: 0
            if (granted >= total && total > 0) {
                binding.tvPermissionStatus.text = getString(R.string.label_all_granted)
                binding.tvPermissionStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_green))
            } else {
                binding.tvPermissionStatus.text = getString(R.string.label_granted_format, granted, total)
                binding.tvPermissionStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_yellow))
            }
            updateButtonStates()
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // STATE REFRESH
    // ═══════════════════════════════════════════════════════════════════════════

    private fun refreshAccessibilityState() {
        val enabled = Permissions.isAccessibilityServiceEnabled(this)
        viewModel.updateAccessibilityState(enabled)
    }

    private fun refreshPermissionState() {
        val (granted, total) = Permissions.getGrantedCount(this)
        viewModel.updatePermissionState(granted, total)
    }

    private fun updateStatusCircle(status: String) {
        val drawableRes = when {
            status.contains("Active") || status.contains("Listening") -> R.drawable.circle_green
            status.contains("Ready") -> R.drawable.circle_green
            status.contains("Error") -> R.drawable.circle_red
            else -> R.drawable.circle_yellow
        }
        binding.statusCircle.setBackgroundResource(drawableRes)
    }

    private fun updateButtonStates() {
        val accessibilityOk = viewModel.accessibilityEnabled.value == true
        val permissionsOk = viewModel.allPermissionsGranted.value == true
        val serviceRunning = viewModel.serviceRunning.value == true

        binding.btnStartVoice.isEnabled = accessibilityOk && permissionsOk && !serviceRunning
        binding.btnStopAll.isEnabled = serviceRunning

        // Update content descriptions for TalkBack
        val accStatus = if (accessibilityOk) "Enabled" else "Not Enabled"
        binding.btnAccessibility.contentDescription =
            getString(R.string.cd_accessibility_button, accStatus)

        val permGrant = viewModel.permissionsGranted.value ?: 0
        val permTotal = viewModel.permissionsTotal.value ?: 0
        val permStatus = "$permGrant of $permTotal"
        binding.btnPermissions.contentDescription =
            getString(R.string.cd_permissions_button, permStatus)
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // SPECIAL PERMISSIONS
    // ═══════════════════════════════════════════════════════════════════════════

    private fun handleSpecialPermissions() {
        when {
            !Permissions.canDrawOverlays(this) -> {
                Permissions.openOverlaySettings(this)
                Toast.makeText(this, "Enable overlay permission for Neo", Toast.LENGTH_LONG).show()
            }
            !Permissions.canWriteSettings(this) -> {
                Permissions.openWriteSettings(this)
                Toast.makeText(this, "Enable write settings for Neo", Toast.LENGTH_LONG).show()
            }
            !Permissions.isNotificationListenerEnabled(this) -> {
                Permissions.openNotificationListenerSettings(this)
                Toast.makeText(this, "Enable notification access for Neo", Toast.LENGTH_LONG).show()
            }
            else -> {
                Toast.makeText(this, "All permissions granted! ✓", Toast.LENGTH_SHORT).show()
                Permissions.requestBatteryOptimizationExemption(this)
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // COMMAND INPUT
    // ═══════════════════════════════════════════════════════════════════════════

    private fun setupCommandInput() {
        // Send button
        binding.btnSendCommand.setOnClickListener {
            sendTypedCommand()
        }

        // Enter key on keyboard also sends
        binding.etCommandInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendTypedCommand()
                true
            } else false
        }
    }

    private fun sendTypedCommand() {
        val command = binding.etCommandInput.text.toString().trim()
        if (command.isEmpty()) {
            Toast.makeText(this, "Type a command first", Toast.LENGTH_SHORT).show()
            return
        }

        // Send to NeoForegroundService
        val intent = Intent(this, com.neo.assistant.service.NeoForegroundService::class.java).apply {
            action = "DEBUG_COMMAND"
            putExtra("command", command)
        }
        startService(intent)

        Toast.makeText(this, "Sent: \"$command\"", Toast.LENGTH_SHORT).show()

        // Clear input and hide keyboard 
        binding.etCommandInput.text.clear()
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etCommandInput.windowToken, 0)
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // SERVICE MANAGEMENT
    // ═══════════════════════════════════════════════════════════════════════════

    private fun startNeoService() {
        val serviceIntent = Intent(this, com.neo.assistant.service.NeoForegroundService::class.java)
        try {
            ContextCompat.startForegroundService(this, serviceIntent)
            viewModel.updateServiceState(true)
            Toast.makeText(this, "Neo service started!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Service start failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun stopNeoService() {
        val serviceIntent = Intent(this, com.neo.assistant.service.NeoForegroundService::class.java)
        stopService(serviceIntent)
        viewModel.updateServiceState(false)
        Toast.makeText(this, "Neo service stopped", Toast.LENGTH_SHORT).show()
    }
}