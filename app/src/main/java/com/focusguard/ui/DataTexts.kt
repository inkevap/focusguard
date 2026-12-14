package com.focusguard.ui

import android.content.res.Resources
import com.focusguard.R
import com.focusguard.data.LocalException
import com.focusguard.server.ApiError
import com.focusguard.server.ApiResult
import com.focusguard.server.LocalError

/** El texto de un fallo en el idioma del teléfono. Lo que redacta el servidor se enseña tal cual. */
fun ApiError.text(res: Resources): String = when (this) {
    ApiError.Offline -> res.getString(R.string.error_offline)
    ApiError.NotConfigured -> res.getString(R.string.error_not_configured)
    ApiError.Unexpected -> res.getString(R.string.error_unexpected)
    ApiError.SessionExpired -> res.getString(R.string.error_session)
    is ApiError.Http -> local?.text(res) ?: message
    is ApiError.Local -> local?.text(res, arg) ?: message
}

/** El motivo de una excepción de la copia; el de cualquier otra, tal como venga. */
fun Throwable.userText(res: Resources): String? = if (this is LocalException) local.text(res, arg) else message

fun LocalError.text(res: Resources, arg: Int = 0): String = res.getString(
    when (this) {
        LocalError.TOO_MANY -> R.string.error_too_many
        LocalError.SERVER_DOWN -> R.string.error_server
        LocalError.REQUEST_FAILED -> R.string.error_request
        LocalError.NOT_REGISTERED -> R.string.error_not_registered
        LocalError.NOT_SENT -> R.string.error_not_sent
        LocalError.BACKUP_TOO_LARGE -> R.string.error_backup_too_large
        LocalError.RESTORE_FAILED -> R.string.error_restore_failed
        LocalError.SYNC_FAILED -> R.string.error_sync_failed
        LocalError.SYNC_BUSY -> R.string.error_sync_busy
        LocalError.SYNC_INVALID -> R.string.error_sync_invalid
        LocalError.SYNC_TOO_BIG -> R.string.error_sync_too_big
        LocalError.FILE_JSON -> R.string.error_file_json
        LocalError.FILE_VERSION -> R.string.error_file_version
        LocalError.FILE_NO_PROFILES -> R.string.error_file_no_profiles
        LocalError.FILE_PROFILE -> R.string.error_file_profile
        LocalError.FILE_WRITE -> R.string.error_file_write
        LocalError.FILE_OPEN -> R.string.error_file_open
        LocalError.RESTORE_STRICT -> R.string.error_restore_strict
    },
    arg,
)

/** El texto para el usuario de un resultado sin valor: [ok] si salió bien, el del fallo si no. */
fun ApiResult<Unit>.messageOr(res: Resources, ok: String): String = when (this) {
    is ApiResult.Ok -> ok
    is ApiResult.Failure -> error.text(res)
}
