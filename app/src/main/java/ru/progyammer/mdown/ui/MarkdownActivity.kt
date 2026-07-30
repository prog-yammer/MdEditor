package ru.progyammer.mdown.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import ru.progyammer.mdown.R
import ru.progyammer.mdown.databinding.ActivityMarkdownBinding

class MarkdownActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMarkdownBinding

    private val viewModel: TextViewModel by viewModels()
    private var uri: Uri? = null

    private val createFileLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("text/markdown")) { uri ->
        uri?.let {
            contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            save(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMarkdownBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra("URI")) {
            uri = intent.getParcelableExtra("URI")!!
            val content = readTextFromUri(uri!!)
            viewModel.setText(content)
        } else if (intent.hasExtra("CONTENT")) {
            val content = intent.getStringExtra("CONTENT")!!
            viewModel.setText(content)
        }

        binding.cancelBtn.setOnClickListener { finish() }
        binding.saveBtn.setOnClickListener { save() }

        binding.editBtn.setOnClickListener { switchEditor() }
        binding.previewBtn.setOnClickListener { switchPreview() }

        if (viewModel.isPreviewMode.value == true) {
            switchPreview()
        } else {
            switchEditor()
        }
    }

    private fun switchEditor() {
        binding.editBtn.isEnabled = false
        binding.previewBtn.isEnabled = true
        viewModel.setIsPreviewMode(false)

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, EditorFragment.newInstance())
            .commit()
    }

    private fun switchPreview() {
        binding.editBtn.isEnabled = true
        binding.previewBtn.isEnabled = false
        viewModel.setIsPreviewMode(true)

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, PreviewFragment.newInstance())
            .commit()
    }

    private fun save() {
        if (uri != null) {
            save(uri!!)
        } else {
            createFileLauncher.launch("readme")
        }
    }

    private fun save(uri: Uri) {
        try {
            contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                stream.write(viewModel.text.value!!.toByteArray())
                stream.close()
            }
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.save_error), Toast.LENGTH_SHORT).show()
        }
    }

    private fun readTextFromUri(uri: Uri): String {
        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val text = inputStream.bufferedReader().use { it.readText() }
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                return text
            }
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.read_error), Toast.LENGTH_SHORT).show()
        }
        return ""
    }
}