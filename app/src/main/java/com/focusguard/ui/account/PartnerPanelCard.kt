package com.focusguard.ui.account

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.runtime.Composable
import com.focusguard.decision.PartnerArea
import com.focusguard.decision.PartnerChoices
import com.focusguard.decision.PartnerPanel
import com.focusguard.model.BlockReason
import com.focusguard.model.PartnerEventType
import com.focusguard.model.StrictProtection
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgCheckRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.profiles.GroupStack

/** Las listas de casillas del panel del compañero: cada una es una subpantalla. */
internal enum class PanelList(@StringRes val title: Int) {
    NOTICES(R.string.panel_list_notices),
    BLOCKED(R.string.panel_list_blocked),
    AREAS(R.string.panel_list_areas),
    SCREENS(R.string.panel_list_screens),
}

private fun PartnerPanel.choices(parental: Boolean) = if (parental) this.parental else watch

/**
 * Qué se le avisa a tu compañero y qué se protege con él, sin necesitar el modo estricto. Se elige aparte para «Avisarle lo que pasa» y para el
 * modo parental; vale el del modo que esté en uso. Añadir es libre; quitar un aviso o una protección lo tiene que aprobar el compañero.
 * Esta es la raíz: elige el modo y abre cada lista.
 */
@Composable
internal fun PartnerPanelRoot(panel: PartnerPanel, parentalOn: Boolean, parentalTab: Boolean, onTab: (Boolean) -> Unit, onOpen: (PanelList) -> Unit) {
    val shown = panel.choices(parentalTab)
    val blockedOn = PartnerPanel.BLOCK_REASONS.count { it !in shown.blockedReasonsOff }
    GroupStack {
        FgGroup(
            footer = stringResource(R.string.panel_footer) + " " +
                stringResource(if (parentalTab == parentalOn) R.string.panel_in_use else R.string.panel_not_in_use),
        ) {
            FgCell {
                ChipChoices(options = listOf(false to stringResource(R.string.panel_tab_watch), true to stringResource(R.string.account_parental)), selected = parentalTab, onSelect = onTab)
            }
        }
        FgGroup {
            FgRow(stringResource(PanelList.NOTICES.title), value = stringResource(R.string.common_x_of_y, PartnerPanel.NOTICE_TYPES.count { it !in shown.noticesOff }, PartnerPanel.NOTICE_TYPES.size), onClick = { onOpen(PanelList.NOTICES) })
            FgRow(stringResource(PanelList.BLOCKED.title), value = stringResource(R.string.common_x_of_y, blockedOn, PartnerPanel.BLOCK_REASONS.size), onClick = { onOpen(PanelList.BLOCKED) })
            FgRow(stringResource(PanelList.AREAS.title), value = stringResource(R.string.common_x_of_y, shown.areas.size, PartnerArea.entries.size), onClick = { onOpen(PanelList.AREAS) })
            FgRow(stringResource(PanelList.SCREENS.title), value = stringResource(R.string.common_x_of_y, shown.protections.size, PartnerPanel.PROTECTIONS.size), onClick = { onOpen(PanelList.SCREENS) })
        }
    }
}

/** Una de las listas de casillas del panel, para el modo [parentalTab]. */
@Composable
internal fun PartnerPanelList(list: PanelList, panel: PartnerPanel, parentalTab: Boolean, profiles: List<Pair<Long, String>>, onChange: (PartnerPanel) -> Unit) {
    val shown = panel.choices(parentalTab)
    fun update(choices: PartnerChoices) = onChange(if (parentalTab) panel.copy(parental = choices) else panel.copy(watch = choices))

    GroupStack {
        when (list) {
            PanelList.NOTICES -> FgGroup {
                PartnerPanel.NOTICE_TYPES.forEach { type ->
                    FgCheckRow(noticeLabel(type), type !in shown.noticesOff, { on -> update(shown.copy(noticesOff = if (on) shown.noticesOff - type else shown.noticesOff + type)) })
                }
            }
            PanelList.BLOCKED -> {
                FgGroup(footer = stringResource(R.string.panel_blocked_footer)) {
                    PartnerPanel.BLOCK_REASONS.forEach { reason ->
                        FgCheckRow(reasonLabel(reason), reason !in shown.blockedReasonsOff, { on -> update(shown.copy(blockedReasonsOff = if (on) shown.blockedReasonsOff - reason else shown.blockedReasonsOff + reason)) })
                    }
                }
                if (profiles.isNotEmpty()) {
                    FgGroup(header = stringResource(R.string.panel_by_profile)) {
                        profiles.forEach { (id, name) ->
                            FgCheckRow(name, id !in shown.blockedProfilesOff, { on -> update(shown.copy(blockedProfilesOff = if (on) shown.blockedProfilesOff - id else shown.blockedProfilesOff + id)) })
                        }
                    }
                }
            }
            PanelList.AREAS -> FgGroup(footer = stringResource(R.string.panel_areas_footer)) {
                PartnerArea.entries.forEach { area ->
                    val (title, hint) = areaText(area)
                    FgCheckRow(title, area in shown.areas, { on -> update(shown.copy(areas = if (on) shown.areas + area else shown.areas - area)) }, subtitle = hint)
                }
            }
            PanelList.SCREENS -> FgGroup {
                PartnerPanel.PROTECTIONS.forEach { protection ->
                    val (title, hint) = protectionText(protection)
                    FgCheckRow(title, protection in shown.protections, { on -> update(shown.copy(protections = if (on) shown.protections + protection else shown.protections - protection)) }, subtitle = hint)
                }
            }
        }
    }
}

@Composable
private fun reasonLabel(reason: BlockReason) = when (reason) {
    BlockReason.PROFILE_APP -> stringResource(R.string.panel_reason_app)
    BlockReason.PROFILE_WEB -> stringResource(R.string.panel_reason_web)
    BlockReason.NOT_ALLOWED -> stringResource(R.string.panel_reason_not_allowed)
    BlockReason.LIMIT_REACHED -> stringResource(R.string.panel_reason_limit)
    BlockReason.SUB_APP -> stringResource(R.string.panel_reason_subapp)
    BlockReason.NEW_APP -> stringResource(R.string.panel_reason_new_app)
    BlockReason.EMBEDDED_BROWSER -> stringResource(R.string.panel_reason_embedded)
    BlockReason.UNSUPPORTED_BROWSER -> stringResource(R.string.panel_reason_unsupported)
    BlockReason.ADULT_CONTENT -> stringResource(R.string.panel_reason_adult)
    BlockReason.IMAGE_CONTENT -> stringResource(R.string.panel_reason_image)
    BlockReason.PRIVATE_BROWSING -> stringResource(R.string.panel_reason_private)
    BlockReason.BROWSER_FLAGS -> stringResource(R.string.panel_reason_flags)
    else -> reason.name
}

@Composable
private fun areaText(area: PartnerArea): Pair<String, String?> = when (area) {
    PartnerArea.PROFILES_EDIT -> stringResource(R.string.panel_area_edit) to stringResource(R.string.panel_area_edit_hint)
    PartnerArea.PROFILES_PAUSE -> stringResource(R.string.panel_area_pause) to null
    PartnerArea.ADULT_FILTER -> stringResource(R.string.panel_area_adult) to stringResource(R.string.panel_area_adult_hint)
    PartnerArea.DNS_FILTER -> stringResource(R.string.panel_area_dns) to stringResource(R.string.panel_area_dns_hint)
    PartnerArea.IMAGES -> stringResource(R.string.panel_area_images) to stringResource(R.string.panel_area_images_hint)
    PartnerArea.NEW_APPS -> stringResource(R.string.panel_area_new_apps) to null
    PartnerArea.EMBEDDED_BROWSERS -> stringResource(R.string.panel_area_embedded) to stringResource(R.string.panel_area_embedded_hint)
    PartnerArea.FLOATING_WINDOWS -> stringResource(R.string.panel_area_floating) to null
    PartnerArea.APPROVAL_MODE -> stringResource(R.string.panel_area_approval) to null
    PartnerArea.DAY_START -> stringResource(R.string.panel_area_day_start) to stringResource(R.string.panel_area_day_start_hint)
    PartnerArea.SERVER -> stringResource(R.string.panel_area_server) to stringResource(R.string.panel_area_server_hint)
    PartnerArea.PARTNER_SETTINGS -> stringResource(R.string.panel_area_partner) to stringResource(R.string.panel_area_partner_hint)
    PartnerArea.LAUNCHER_ICON -> stringResource(R.string.panel_area_icon) to stringResource(R.string.panel_area_icon_hint)
    PartnerArea.STREAK -> stringResource(R.string.panel_area_streak) to null
}

@Composable
private fun noticeLabel(type: PartnerEventType) = when (type) {
    PartnerEventType.BLOCKED -> stringResource(R.string.panel_notice_blocked)
    PartnerEventType.SETTINGS_ATTEMPT -> stringResource(R.string.panel_notice_settings)
    PartnerEventType.PIN_RECOVERY -> stringResource(R.string.panel_notice_pin)
    PartnerEventType.UNINSTALL_ATTEMPT -> stringResource(R.string.panel_notice_uninstall)
    PartnerEventType.PROTECTION_OFF -> stringResource(R.string.panel_notice_protection_off)
    PartnerEventType.PANIC -> stringResource(R.string.panel_notice_panic)
    PartnerEventType.EMERGENCY_UNLOCK -> stringResource(R.string.panel_notice_emergency)
    PartnerEventType.ICON_CHANGED -> stringResource(R.string.panel_notice_icon)
    PartnerEventType.DNS_COUNTS -> stringResource(R.string.panel_notice_dns)
    PartnerEventType.URGE_REPORT -> stringResource(R.string.panel_notice_urges)
}

@Composable
private fun protectionText(protection: StrictProtection): Pair<String, String?> = when (protection) {
    StrictProtection.EDIT_LOCK -> stringResource(R.string.panel_p_edit) to stringResource(R.string.panel_p_edit_hint)
    StrictProtection.SETTINGS_GUARD -> stringResource(R.string.strict_p_settings) to stringResource(R.string.strict_p_settings_hint)
    StrictProtection.RECENTS -> stringResource(R.string.strict_p_recents) to null
    StrictProtection.SPLIT_SCREEN -> stringResource(R.string.strict_p_split) to null
    StrictProtection.POWER_MENU -> stringResource(R.string.strict_p_power) to null
    StrictProtection.NOTIFICATION_SHADE -> stringResource(R.string.strict_p_shade) to stringResource(R.string.panel_p_shade_hint)
    StrictProtection.PURCHASE_DIALOGS -> stringResource(R.string.strict_p_purchases) to null
    StrictProtection.TASK_MANAGER -> stringResource(R.string.strict_p_tasks) to null
    StrictProtection.BATTERY_SAVER -> stringResource(R.string.strict_p_battery) to null
}
