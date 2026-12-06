package tj.shahrvand.app

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
internal fun AppUpdateControl(language: String) {
    Text(lt(language,
        "Барои навсозии ин APK версияи нав бо ҳамон имзо лозим аст.",
        "Для обновления этого APK нужна новая версия с той же подписью.",
        "Updating this APK requires a newer build with the same signing certificate."))
}
