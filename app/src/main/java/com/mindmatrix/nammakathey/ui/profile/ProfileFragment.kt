package com.mindmatrix.nammakathey.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.mindmatrix.nammakathey.R
import com.mindmatrix.nammakathey.databinding.FragmentProfileBinding
import com.mindmatrix.nammakathey.viewmodel.MainViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: BadgeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = BadgeAdapter(emptyList(), emptySet(), false)
        binding.gridBadges.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.gridBadges.adapter = adapter

        binding.btnReset.setOnClickListener { viewModel.resetBadges() }

        viewModel.districts.observe(viewLifecycleOwner) {
            adapter.update(
                it,
                viewModel.badges.value ?: emptySet(),
                viewModel.isKannada.value ?: false
            )
            updateText()
        }
        viewModel.badges.observe(viewLifecycleOwner) {
            adapter.update(
                viewModel.districts.value ?: emptyList(),
                it,
                viewModel.isKannada.value ?: false
            )
            updateText()
        }
        viewModel.isKannada.observe(viewLifecycleOwner) { kn ->
            adapter.update(
                viewModel.districts.value ?: emptyList(),
                viewModel.badges.value ?: emptySet(),
                kn
            )
            updateText()
        }
    }

    private fun updateText() {
        val kn = viewModel.isKannada.value ?: false
        val total = viewModel.districts.value?.size ?: 31
        val earned = viewModel.badges.value?.size ?: 0
        binding.tvHeader.text =
            if (kn) getString(R.string.profile_header_kn) else getString(R.string.profile_header)
        binding.tvProgress.text =
            if (kn) "ಗಳಿಸಿದ ಪದಕಗಳು: $earned / $total"
            else "Heritage Badges: $earned / $total"
        binding.btnReset.text =
            if (kn) getString(R.string.reset_kn) else getString(R.string.reset)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
