package com.tk.callblocker.ui.main

import android.Manifest
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.tk.callblocker.R
import com.tk.callblocker.appContainer
import com.tk.callblocker.databinding.ActivityMainBinding
import com.tk.callblocker.ui.doOnSystemBarInsets
import com.tk.callblocker.ui.logs.LogsActivity
import kotlinx.coroutines.launch
import timber.log.Timber

private const val PACKAGE_URI_SCHEME = "package"

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private var couldExplainContactsRequest = false

    private val viewModel: MainViewModel by viewModels { appContainer().mainViewModelFactory() }

    private val roleRequestLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) viewModel.onRoleRequestGranted() else viewModel.onRoleRequestFailed()
        }

    private val contactsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) viewModel.onContactsPermissionDenied()
        }

    // Android shows no dialog after a permanent denial, so a tap on the button then leads to the app settings.
    private val contactsFromButtonLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) return@registerForActivityResult

            viewModel.onContactsPermissionDenied()
            val wasDialogSuppressed =
                !couldExplainContactsRequest && !shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS)
            if (wasDialogSuppressed) openAppSettings()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarPadding()

        binding.mainButtonToggle.setOnClickListener { viewModel.onToggleClicked() }
        binding.mainButtonViewLogs.setOnClickListener {
            startActivity(Intent(this, LogsActivity::class.java))
        }
        binding.mainButtonPrivacyPolicy.setOnClickListener { openPrivacyPolicy() }
        binding.mainButtonAppSettings.setOnClickListener { openAppSettings() }

        requestContactsPermissionIfMissing()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onScreenResumed()
    }

    private fun applySystemBarPadding() {
        binding.root.doOnSystemBarInsets { systemBars ->
            binding.root.updatePadding(
                left = systemBars.left,
                top = systemBars.top,
                right = systemBars.right,
                bottom = systemBars.bottom,
            )
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect(::render) }
                launch { viewModel.events.collect(::handle) }
            }
        }
    }

    private fun requestContactsPermissionIfMissing() {
        val isGranted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) ==
                PackageManager.PERMISSION_GRANTED
        if (isGranted) return

        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    private fun openPrivacyPolicy() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, getString(R.string.privacy_policy_url).toUri()))
        } catch (e: ActivityNotFoundException) {
            Timber.w(e, "[MainActivity] no app can open the privacy policy")
            Toast.makeText(this, R.string.privacy_policy_open_failed, Toast.LENGTH_LONG).show()
        }
    }

    private fun handle(event: MainEvent) {
        when (event) {
            MainEvent.RequestCallScreeningRole -> launchRoleRequest()
            MainEvent.RequestContactsPermission -> {
                couldExplainContactsRequest = shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS)
                contactsFromButtonLauncher.launch(Manifest.permission.READ_CONTACTS)
            }
            is MainEvent.ShowMessage -> Toast.makeText(this, event.messageRes, Toast.LENGTH_LONG).show()
        }
    }

    private fun launchRoleRequest() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (roleManager == null || !roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            viewModel.onRoleRequestFailed()
            return
        }

        roleRequestLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
    }

    private fun render(state: MainUiState) {
        binding.mainTextStatusTitle.setText(state.status.titleRes)
        binding.mainTextStatusDescription.setText(state.status.descriptionRes)
        binding.mainButtonToggle.setText(state.status.buttonRes)
        binding.mainGroupRestrictionNotice.isVisible = state.isRestrictedInBackground
    }

    private fun openAppSettings() {
        val appUri = Uri.fromParts(PACKAGE_URI_SCHEME, packageName, null)
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appUri))
    }
}
