package com.example.shevchenko_pr7.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.shevchenko_pr7.R
import com.example.shevchenko_pr7.databinding.ActivityTrainingBinding
import com.google.android.material.color.MaterialColors
import kotlinx.coroutines.launch

class TrainingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrainingBinding
    private val viewModel: TrainingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrainingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val deckId = intent.getLongExtra(EXTRA_DECK_ID, -1L)
        val deckTitle = intent.getStringExtra(EXTRA_DECK_TITLE).orEmpty()

        binding.toolbarTraining.title = getString(R.string.screen_training_title, deckTitle)
        binding.toolbarTraining.setNavigationOnClickListener { finish() }

        viewModel.loadDeck(deckId)

        binding.etTranslationCheck.doAfterTextChanged { editable ->
            evaluateInput(editable?.toString().orEmpty())
        }

        binding.cbLearned.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setCurrentLearned(isChecked)
        }

        binding.btnShowHint.setOnClickListener {
            val answer = viewModel.state.value.currentCard?.translation ?: return@setOnClickListener
            binding.tvHintTranslation.text = getString(R.string.hint_answer_shown, answer)
            binding.tvHintTranslation.visibility = View.VISIBLE
        }

        binding.btnShuffle.setOnClickListener {
            viewModel.shuffleCards()
            binding.etTranslationCheck.text?.clear()
            binding.tvHintTranslation.visibility = View.GONE
            Toast.makeText(this, R.string.msg_shuffled, Toast.LENGTH_SHORT).show()
        }

        binding.btnNextCard.setOnClickListener {
            viewModel.nextCard()
            binding.etTranslationCheck.text?.clear()
            binding.tvHintTranslation.visibility = View.GONE
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { renderState(it) }
            }
        }
    }

    private fun renderState(state: TrainingUiState) {
        if (!state.isLoaded) return

        val card = state.currentCard
        if (card == null) {
            binding.tvEmptyWords.visibility = View.VISIBLE
            binding.trainingContent.visibility = View.GONE
            return
        }

        binding.tvEmptyWords.visibility = View.GONE
        binding.trainingContent.visibility = View.VISIBLE

        binding.tvCardCounter.text = getString(
            R.string.card_counter,
            state.currentIndex + 1,
            state.cards.size
        )
        binding.tvForeignWord.text = card.original

        binding.cbLearned.setOnCheckedChangeListener(null)
        binding.cbLearned.isChecked = card.learned
        binding.cbLearned.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setCurrentLearned(isChecked)
        }

        evaluateInput(binding.etTranslationCheck.text?.toString().orEmpty())
    }

    private fun evaluateInput(rawInput: String) {
        val expected = viewModel.state.value.currentCard?.translation?.trim().orEmpty()
        val typed = rawInput.trim()

        if (typed.isEmpty()) {
            val defaultSurface = MaterialColors.getColor(
                binding.cardFlashcard,
                com.google.android.material.R.attr.colorSurface
            )
            val defaultStroke = MaterialColors.getColor(
                binding.cardFlashcard,
                com.google.android.material.R.attr.colorSurfaceVariant
            )
            binding.cardFlashcard.setCardBackgroundColor(defaultSurface)
            binding.cardFlashcard.strokeColor = defaultStroke
            binding.tvMatchFeedback.text = ""
            return
        }

        if (typed.equals(expected, ignoreCase = true)) {
            binding.cardFlashcard.setCardBackgroundColor(
                ContextCompat.getColor(this, R.color.answer_correct_bg)
            )
            binding.cardFlashcard.strokeColor =
                ContextCompat.getColor(this, R.color.answer_correct_stroke)
            binding.tvMatchFeedback.setTextColor(
                ContextCompat.getColor(this, R.color.answer_correct_stroke)
            )
            binding.tvMatchFeedback.text = getString(R.string.status_match_correct)
        } else if (expected.startsWith(typed, ignoreCase = true)) {
            binding.cardFlashcard.setCardBackgroundColor(
                ContextCompat.getColor(this, R.color.answer_correct_bg)
            )
            binding.cardFlashcard.strokeColor =
                ContextCompat.getColor(this, R.color.answer_correct_stroke)
            binding.tvMatchFeedback.setTextColor(
                ContextCompat.getColor(this, R.color.answer_correct_stroke)
            )
            binding.tvMatchFeedback.text = getString(R.string.status_match_partial)
        } else {
            binding.cardFlashcard.setCardBackgroundColor(
                ContextCompat.getColor(this, R.color.answer_wrong_bg)
            )
            binding.cardFlashcard.strokeColor =
                ContextCompat.getColor(this, R.color.answer_wrong_stroke)
            binding.tvMatchFeedback.setTextColor(
                ContextCompat.getColor(this, R.color.answer_wrong_stroke)
            )
            binding.tvMatchFeedback.text = getString(R.string.status_match_wrong)
        }
    }

    companion object {
        private const val EXTRA_DECK_ID = "extra_deck_id"
        private const val EXTRA_DECK_TITLE = "extra_deck_title"

        fun newIntent(context: Context, deckId: Long, deckTitle: String): Intent =
            Intent(context, TrainingActivity::class.java)
                .putExtra(EXTRA_DECK_ID, deckId)
                .putExtra(EXTRA_DECK_TITLE, deckTitle)
    }
}