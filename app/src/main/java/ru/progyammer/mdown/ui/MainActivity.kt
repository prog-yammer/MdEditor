package ru.progyammer.mdown.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.progyammer.mdown.R
import ru.progyammer.mdown.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val openFileLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            openEditor(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.createFileBtn.setOnClickListener { openEditor() }

        binding.openFileBtn.setOnClickListener { openFileLauncher.launch(arrayOf("text/markdown", "text/plain")) }

        binding.downloadFileBtn.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.dialog_edit_text, null)
            val editText = dialogView.findViewById<EditText>(R.id.edit_text_dialog)

            val dialog = AlertDialog.Builder(this)
                .setTitle(getString(R.string.enter_link))
                .setView(dialogView)
                .setPositiveButton(getString(R.string.OK)) { dialog, _ ->
                    val url = editText.text.toString()
                    lifecycleScope.launch {
                        try {
                            val content = downloadFileContent(url)
                            val intent = Intent(this@MainActivity, MarkdownActivity::class.java)
                                .apply {
                                    putExtra("CONTENT", content)
                                }
                            startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(this@MainActivity, getString(R.string.read_error), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton(getString(R.string.cancel)) { dialog, _ -> dialog.dismiss() }
                .create()

            dialog.show()
        }
    }

    private fun openEditor(uri: Uri? = null) {
        val intent = Intent(this, MarkdownActivity::class.java)
            .apply {
                uri?.let { putExtra("URI", it) }
            }
        startActivity(intent)
    }

    suspend fun downloadFileContent(url: String): String {
        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()
        return withContext(Dispatchers.IO) {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw Exception("Unexpected code $response")
                response.body?.string() ?: ""
            }
        }
    }
}