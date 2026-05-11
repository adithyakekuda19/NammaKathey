package com.mindmatrix.nammakathey.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.mindmatrix.nammakathey.R
import com.mindmatrix.nammakathey.data.HeroRepository
import com.mindmatrix.nammakathey.data.QuizGenerator
import com.mindmatrix.nammakathey.databinding.FragmentQuizBinding
import com.mindmatrix.nammakathey.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class QuizFragment : Fragment() {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private var districtId: String = ""
    private var questions: List<QuizGenerator.Question> = emptyList()
    private var currentIndex = 0
    private var correctCount = 0
    private var locked = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        districtId = arguments?.getString("districtId") ?: run {
            findNavController().popBackStack(); return
        }

        binding.btnNext.setOnClickListener { nextQuestion() }
        binding.btnFinish.setOnClickListener { showResult() }
        binding.btnDone.setOnClickListener {
            findNavController().popBackStack(R.id.mapFragment, false)
        }
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        viewLifecycleOwner.lifecycleScope.launch {
            val repo = HeroRepository.get(requireContext())
            val all = repo.getDistricts()
            val target = repo.getDistrictById(districtId) ?: return@launch
            val isKn = viewModel.isKannada.value ?: false
            questions = QuizGenerator.buildQuiz(target, all, isKn)
            currentIndex = 0; correctCount = 0
            renderQuestion()
        }
    }

    private fun renderQuestion() {
        val isKn = viewModel.isKannada.value ?: false
        val q = questions.getOrNull(currentIndex) ?: return showResult()
        locked = false

        binding.resultPanel.visibility = View.GONE
        binding.questionPanel.visibility = View.VISIBLE
        binding.tvProgress.text = "${currentIndex + 1} / ${questions.size}"
        binding.tvQuestion.text = q.prompt

        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEachIndexed { i, btn ->
            btn.text = q.options.getOrNull(i) ?: ""
            btn.visibility = if (i < q.options.size) View.VISIBLE else View.GONE
            resetButton(btn)
            btn.setOnClickListener { onOptionTapped(btn, i, q.correctIndex) }
        }
        binding.btnNext.visibility = View.GONE
        binding.btnFinish.visibility = View.GONE
        binding.tvFeedback.visibility = View.INVISIBLE
    }

    private fun resetButton(btn: Button) {
        btn.isEnabled = true
        btn.setBackgroundResource(R.drawable.bg_option_default)
        btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
    }

    private fun onOptionTapped(btn: Button, chosen: Int, correct: Int) {
        if (locked) return
        locked = true
        val isKn = viewModel.isKannada.value ?: false
        if (chosen == correct) {
            correctCount++
            btn.setBackgroundResource(R.drawable.bg_option_correct)
            btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            binding.tvFeedback.text = if (isKn) "ಸರಿ ಉತ್ತರ! 🎉" else "Correct! 🎉"
        } else {
            btn.setBackgroundResource(R.drawable.bg_option_wrong)
            btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            // Highlight the correct one
            val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
            buttons.getOrNull(correct)?.setBackgroundResource(R.drawable.bg_option_correct)
            buttons.getOrNull(correct)?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            binding.tvFeedback.text = if (isKn) "ಸರಿಯಾದ ಉತ್ತರ ಗಮನಿಸಿ" else "Better luck next!"
        }
        binding.tvFeedback.visibility = View.VISIBLE

        val isLast = currentIndex == questions.size - 1
        if (isLast) {
            binding.btnFinish.text =
                if (isKn) getString(R.string.see_result_kn) else getString(R.string.see_result)
            binding.btnFinish.visibility = View.VISIBLE
        } else {
            binding.btnNext.text =
                if (isKn) getString(R.string.next_q_kn) else getString(R.string.next_q)
            binding.btnNext.visibility = View.VISIBLE
        }
    }

    private fun nextQuestion() {
        currentIndex++
        renderQuestion()
    }

    private fun showResult() {
        val isKn = viewModel.isKannada.value ?: false
        binding.questionPanel.visibility = View.GONE
        binding.resultPanel.visibility = View.VISIBLE

        val passed = correctCount >= 2
        binding.tvScore.text = if (isKn)
            "$correctCount / ${questions.size} ಸರಿಯಾದ ಉತ್ತರಗಳು"
        else
            "$correctCount / ${questions.size} correct"

        if (passed) {
            binding.tvBadgeMessage.text = if (isKn)
                "🏅 ಪರಂಪರೆಯ ಪದಕ ಗೆದ್ದಿರಿ!"
            else
                "🏅 Heritage Badge earned!"
            binding.ivBadge.visibility = View.VISIBLE
            viewModel.awardBadge(districtId)
        } else {
            binding.tvBadgeMessage.text = if (isKn)
                "ಇನ್ನೂ ಸ್ವಲ್ಪ ಪ್ರಯತ್ನ ಮಾಡಿ! ಕನಿಷ್ಠ 2 ಸರಿ ಉತ್ತರಗಳು ಬೇಕು."
            else
                "Try once more — at least 2 correct answers needed."
            binding.ivBadge.visibility = View.GONE
        }
        binding.btnDone.text = if (isKn) getString(R.string.done_kn) else getString(R.string.done)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
