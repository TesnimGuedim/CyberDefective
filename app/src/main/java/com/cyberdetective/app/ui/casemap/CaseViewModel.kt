package com.cyberdetective.app.ui.casemap

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cyberdetective.app.data.model.Case
import com.cyberdetective.app.data.repository.CaseRepository
import com.google.firebase.firestore.ListenerRegistration

/**
 * Activity-scoped ViewModel (shared via activityViewModels() in all mission fragments).
 * Loads cases from Firestore once and keeps them alive across the entire mission flow:
 * CaseMap → MissionStory → MissionClues → MissionQuestions → MissionResult
 */
class CaseViewModel : ViewModel() {

    private val _cases = MutableLiveData<List<Case>>()
    val cases: LiveData<List<Case>> = _cases

    private var listenerReg: ListenerRegistration? = null

    init {
        listenerReg = CaseRepository.listenCases { cases ->
            _cases.postValue(cases)
        }
    }

    fun getCaseAt(index: Int): Case? = _cases.value?.getOrNull(index)

    override fun onCleared() {
        super.onCleared()
        listenerReg?.remove()
    }
}
