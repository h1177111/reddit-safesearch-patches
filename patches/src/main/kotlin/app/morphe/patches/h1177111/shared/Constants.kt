package app.morphe.patches.h1177111.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_REDDIT = Compatibility(
        name = "Reddit",
        packageName = "com.reddit.frontpage",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF4500,
        targets = listOf(
            AppTarget(
                version = "2026.50.0"
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
