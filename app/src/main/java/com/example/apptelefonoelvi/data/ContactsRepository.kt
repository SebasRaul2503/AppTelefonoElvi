package com.example.apptelefonoelvi.data

import android.content.Context
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads all contacts from the system contacts provider. SIM-card contacts that
 * have been synced to the device appear here as well — we deliberately do not
 * query the undocumented `content://icc/adn` URI because it is unreliable
 * across vendors (including some Samsung firmware revisions).
 */
class ContactsRepository(private val context: Context) {

    suspend fun loadAllContacts(): List<Contact> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
        )
        val sortOrder =
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} COLLATE LOCALIZED ASC"

        val result = mutableListOf<Contact>()
        // Deduplicate by (name + normalized number) — the same number can appear
        // multiple times across raw contacts when several accounts hold it.
        val seen = HashSet<String>()

        resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            sortOrder,
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID
            )
            val nameColumn = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY
            )
            val numberColumn = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )

            while (cursor.moveToNext()) {
                val name = cursor.getString(nameColumn)?.trim().orEmpty()
                val rawNumber = cursor.getString(numberColumn)?.trim().orEmpty()
                if (name.isEmpty() || rawNumber.isEmpty()) continue

                val normalized = rawNumber.filter { it.isDigit() || it == '+' }
                val key = name.lowercase() + "|" + normalized
                if (!seen.add(key)) continue

                result += Contact(
                    id = cursor.getLong(idColumn),
                    displayName = name,
                    phoneNumber = rawNumber,
                )
            }
        }

        result.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayName })
    }
}
