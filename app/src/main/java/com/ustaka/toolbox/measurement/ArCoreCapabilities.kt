package com.ustaka.toolbox.measurement

import android.content.Context
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Session

object ArCoreCapabilities {
    fun availability(context: Context): String = try {
        when (ArCoreApk.getInstance().checkAvailability(context)) {
            ArCoreApk.Availability.SUPPORTED_INSTALLED -> "ARCore установлен и поддерживается"
            ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD -> "Нужно обновить Google Play Services for AR"
            ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED -> "Нужно установить Google Play Services for AR"
            ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> "Устройство не сертифицировано для ARCore"
            else -> "Совместимость ARCore проверяется / пока не определена"
        }
    } catch (e: Exception) {
        "Не удалось проверить ARCore: ${e.message ?: "неизвестная ошибка"}"
    }

    fun depthSupported(session: Session): Boolean = try {
        session.isDepthModeSupported(Config.DepthMode.AUTOMATIC)
    } catch (_: Exception) {
        false
    }
}
