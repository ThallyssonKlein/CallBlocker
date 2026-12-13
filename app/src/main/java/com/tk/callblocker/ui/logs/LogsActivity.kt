package com.tk.callblocker.ui.logs

import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.tk.callblocker.R
import com.tk.callblocker.appContainer
import com.tk.callblocker.databinding.ActivityLogsBinding
import com.tk.callblocker.ui.doOnSystemBarInsets
import kotlinx.coroutines.launch

class LogsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLogsBinding

    private val viewModel: LogsViewModel by viewModels { appContainer().logsViewModelFactory() }
    private val adapter = BlockedCallAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        binding = ActivityLogsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarPadding()

        setSupportActionBar(binding.logsToolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setTitle(R.string.logs_title)

        binding.logsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.logsRecyclerView.adapter = adapter
        observeState()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_logs, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.logs_action_clear -> {
                confirmClear()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }

    private fun applySystemBarPadding() {
        val listBottomPadding = binding.logsRecyclerView.paddingBottom
        binding.root.doOnSystemBarInsets { systemBars ->
            binding.root.updatePadding(left = systemBars.left, right = systemBars.right)
            binding.logsAppBar.updatePadding(top = systemBars.top)
            binding.logsRecyclerView.updatePadding(bottom = listBottomPadding + systemBars.bottom)
            binding.logsTextEmpty.updatePadding(bottom = systemBars.bottom)
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::render)
            }
        }
    }

    private fun render(state: LogsUiState) {
        when (state) {
            LogsUiState.Loading -> showMessage(messageRes = null)
            LogsUiState.Empty -> showMessage(R.string.logs_empty)
            is LogsUiState.Error -> showMessage(state.messageRes)
            is LogsUiState.Content -> showItems(state)
        }
    }

    private fun showItems(content: LogsUiState.Content) {
        adapter.submitList(content.items)
        binding.logsRecyclerView.visibility = View.VISIBLE
        binding.logsTextEmpty.visibility = View.GONE
    }

    private fun showMessage(messageRes: Int?) {
        adapter.submitList(emptyList())
        binding.logsRecyclerView.visibility = View.GONE
        if (messageRes == null) {
            binding.logsTextEmpty.visibility = View.GONE
            return
        }

        binding.logsTextEmpty.setText(messageRes)
        binding.logsTextEmpty.visibility = View.VISIBLE
    }

    private fun confirmClear() {
        AlertDialog
            .Builder(this)
            .setTitle(R.string.logs_clear_title)
            .setMessage(R.string.logs_clear_message)
            .setPositiveButton(R.string.logs_clear_confirm) { _, _ -> viewModel.onClearConfirmed() }
            .setNegativeButton(R.string.logs_clear_cancel, null)
            .show()
    }
}
