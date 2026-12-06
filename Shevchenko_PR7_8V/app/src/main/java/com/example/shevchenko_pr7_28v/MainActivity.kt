package com.example.shevchenko_pr7

import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shevchenko_pr7.databinding.ActivityMainBinding
import com.example.shevchenko_pr7.ui.AddWordActivity
import com.example.shevchenko_pr7.ui.DecksAdapter
import com.example.shevchenko_pr7.ui.DecksViewModel
import com.example.shevchenko_pr7.ui.TrainingActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: DecksViewModel by viewModels()

    private var pendingImportDeckId: Long = -1L

    private val openTextDocLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null || pendingImportDeckId <= 0L) return@registerForActivityResult
        try {
            val content = contentResolver.openInputStream(uri)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()
            viewModel.importWords(pendingImportDeckId, content)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.msg_import_error, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = DecksAdapter(
            onTrainClick = { deck ->
                startActivity(TrainingActivity.newIntent(this, deck.id, deck.title))
            },
            onAddWordClick = { deck ->
                startActivity(AddWordActivity.newIntent(this, deck.id))
            },
            onImportClick = { deck ->
                pendingImportDeckId = deck.id
                try {
                    openTextDocLauncher.launch(arrayOf("text/plain"))
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(this, R.string.msg_no_file_app, Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.rvDecks.layoutManager = LinearLayoutManager(this)
        binding.rvDecks.adapter = adapter

        binding.btnCreateDeck.setOnClickListener {
            showCreateDeckDialog()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.decks.collect { list ->
                        adapter.submitList(list)
                        binding.tvEmptyDecks.visibility =
                            if (list.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    viewModel.importResult.collect { importedCount ->
                        val msg = if (importedCount > 0) {
                            getString(R.string.msg_import_success, importedCount)
                        } else {
                            getString(R.string.msg_import_empty)
                        }
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showCreateDeckDialog() {
        val input = EditText(this).apply {
            hint = getString(R.string.hint_deck_name)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_new_deck_title)
            .setView(input)
            .setPositiveButton(R.string.dialog_create) { _, _ ->
                val name = input.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, R.string.error_empty_deck_name, Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.createDeck(name)
                }
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }
}