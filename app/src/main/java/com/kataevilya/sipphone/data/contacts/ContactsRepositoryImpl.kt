package com.kataevilya.sipphone.data.contacts

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.kataevilya.sipphone.domain.model.Contact
import com.kataevilya.sipphone.domain.repository.ContactsRepository
import com.kataevilya.sipphone.domain.util.phoneKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactsRepositoryImpl(private val context: Context) : ContactsRepository {

    override fun isPermissionGranted(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    override suspend fun loadContacts(): List<Contact> = withContext(Dispatchers.IO) {
        if (!isPermissionGranted()) return@withContext emptyList()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.STARRED,
        )
        val result = LinkedHashMap<String, Contact>()

        runCatching {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE NOCASE ASC",
            )?.use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val starredIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.STARRED)

                while (cursor.moveToNext()) {
                    val number = cursor.getString(numberIndex)?.trim().orEmpty()
                    if (number.isBlank()) continue
                    val id = cursor.getLong(idIndex)
                    val name = cursor.getString(nameIndex)?.trim().orEmpty().ifBlank { number }
                    val key = "$id:${phoneKey(number)}"
                    if (key !in result) {
                        result[key] = Contact(
                            id = id,
                            name = name,
                            number = number,
                            starred = cursor.getInt(starredIndex) != 0,
                        )
                    }
                }
            }
        }

        result.values.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }
}
