package com.focusguard.ui.account

import androidx.annotation.StringRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.data.AccountState
import com.focusguard.data.PartnerRepository
import com.focusguard.data.PartnerState
import com.focusguard.decision.PartnerPanel
import com.focusguard.server.HelpedInfo
import com.focusguard.server.PartnerInfo
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.PasswordField
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.SecondaryButton
import com.focusguard.ui.components.SecureWindowEffect
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.profiles.BottomAction
import com.focusguard.ui.profiles.GroupStack

@Composable
fun AccountScreen(viewModel: AccountViewModel, onBack: () -> Unit, onOpenBackup: () -> Unit) {
    val serverUrl by viewModel.serverUrl.collectAsStateWithLifecycle()
    val account by viewModel.state.collectAsStateWithLifecycle()
    val partner by viewModel.partnerState.collectAsStateWithLifecycle()
    val partners by viewModel.partners.collectAsStateWithLifecycle()
    val partnerNotices by viewModel.partnerNotices.collectAsStateWithLifecycle()
    val panel by viewModel.panel.collectAsStateWithLifecycle()
    val profileNames by viewModel.profileNames.collectAsStateWithLifecycle()
    val parentalMode by viewModel.parentalMode.collectAsStateWithLifecycle()
    val helping by viewModel.helping.collectAsStateWithLifecycle()
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)
    // Pide una contraseña: sin capturas de pantalla ni vista previa en apps recientes.
    SecureWindowEffect()
    AccountContent(
        serverUrl = serverUrl,
        account = account,
        partner = partner,
        partnerNotices = partnerNotices,
        parentalMode = parentalMode,
        helping = helping,
        partners = partners,
        panel = panel,
        profileNames = profileNames,
        busy = viewModel.busy,
        actions = AccountActions(
            saveServerUrl = viewModel::saveServerUrl,
            register = viewModel::register,
            login = viewModel::login,
            forgotPassword = viewModel::forgotPassword,
            resendVerification = viewModel::resendVerification,
            refresh = viewModel::refresh,
            signOut = viewModel::signOut,
            invitePartner = viewModel::invitePartner,
            refreshPartner = viewModel::refreshPartner,
            removePartner = { viewModel.removePartner() },
            removePartnerById = { viewModel.removePartner(it) },
            setPartnerNotices = viewModel::setPartnerNotices,
            setParentalMode = viewModel::setParentalMode,
            setPanel = viewModel::setPanel,
            openBackup = onOpenBackup,
        ),
        onBack = onBack,
        snackbar = snackbar,
    )
}

class AccountActions(
    val saveServerUrl: (String) -> Unit,
    val register: (String, String) -> Unit,
    val login: (String, String) -> Unit,
    val forgotPassword: (String) -> Unit,
    val resendVerification: () -> Unit,
    val refresh: () -> Unit,
    val signOut: () -> Unit,
    val invitePartner: (String) -> Unit,
    val refreshPartner: () -> Unit,
    val removePartner: () -> Unit,
    val setPartnerNotices: (Boolean) -> Unit,
    val setParentalMode: (Boolean) -> Unit,
    val openBackup: () -> Unit,
    val removePartnerById: (String) -> Unit = {},
    val setPanel: (PartnerPanel) -> Unit = {},
)

/** Las subpantallas de Cuenta: lo que no cabe en una fila. */
private enum class AccountPage(@StringRes val title: Int, val panel: PanelList? = null) {
    SERVER(R.string.account_server),
    SIGN_IN(R.string.account_sign_in_page),
    PARTNER(R.string.account_partner_page),
    INVITE(R.string.account_invite_page),
    HELPING(R.string.account_helping_page),
    PANEL(R.string.account_panel_page),
    PANEL_NOTICES(PanelList.NOTICES.title, PanelList.NOTICES),
    PANEL_BLOCKED(PanelList.BLOCKED.title, PanelList.BLOCKED),
    PANEL_AREAS(PanelList.AREAS.title, PanelList.AREAS),
    PANEL_SCREENS(PanelList.SCREENS.title, PanelList.SCREENS),
}

private fun PanelList.page() = when (this) {
    PanelList.NOTICES -> AccountPage.PANEL_NOTICES
    PanelList.BLOCKED -> AccountPage.PANEL_BLOCKED
    PanelList.AREAS -> AccountPage.PANEL_AREAS
    PanelList.SCREENS -> AccountPage.PANEL_SCREENS
}

@Composable
internal fun AccountContent(
    serverUrl: String, account: AccountState, partner: PartnerState, partnerNotices: Boolean, parentalMode: Boolean, helping: List<HelpedInfo>, busy: Boolean,
    actions: AccountActions, modifier: Modifier = Modifier, partners: List<PartnerInfo> = emptyList(), panel: PartnerPanel = PartnerPanel(),
    profileNames: List<Pair<Long, String>> = emptyList(), onBack: () -> Unit = {}, snackbar: SnackbarHostState? = null,
) {
    var page by rememberSaveable { mutableStateOf<AccountPage?>(null) }
    // El modo del panel que se está editando se comparte entre sus listas.
    var parentalTab by rememberSaveable { mutableStateOf(parentalMode) }
    val verified = account.emailVerified == true

    // Al entrar o salir de la sesión, o al cambiar el compañero, la subpantalla de turno puede dejar de tener sentido.
    LaunchedEffect(account.signedIn) {
        if (account.signedIn) {
            if (page == AccountPage.SIGN_IN) page = null
        } else if (page != null && page != AccountPage.SERVER && page != AccountPage.SIGN_IN) {
            page = null
        }
    }
    LaunchedEffect(partner, partners.size) {
        if (page == AccountPage.INVITE) page = AccountPage.PARTNER
    }

    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.account_title), modifier = modifier, onBack = onBack, snackbar = snackbar) {
                if (account.signedIn) {
                    item {
                        FgHero(
                            account.email.orEmpty(),
                            pill = when (account.emailVerified) {
                                true -> stringResource(R.string.account_email_confirmed)
                                false -> stringResource(R.string.account_email_pending)
                                null -> stringResource(R.string.account_email_unknown)
                            },
                        )
                    }
                    item {
                        FgGroup(
                            footer = if (account.emailVerified == false) {
                                stringResource(R.string.account_verify_footer)
                            } else null,
                        ) {
                            if (account.emailVerified == false) FgActionRow(stringResource(R.string.account_resend), actions.resendVerification, enabled = !busy)
                            FgActionRow(
                                stringResource(R.string.account_check_again), actions.refresh, enabled = !busy,
                                subtitle = if (account.deviceRegistered) stringResource(R.string.account_device_registered) else stringResource(R.string.account_device_pending),
                            )
                        }
                    }
                    item {
                        FgGroup {
                            FgRow(stringResource(R.string.account_server), value = serverUrl, onClick = { page = AccountPage.SERVER })
                            FgRow(
                                stringResource(R.string.account_partner_row), icon = FgIcons.Users, onClick = { page = AccountPage.PARTNER },
                                value = when (partner) {
                                    PartnerState.None -> stringResource(R.string.common_none)
                                    is PartnerState.Invited -> stringResource(R.string.common_partner_invited)
                                    is PartnerState.Active -> stringResource(R.string.common_partner_active)
                                },
                            )
                            if (helping.isNotEmpty()) FgRow(stringResource(R.string.account_helping_page), icon = FgIcons.Users, value = helping.size.toString(), onClick = { page = AccountPage.HELPING })
                            FgRow(
                                stringResource(R.string.account_backup), icon = FgIcons.Shield, onClick = actions.openBackup,
                                subtitle = stringResource(R.string.account_backup_hint),
                            )
                        }
                    }
                    item { FgGroup { FgActionRow(stringResource(R.string.account_sign_out), actions.signOut, danger = true, enabled = !busy) } }
                } else {
                    item {
                        FgHero(
                            stringResource(R.string.account_none),
                            body = stringResource(R.string.account_none_body),
                        )
                    }
                    item {
                        FgGroup {
                            FgRow(stringResource(R.string.account_server), value = serverUrl.ifBlank { stringResource(R.string.account_server_unset) }, onClick = { page = AccountPage.SERVER })
                            if (serverUrl.isNotBlank()) FgRow(stringResource(R.string.account_sign_in_page), icon = FgIcons.Users, onClick = { page = AccountPage.SIGN_IN })
                        }
                    }
                }
            }
        },
        sub = { current ->
            val back = { page = null }
            when (current) {
                AccountPage.SERVER -> ServerPage(serverUrl, editable = !account.signedIn, busy = busy, onSave = actions.saveServerUrl, snackbar = snackbar, onBack = back)
                AccountPage.SIGN_IN -> SignInPage(busy, actions, snackbar, back)
                AccountPage.PARTNER -> FgScreen(stringResource(current.title), onBack = back, snackbar = snackbar) {
                    item {
                        PartnerCard(
                            partner, partnerNotices, parentalMode, verified = verified, busy = busy, actions = actions, partners = partners,
                            onInvite = { page = AccountPage.INVITE }, onOpenPanel = { page = AccountPage.PANEL },
                        )
                    }
                }
                AccountPage.INVITE -> InvitePage(partner, busy, actions, snackbar, onBack = { page = AccountPage.PARTNER })
                AccountPage.HELPING -> FgScreen(stringResource(current.title), onBack = back, snackbar = snackbar) { item { HelpingCard(helping, partner, busy, actions) } }
                AccountPage.PANEL -> FgScreen(stringResource(current.title), onBack = { page = AccountPage.PARTNER }, snackbar = snackbar) {
                    item { PartnerPanelRoot(panel, parentalMode, parentalTab, { parentalTab = it }, { page = it.page() }) }
                }
                else -> FgScreen(stringResource(current.title), onBack = { page = AccountPage.PANEL }, snackbar = snackbar) {
                    item { PartnerPanelList(current.panel ?: PanelList.NOTICES, panel, parentalTab, profileNames, actions.setPanel) }
                }
            }
        },
    )
}

@Composable
private fun ServerPage(serverUrl: String, editable: Boolean, busy: Boolean, onSave: (String) -> Unit, snackbar: SnackbarHostState?, onBack: () -> Unit) {
    var text by rememberSaveable(serverUrl) { mutableStateOf(serverUrl) }
    FgScreen(
        stringResource(R.string.account_server), onBack = onBack, snackbar = snackbar,
        bottomBar = {
            if (editable) BottomAction {
                PrimaryButton(stringResource(R.string.account_save_address), { onSave(text) }, Modifier.fillMaxWidth(), enabled = !busy && text.isNotBlank() && text != serverUrl)
            }
        },
    ) {
        item {
            FgGroup(
                footer = if (editable) stringResource(R.string.account_server_footer)
                else stringResource(R.string.account_server_locked),
            ) {
                FgCell {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text(stringResource(R.string.account_address)) },
                        singleLine = true,
                        enabled = editable && !busy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SignInPage(busy: Boolean, actions: AccountActions, snackbar: SnackbarHostState?, onBack: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    // Sin rememberSaveable: la contraseña no debe acabar en el estado guardado de la actividad.
    var password by remember { mutableStateOf("") }
    FgScreen(
        stringResource(R.string.account_sign_in_page), onBack = onBack, snackbar = snackbar,
        bottomBar = {
            BottomAction {
                PrimaryButton(stringResource(R.string.account_sign_in), { actions.login(email, password) }, Modifier.fillMaxWidth(), enabled = !busy)
                SecondaryButton(stringResource(R.string.account_create), { actions.register(email, password) }, Modifier.fillMaxWidth(), enabled = !busy)
            }
        },
    ) {
        item {
            GroupStack {
                FgGroup {
                    FgCell {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text(stringResource(R.string.account_email)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    FgCell { PasswordField(stringResource(R.string.account_password), password, { password = it }) }
                }
                FgGroup { FgActionRow(stringResource(R.string.account_forgot), { actions.forgotPassword(email) }, enabled = !busy) }
            }
        }
    }
}

/** Las personas que me eligieron como compañero (I3); si yo no tengo compañero, puedo pedirles que lo sean también (relación mutua). */
@Composable
internal fun HelpingCard(helping: List<HelpedInfo>, partner: PartnerState, busy: Boolean, actions: AccountActions) {
    GroupStack {
        FgNote(
            stringResource(R.string.account_helping_note),
        )
        helping.forEach { person ->
            val status = buildList {
                if (person.mutual) add(stringResource(R.string.account_mutual))
                if (person.pending > 0) add(pluralStringResource(R.plurals.account_waiting_requests, person.pending, person.pending))
            }.joinToString("\n").ifBlank { null }
            FgGroup {
                FgRow(person.email, subtitle = status)
                if (!person.mutual && partner == PartnerState.None) {
                    FgActionRow(stringResource(R.string.account_make_mutual), { actions.invitePartner(person.email) }, enabled = !busy)
                }
            }
        }
    }
}

/** El correo de un compañero nuevo: el primero, o uno más (hasta [PartnerRepository.MAX_PARTNERS]). */
@Composable
private fun InvitePage(partner: PartnerState, busy: Boolean, actions: AccountActions, snackbar: SnackbarHostState?, onBack: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    FgScreen(
        stringResource(R.string.account_invite_page), onBack = onBack, snackbar = snackbar,
        bottomBar = {
            BottomAction {
                PrimaryButton(stringResource(R.string.account_invite), { actions.invitePartner(email); email = "" }, Modifier.fillMaxWidth(), enabled = !busy && email.isNotBlank())
            }
        },
    ) {
        item {
            FgGroup(
                footer = if (partner == PartnerState.None) stringResource(R.string.account_invite_footer)
                else stringResource(R.string.account_invite_more_footer, PartnerRepository.MAX_PARTNERS),
            ) {
                FgCell {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(if (partner == PartnerState.None) stringResource(R.string.account_partner_email) else stringResource(R.string.account_other_partner_email)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun PartnerCard(
    partner: PartnerState, notices: Boolean, parentalMode: Boolean, verified: Boolean, busy: Boolean, actions: AccountActions,
    partners: List<PartnerInfo>, onInvite: () -> Unit, onOpenPanel: () -> Unit,
) {
    GroupStack {
        when (partner) {
            PartnerState.None -> {
                FgNote(
                    stringResource(R.string.account_partner_intro),
                )
                if (!verified) FgNote(stringResource(R.string.account_confirm_first))
                else FgGroup { FgRow(stringResource(R.string.account_invite_page), icon = FgIcons.Users, onClick = onInvite) }
            }
            is PartnerState.Invited -> {
                FgGroup(footer = stringResource(R.string.account_invited_footer, partner.email)) {
                    FgRow(partner.email, subtitle = stringResource(R.string.account_invite_sent_row))
                    FgActionRow(stringResource(R.string.account_check_again), actions.refreshPartner, enabled = !busy)
                    if (partners.size <= 1) FgActionRow(stringResource(R.string.account_cancel_invite), actions.removePartner, danger = true, enabled = !busy)
                }
            }
            is PartnerState.Active -> {
                FgGroup(
                    footer = stringResource(R.string.account_active_footer),
                ) { FgRow(partner.email, subtitle = stringResource(R.string.account_active_partner)) }
                FgGroup {
                    FgSwitchRow(
                        stringResource(R.string.account_notify), notices, actions.setPartnerNotices,
                        subtitle = stringResource(R.string.account_notify_hint),
                    )
                    FgSwitchRow(
                        stringResource(R.string.account_parental), parentalMode, actions.setParentalMode,
                        subtitle = stringResource(R.string.account_parental_hint),
                    )
                }
                FgGroup { FgRow(stringResource(R.string.account_panel_page), onClick = onOpenPanel) }
            }
        }
        // Con compañero se pueden sumar más (hasta tres): una solicitud les llega a todos y basta con que uno la apruebe.
        if (partner != PartnerState.None) {
            if (partners.size > 1) {
                FgGroup(header = stringResource(R.string.account_your_partners)) {
                    partners.forEach { p ->
                        FgRow(
                            p.email, subtitle = if (p.accepted) stringResource(R.string.common_partner_active) else stringResource(R.string.account_pending_invite),
                            trailing = { TextButton({ actions.removePartnerById(p.id) }, enabled = !busy) { Text(if (p.accepted) stringResource(R.string.account_ask_removal) else stringResource(R.string.common_cancel)) } },
                        )
                    }
                }
            }
            if (verified && partners.size < PartnerRepository.MAX_PARTNERS) {
                FgGroup { FgRow(stringResource(R.string.account_add_partner), icon = FgIcons.Add, onClick = onInvite) }
            }
            if (partner is PartnerState.Active && partners.size <= 1) {
                FgGroup(footer = stringResource(R.string.account_removal_footer)) {
                    FgActionRow(stringResource(R.string.account_ask_removal), actions.removePartner, danger = true, enabled = !busy)
                }
            }
        }
    }
}
