package app.bustime.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BUSTIME = Compatibility(
        name = "Bustime",
        packageName = "com.indie.bustime",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5A623,
        targets = listOf(
            AppTarget(
                version = "1.1.6",
                minSdk = 29
            )
        )
    )
}
