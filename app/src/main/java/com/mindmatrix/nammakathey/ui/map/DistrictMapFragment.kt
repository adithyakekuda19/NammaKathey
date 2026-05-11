package com.mindmatrix.nammakathey.ui.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.mindmatrix.nammakathey.R
import com.mindmatrix.nammakathey.databinding.FragmentDistrictMapBinding
import com.mindmatrix.nammakathey.viewmodel.MainViewModel

class DistrictMapFragment : Fragment() {

    private var _binding: FragmentDistrictMapBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var adapter: DistrictGridAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDistrictMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = DistrictGridAdapter(emptyList(), false) { district ->
            val args = Bundle().apply { putString("districtId", district.id) }
            findNavController().navigate(R.id.action_map_to_storybook, args)
        }
        binding.gridDistricts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.gridDistricts.adapter = adapter

        viewModel.districts.observe(viewLifecycleOwner) { list ->
            adapter.update(list, viewModel.isKannada.value ?: false)
            binding.tvCount.text = getString(R.string.districts_count, list.size)
        }

        viewModel.isKannada.observe(viewLifecycleOwner) { kn ->
            adapter.update(viewModel.districts.value ?: emptyList(), kn)
            binding.tvHeader.text =
                if (kn) getString(R.string.tap_district_kn) else getString(R.string.tap_district)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
