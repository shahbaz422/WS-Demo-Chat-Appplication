package app.md.chatappdemo.ui.main

import android.content.Context
import android.content.SharedPreferences
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import app.md.chatappdemo.R
import app.md.chatappdemo.databinding.ActivityMainBinding
import app.md.chatappdemo.domain.model.ConnectionStatus
import app.md.chatappdemo.ui.chatlist.ChatListViewModel
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: SharedPreferences

    private val connectionViewModel: ChatListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        inits()
        observers()
    }


    private fun observers() {
        lifecycleScope.launchWhenStarted {
            combine(connectionViewModel.status, connectionViewModel.isOnline) { status, isOnline ->
                status to isOnline
            }.collect { (status, isOnline) ->
                val colorRes = when {
                    !isOnline -> R.color.status_offline_gray
                    status is ConnectionStatus.Connected -> R.color.status_online_green
                    status is ConnectionStatus.Connecting -> R.color.status_connecting_blue
                    status is ConnectionStatus.Error -> R.color.status_error_red
                    else -> R.color.status_offline_gray
                }

                val color = ContextCompat.getColor(this@MainActivity, colorRes)

                supportActionBar?.setBackgroundDrawable(ColorDrawable(color))
                window.statusBarColor = color
            }
        }
    }

    private fun inits() {
        prefs = getSharedPreferences("chat_prefs", Context.MODE_PRIVATE)

        supportActionBar?.let { actionBar ->
            actionBar.setDisplayShowTitleEnabled(true)
            actionBar.setDisplayHomeAsUpEnabled(false)
            actionBar.title = "Chat Demo"
            actionBar.setHomeButtonEnabled(false)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_change_ws_url -> {
                showWsUrlDialog()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showWsUrlDialog() {
        val inflater = layoutInflater
        val dialogView = inflater.inflate(R.layout.dialog_ws_url, null)

        val inputLayout = dialogView.findViewById<TextInputLayout>(R.id.textInputLayout)
        val inputEditText =
            inputLayout.editText as com.google.android.material.textfield.TextInputEditText

        val currentUrl = prefs.getString("ws_url", null)
        inputEditText.setText(currentUrl)
        inputEditText.requestFocus()
        val imm =
            getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        imm.showSoftInput(inputEditText, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)

        AlertDialog.Builder(this)
            .setTitle("Change WebSocket URL")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newUrl = inputEditText.text.toString().trim()
                if (newUrl.isNotEmpty()) {
                    prefs.edit().putString("ws_url", newUrl).apply()
                    Toast.makeText(this, "WS URL saved:\n$newUrl", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().remove("ws_url").apply()
                    Toast.makeText(this, "Using default URL", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

}
