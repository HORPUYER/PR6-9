package com.example.shevchenko_pr7.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.shevchenko_pr7.R
import com.example.shevchenko_pr7.data.AppDatabase
import com.example.shevchenko_pr7.data.FlashcardsRepository
import com.example.shevchenko_pr7.databinding.ActivityAddWordBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddWordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddWordBinding
    private lateinit var repository: FlashcardsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddWordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = FlashcardsRepository(AppDatabase.get(applicationContext).flashcardsDao())
        val deckId = intent.getLongExtra(EXTRA_DECK_ID, -1L)

        binding.toolbarAddWord.setNavigationOnClickListener { finish() }

        binding.etWord.doAfterTextChanged { text ->
            binding.tilWord.error = if (text.isNullOrBlank()) {
                getString(R.string.error_empty_field)
            } else {
                null
            }
            updateSaveButtonState()
        }

        binding.etTranslation.doAfterTextChanged { text ->
            binding.tilTranslation.error = if (text.isNullOrBlank()) {
                getString(R.string.error_empty_field)
            } else {
                null
            }
            updateSaveButtonState()
        }

        binding.btnSaveWord.setOnClickListener {
            val word = binding.etWord.text?.toString().orEmpty()
            val translation = binding.etTranslation.text?.toString().orEmpty()
            if (word.isBlank() || translation.isBlank() || deckId <= 0L) return@setOnClickListener

            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    repository.addWord(deckId, word, translation)
                }
                Toast.makeText(this@AddWordActivity, R.string.msg_word_added, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun updateSaveButtonState() {
        val wordOk = !binding.etWord.text.isNullOrBlank()
        val translationOk = !binding.etTranslation.text.isNullOrBlank()
        binding.btnSaveWord.isEnabled = wordOk && translationOk
    }

    companion object {
        private const val EXTRA_DECK_ID = "extra_deck_id"

        fun newIntent(context: Context, deckId: Long): Intent =
            Intent(context, AddWordActivity::class.java)
                .putExtra(EXTRA_DECK_ID, deckId)
    }
}