package com.mindmatrix.nammakathey.ui.statue

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mindmatrix.nammakathey.R
import com.mindmatrix.nammakathey.databinding.FragmentStatueBinding
import com.mindmatrix.nammakathey.viewmodel.MainViewModel

class StatueFinderFragment : Fragment() {

    private var _binding: FragmentStatueBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: StatueAdapter
    private var userLocation: Location? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) tryFetchLocation()
        else updateText() // continue without location
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatueBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = StatueAdapter(emptyList(), false, null) { d ->
            // Open external Google Maps
            val uri = Uri.parse("geo:${d.hero.statue_lat},${d.hero.statue_lng}?q=${d.hero.statue_lat},${d.hero.statue_lng}(${Uri.encode(d.hero.statue_name_en)})")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            if (intent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(intent)
            } else {
                // fallback to web maps
                val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${d.hero.statue_lat},${d.hero.statue_lng}")
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            }
        }
        binding.rvStatues.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStatues.adapter = adapter

        binding.btnLocate.setOnClickListener { requestLocation() }

        viewModel.districts.observe(viewLifecycleOwner) {
            adapter.update(it, viewModel.isKannada.value ?: false, userLocation)
            updateText()
        }
        viewModel.isKannada.observe(viewLifecycleOwner) { kn ->
            adapter.update(viewModel.districts.value ?: emptyList(), kn, userLocation)
            updateText()
        }
    }

    private fun updateText() {
        val kn = viewModel.isKannada.value ?: false
        binding.tvHeader.text =
            if (kn) getString(R.string.statue_header_kn) else getString(R.string.statue_header)
        binding.btnLocate.text =
            if (kn) getString(R.string.locate_me_kn) else getString(R.string.locate_me)
    }

    private fun requestLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) tryFetchLocation()
        else locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    @Suppress("MissingPermission")
    private fun tryFetchLocation() {
        val lm = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        var best: Location? = null
        try {
            for (p in providers) {
                if (lm.isProviderEnabled(p)) {
                    val loc = lm.getLastKnownLocation(p) ?: continue
                    if (best == null || loc.accuracy < best.accuracy) best = loc
                }
            }
        } catch (_: SecurityException) {
            // ignore — we already checked perms
        }
        userLocation = best
        adapter.update(
            viewModel.districts.value ?: emptyList(),
            viewModel.isKannada.value ?: false,
            userLocation
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
