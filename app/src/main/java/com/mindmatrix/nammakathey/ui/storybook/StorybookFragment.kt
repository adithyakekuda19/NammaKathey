package com.mindmatrix.nammakathey.ui.storybook

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.mindmatrix.nammakathey.R
import com.mindmatrix.nammakathey.data.HeroRepository
import com.mindmatrix.nammakathey.databinding.FragmentStorybookBinding
import com.mindmatrix.nammakathey.model.District
import com.mindmatrix.nammakathey.model.StoryPage
import com.mindmatrix.nammakathey.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class StorybookFragment : Fragment() {

    private var _binding: FragmentStorybookBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var adapter: StoryPageAdapter
    private var tts: TtsManager? = null
    private var currentDistrict: District? = null
    private var pages: List<StoryPage> = emptyList()
    private var isSpeaking = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStorybookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val districtId = arguments?.getString("districtId") ?: run {
            findNavController().popBackStack()
            return
        }

        adapter = StoryPageAdapter()
        binding.viewPager.adapter = adapter
        binding.viewPager.orientation = ViewPager2.ORIENTATION_HORIZONTAL

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                tts?.stop()
                isSpeaking = false
                updatePlayButton()
                val isLastPage = position == pages.size - 1
                binding.btnTakeQuiz.visibility = if (isLastPage) View.VISIBLE else View.GONE
            }
        })

        tts = TtsManager(requireContext()).also {
            it.onDone = {
                requireActivity().runOnUiThread {
                    isSpeaking = false
                    updatePlayButton()
                }
            }
        }

        binding.btnPlayTts.setOnClickListener { onPlayTtsClicked() }
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        binding.btnTakeQuiz.setOnClickListener {
            val args = Bundle().apply { putString("districtId", districtId) }
            findNavController().navigate(R.id.action_storybook_to_quiz, args)
        }

        // Load story
        viewLifecycleOwner.lifecycleScope.launch {
            val repo = HeroRepository.get(requireContext())
            val district = repo.getDistrictById(districtId) ?: return@launch
            currentDistrict = district
            renderForLanguage(viewModel.isKannada.value ?: false)
        }

        viewModel.isKannada.observe(viewLifecycleOwner) { kn ->
            renderForLanguage(kn)
        }
    }

    private fun renderForLanguage(isKannada: Boolean) {
        val district = currentDistrict ?: return
        val repo = HeroRepository.get(requireContext())
        pages = repo.buildStoryPages(district, isKannada)
        adapter.update(pages)
        binding.tvDistrictHeader.text = district.displayName(isKannada)
        binding.btnTakeQuiz.text =
            if (isKannada) getString(R.string.take_quiz_kn) else getString(R.string.take_quiz)
        // Reset to first page on language switch
        binding.viewPager.setCurrentItem(0, false)
        binding.btnTakeQuiz.visibility =
            if (pages.size == 1) View.VISIBLE else View.GONE
    }

    private fun onPlayTtsClicked() {
        if (isSpeaking) {
            tts?.stop()
            isSpeaking = false
            updatePlayButton()
            return
        }
        val pageIndex = binding.viewPager.currentItem
        val page = pages.getOrNull(pageIndex) ?: return
        val isKannada = viewModel.isKannada.value ?: false
        // Speak the visible page; on first page also include hero name + title
        val textToSpeak = if (page.isFirstPage) {
            "${page.heroName}. ${page.heroTitle}. ${page.text}"
        } else page.text
        tts?.speak(textToSpeak, isKannada)
        isSpeaking = true
        updatePlayButton()
    }

    private fun updatePlayButton() {
        binding.btnPlayTts.setImageResource(
            if (isSpeaking) R.drawable.ic_pause else R.drawable.ic_play
        )
    }

    override fun onPause() {
        super.onPause()
        tts?.stop()
        isSpeaking = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        tts?.shutdown()
        tts = null
        _binding = null
    }
}
