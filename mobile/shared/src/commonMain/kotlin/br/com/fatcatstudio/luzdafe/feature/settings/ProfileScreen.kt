package br.com.fatcatstudio.luzdafe.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.fatcatstudio.luzdafe.app.AppContainer
import br.com.fatcatstudio.luzdafe.core.designsystem.PalavraTopBar
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionCard
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionLabel
import br.com.fatcatstudio.luzdafe.core.designsystem.formatTime
import br.com.fatcatstudio.luzdafe.core.designsystem.ReminderTimeSelector
import br.com.fatcatstudio.luzdafe.core.platform.NotificationPermission
import br.com.fatcatstudio.luzdafe.core.reminder.ReminderSettings
import androidx.lifecycle.compose.LifecycleResumeEffect
import br.com.fatcatstudio.luzdafe.resources.profile_reminder_open_settings
import br.com.fatcatstudio.luzdafe.resources.profile_reminder_permission_off
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.Feature
import br.com.fatcatstudio.luzdafe.core.session.DeleteAccountOutcome
import br.com.fatcatstudio.luzdafe.core.session.SignInProblemText
import br.com.fatcatstudio.luzdafe.core.session.UserSession
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.account_without_name
import br.com.fatcatstudio.luzdafe.resources.delete_account_failed
import br.com.fatcatstudio.luzdafe.resources.delete_account_session_expired
import br.com.fatcatstudio.luzdafe.resources.sign_in_problem_offline
import br.com.fatcatstudio.luzdafe.resources.credits_body
import br.com.fatcatstudio.luzdafe.resources.delete_account_body
import br.com.fatcatstudio.luzdafe.resources.delete_account_confirm
import br.com.fatcatstudio.luzdafe.resources.delete_account_title
import br.com.fatcatstudio.luzdafe.resources.dialog_cancel
import br.com.fatcatstudio.luzdafe.resources.dialog_close
import br.com.fatcatstudio.luzdafe.resources.placeholder_document_body
import br.com.fatcatstudio.luzdafe.resources.profile_credits
import br.com.fatcatstudio.luzdafe.resources.profile_delete_account
import br.com.fatcatstudio.luzdafe.resources.profile_go_premium
import br.com.fatcatstudio.luzdafe.resources.profile_guest
import br.com.fatcatstudio.luzdafe.resources.profile_plan_free
import br.com.fatcatstudio.luzdafe.resources.profile_plan_premium
import br.com.fatcatstudio.luzdafe.resources.profile_privacy
import br.com.fatcatstudio.luzdafe.resources.profile_reminder_switch
import br.com.fatcatstudio.luzdafe.resources.profile_reminder_time
import br.com.fatcatstudio.luzdafe.resources.profile_section_about
import br.com.fatcatstudio.luzdafe.resources.profile_section_account
import br.com.fatcatstudio.luzdafe.resources.profile_section_plan
import br.com.fatcatstudio.luzdafe.resources.profile_section_reminder
import br.com.fatcatstudio.luzdafe.resources.profile_sign_in_google
import br.com.fatcatstudio.luzdafe.resources.profile_sign_out
import br.com.fatcatstudio.luzdafe.resources.profile_signed_in_as
import br.com.fatcatstudio.luzdafe.resources.profile_simulate_expiration
import br.com.fatcatstudio.luzdafe.resources.profile_terms
import br.com.fatcatstudio.luzdafe.resources.profile_title
import br.com.fatcatstudio.luzdafe.resources.profile_version
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileRoute(container: AppContainer, notificationPermission: NotificationPermission, onOpenPlans: () -> Unit) {
    val accountViewModel = viewModel { AccountViewModel(container.sessionManager, container::clearLocalData) }
    val account by accountViewModel.uiState.collectAsStateWithLifecycle()
    val session by container.sessionStore.session.collectAsStateWithLifecycle()
    val entitlements by container.entitlementStore.entitlements.collectAsStateWithLifecycle()
    val reminder = container.preferencesStore.preferences.collectAsStateWithLifecycle().value?.reminder ?: ReminderSettings()
    // Relido ao voltar das configurações do sistema.
    var notificationsAllowed by remember { mutableStateOf(notificationPermission.isGranted()) }
    var permissionDenied by remember { mutableStateOf(false) }
    LifecycleResumeEffect(notificationPermission) {
        notificationsAllowed = notificationPermission.isGranted()
        onPauseOrDispose { }
    }
    val scope = rememberCoroutineScope()
    var dialog by remember { mutableStateOf<StringResource?>(null) }
    var dialogBody by remember { mutableStateOf<StringResource?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        PalavraTopBar(stringResource(Res.string.profile_title))
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AccountSection(
                session = session,
                state = account,
                onSignIn = accountViewModel::signIn,
                onSignOut = accountViewModel::signOut,
            )

            PlanSection(
                entitlements = entitlements,
                onOpenPlans = onOpenPlans,
                onSimulateExpiration = { container.entitlementStore.update(Entitlements.Free) },
            )

            ReminderSection(
                reminder = reminder,
                // Ligado mas sem permissão (desligada no sistema), ou a pessoa acabou de negar.
                showPermissionWarning = !notificationsAllowed && (reminder.enabled || permissionDenied),
                onEnabledChange = { enabled ->
                    if (!enabled) {
                        container.preferencesStore.setReminderEnabled(false)
                    } else {
                        scope.launch {
                            // Sem permissão o lembrete não apareceria: só liga se o sistema permitir.
                            val granted = notificationPermission.request()
                            notificationsAllowed = granted
                            permissionDenied = !granted
                            if (granted) container.preferencesStore.setReminderEnabled(true)
                        }
                    }
                },
                onTimeChange = container.preferencesStore::setReminderTime,
                onOpenSystemSettings = notificationPermission::openSystemSettings,
            )

            SectionCard {
                SectionLabel(stringResource(Res.string.profile_section_about))
                LinkItem(Res.string.profile_credits, Icons.Filled.Info) {
                    dialog = Res.string.profile_credits; dialogBody = Res.string.credits_body
                }
                LinkItem(Res.string.profile_privacy, Icons.Filled.Lock) {
                    dialog = Res.string.profile_privacy; dialogBody = Res.string.placeholder_document_body
                }
                LinkItem(Res.string.profile_terms, Icons.Filled.Info) {
                    dialog = Res.string.profile_terms; dialogBody = Res.string.placeholder_document_body
                }
                Text(
                    stringResource(Res.string.profile_version),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }

            if (session != null) {
                OutlinedButton(
                    onClick = { confirmDelete = true },
                    enabled = !account.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Text(stringResource(Res.string.profile_delete_account), Modifier.padding(start = 8.dp))
                }
            }
        }
    }

    val title = dialog
    val body = dialogBody
    if (title != null && body != null) {
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(title)) },
            text = { Text(stringResource(body)) },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text(stringResource(Res.string.dialog_close)) } },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(Res.string.delete_account_title)) },
            text = { Text(stringResource(Res.string.delete_account_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    accountViewModel.deleteAccount()
                }) {
                    Text(stringResource(Res.string.delete_account_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.dialog_cancel)) } },
        )
    }
}

@Composable
private fun AccountSection(session: UserSession?, state: AccountUiState, onSignIn: () -> Unit, onSignOut: () -> Unit) {
    SectionCard {
        SectionLabel(stringResource(Res.string.profile_section_account))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                if (session != null) {
                    stringResource(Res.string.profile_signed_in_as, session.displayName ?: stringResource(Res.string.account_without_name))
                } else {
                    stringResource(Res.string.profile_guest)
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
        }
        if (session == null) {
            Button(onClick = onSignIn, enabled = !state.isBusy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.profile_sign_in_google))
            }
        } else {
            TextButton(onClick = onSignOut, enabled = !state.isBusy) { Text(stringResource(Res.string.profile_sign_out)) }
        }
        state.signInProblem?.let { SignInProblemText(it) }
        state.deleteProblem?.let { problem ->
            Text(
                stringResource(
                    when (problem) {
                        DeleteAccountOutcome.OFFLINE -> Res.string.sign_in_problem_offline
                        DeleteAccountOutcome.SESSION_EXPIRED -> Res.string.delete_account_session_expired
                        else -> Res.string.delete_account_failed
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun PlanSection(entitlements: Entitlements, onOpenPlans: () -> Unit, onSimulateExpiration: () -> Unit) {
    val premium = entitlements.has(Feature.AD_FREE)
    SectionCard {
        SectionLabel(stringResource(Res.string.profile_section_plan))
        Text(
            stringResource(if (premium) Res.string.profile_plan_premium else Res.string.profile_plan_free),
            style = MaterialTheme.typography.titleMedium,
        )
        if (premium) {
            TextButton(onClick = onSimulateExpiration) { Text(stringResource(Res.string.profile_simulate_expiration)) }
        } else {
            Button(onClick = onOpenPlans, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.profile_go_premium))
            }
        }
    }
}

@Composable
private fun LinkItem(label: StringResource, icon: ImageVector, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(label)) },
        leadingContent = { Icon(icon, contentDescription = null) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    )
}

@Composable
private fun ReminderSection(
    reminder: ReminderSettings,
    showPermissionWarning: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onOpenSystemSettings: () -> Unit,
) {
    SectionCard {
        SectionLabel(stringResource(Res.string.profile_section_reminder))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.profile_reminder_switch), Modifier.weight(1f))
            Switch(checked = reminder.enabled, onCheckedChange = onEnabledChange)
        }
        if (reminder.enabled) {
            Text(
                stringResource(Res.string.profile_reminder_time, formatTime(reminder.time)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ReminderTimeSelector(selected = reminder.time, onSelect = onTimeChange)
        }
        if (showPermissionWarning) {
            Text(
                stringResource(Res.string.profile_reminder_permission_off),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
            OutlinedButton(onClick = onOpenSystemSettings) {
                Text(stringResource(Res.string.profile_reminder_open_settings))
            }
        }
    }
}
