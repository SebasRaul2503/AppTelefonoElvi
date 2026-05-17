package com.example.apptelefonoelvi.ui.contacts

import com.example.apptelefonoelvi.data.Contact

sealed interface ContactsUiState {
    data object Loading : ContactsUiState
    data object PermissionRequired : ContactsUiState
    data class Ready(val contacts: List<Contact>) : ContactsUiState
}
