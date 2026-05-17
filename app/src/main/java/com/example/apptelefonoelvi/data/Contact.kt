package com.example.apptelefonoelvi.data

import androidx.compose.runtime.Immutable

/**
 * A single callable contact. One entry per phone number — a person with three
 * phones produces three Contact rows so each row maps to a tappable call action.
 */
@Immutable
data class Contact(
    val id: Long,
    val displayName: String,
    val phoneNumber: String,
)
