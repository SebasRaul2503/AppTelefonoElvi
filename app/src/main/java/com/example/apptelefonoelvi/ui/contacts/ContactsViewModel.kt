package com.example.apptelefonoelvi.ui.contacts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptelefonoelvi.data.ContactsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ContactsRepository(application)

    private val _uiState = MutableStateFlow<ContactsUiState>(ContactsUiState.Loading)
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    fun onContactsPermissionResult(granted: Boolean) {
        if (granted) {
            loadContacts()
        } else {
            _uiState.value = ContactsUiState.PermissionRequired
        }
    }

    fun loadContacts() {
        _uiState.value = ContactsUiState.Loading
        viewModelScope.launch {
            val contacts = runCatching { repository.loadAllContacts() }.getOrDefault(emptyList())
            _uiState.value = ContactsUiState.Ready(contacts)
        }
    }
}
