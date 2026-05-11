package com.mindmatrix.nammakathey.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nammakathey.data.HeroRepository
import com.mindmatrix.nammakathey.data.UserPrefs
import com.mindmatrix.nammakathey.model.District
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HeroRepository.get(app)
    private val prefs = UserPrefs(app)

    private val _districts = MutableLiveData<List<District>>()
    val districts: LiveData<List<District>> = _districts

    private val _isKannada = MutableLiveData(false)
    val isKannada: LiveData<Boolean> = _isKannada

    private val _badges = MutableLiveData<Set<String>>(emptySet())
    val badges: LiveData<Set<String>> = _badges

    init {
        viewModelScope.launch {
            _districts.value = repo.getDistricts()
            _isKannada.value = prefs.isKannadaFlow.first()
            _badges.value = prefs.badgesFlow.first()
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val newValue = !(_isKannada.value ?: false)
            prefs.setKannada(newValue)
            _isKannada.value = newValue
        }
    }

    fun awardBadge(districtId: String) {
        viewModelScope.launch {
            prefs.awardBadge(districtId)
            _badges.value = prefs.badgesFlow.first()
        }
    }

    fun resetBadges() {
        viewModelScope.launch {
            prefs.resetBadges()
            _badges.value = emptySet()
        }
    }
}
