package com.example.apptelefonoelvi.ui.contacts

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptelefonoelvi.R
import com.example.apptelefonoelvi.call.PhoneCaller
import com.example.apptelefonoelvi.data.Contact
import com.example.apptelefonoelvi.ui.theme.AccentBlue
import com.example.apptelefonoelvi.ui.theme.OnAccentBlue

@Composable
fun ContactsScreen(
    viewModel: ContactsViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Remember the number the user just asked to call. If we have to prompt
    // for CALL_PHONE permission, we replay this number after the user grants
    // it — without making them tap LLAMAR a second time.
    val pendingNumber = remember { mutableStateOf<String?>(null) }

    val readContactsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onContactsPermissionResult(granted)
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val number = pendingNumber.value
        pendingNumber.value = null
        if (granted && number != null) {
            PhoneCaller.call(context, number)
        }
    }

    LaunchedEffect(Unit) {
        readContactsLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        TopBar(title = stringResource(R.string.title_contacts))
        when (val state = uiState) {
            ContactsUiState.Loading -> LoadingView()
            ContactsUiState.PermissionRequired -> PermissionRequiredView(
                onGrantClick = {
                    readContactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                },
                onOpenSettingsClick = { openAppSettings(context) },
            )
            is ContactsUiState.Ready -> ContactsList(
                contacts = state.contacts,
                onCall = { number ->
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CALL_PHONE,
                    ) == PackageManager.PERMISSION_GRANTED

                    if (granted) {
                        PhoneCaller.call(context, number)
                    } else {
                        pendingNumber.value = number
                        callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                    }
                },
            )
        }
    }
}

@Composable
private fun TopBar(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AccentBlue)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            color = OnAccentBlue,
        )
    }
}

@Composable
private fun LoadingView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            color = AccentBlue,
            strokeWidth = 6.dp,
        )
        Spacer(modifier = Modifier.heightIn(min = 24.dp))
        Text(
            text = stringResource(R.string.loading_contacts),
            style = MaterialTheme.typography.titleMedium,
            color = Color.Black,
        )
    }
}

@Composable
private fun PermissionRequiredView(
    onGrantClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.permission_title),
            style = MaterialTheme.typography.headlineLarge,
            color = Color.Black,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.heightIn(min = 16.dp))
        Text(
            text = stringResource(R.string.permission_message),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Black,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.heightIn(min = 32.dp))
        Button(
            onClick = onGrantClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentBlue,
                contentColor = OnAccentBlue,
            ),
        ) {
            Text(
                text = stringResource(R.string.permission_grant),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
            )
        }
        Spacer(modifier = Modifier.heightIn(min = 16.dp))
        Text(
            text = stringResource(R.string.permission_denied_message),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Black,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.heightIn(min = 16.dp))
        Button(
            onClick = onOpenSettingsClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black,
            ),
        ) {
            Text(
                text = stringResource(R.string.permission_open_settings),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ContactsList(
    contacts: List<Contact>,
    onCall: (String) -> Unit,
) {
    if (contacts.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.empty_contacts),
                style = MaterialTheme.typography.titleLarge,
                color = Color.Black,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    // -1 means "nothing expanded". rememberSaveable so the expanded card
    // survives rotation or process death.
    var expandedId by rememberSaveable { mutableLongStateOf(-1L) }
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(
            items = contacts,
            key = { contact -> "${contact.id}|${contact.phoneNumber}" },
        ) { contact ->
            val isExpanded = expandedId == contact.id
            ContactItem(
                contact = contact,
                expanded = isExpanded,
                onToggle = { expandedId = if (isExpanded) -1L else contact.id },
                onCall = { onCall(contact.phoneNumber) },
            )
        }
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
