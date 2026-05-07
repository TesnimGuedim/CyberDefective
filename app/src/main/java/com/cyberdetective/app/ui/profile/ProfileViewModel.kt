package com.cyberdetective.app.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cyberdetective.app.data.model.User
import com.cyberdetective.app.data.repository.UserRepository
import com.google.firebase.firestore.ListenerRegistration

class ProfileViewModel : ViewModel() {

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    private var listenerReg: ListenerRegistration? = null
    private var currentUid: String? = null

    fun loadUser(uid: String) {
        if (uid == currentUid && listenerReg != null) return
        currentUid = uid
        listenerReg?.remove()
        listenerReg = UserRepository.listenUser(uid) { user ->
            _user.postValue(user)
        }
    }

    override fun onCleared() {
        super.onCleared()
        listenerReg?.remove()
        listenerReg = null
        currentUid = null
    }
}
