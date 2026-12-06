package tj.shahrvand.app

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

@Composable
internal fun AppUpdateControl(language: String) {
    val context = LocalContext.current
    val manager = remember(context) { AppUpdateManagerFactory.create(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var state by remember { mutableStateOf("") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        state = if (it.resultCode == Activity.RESULT_OK) "" else "cancelled"
    }
    fun check(resume: Boolean) {
        if (!resume) state = "checking"
        manager.appUpdateInfo.addOnSuccessListener { info ->
            if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                if (!resume) state = ""
                return@addOnSuccessListener
            }
            val availability = info.updateAvailability()
            val resumeRequired = availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            if (resume && !resumeRequired) return@addOnSuccessListener
            if (resumeRequired || (availability == UpdateAvailability.UPDATE_AVAILABLE &&
                    info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE))) {
                state = if (runCatching {
                    manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.defaultOptions(AppUpdateType.IMMEDIATE))
                }.getOrDefault(false)) "" else "unavailable"
            } else state = if (availability == UpdateAvailability.UPDATE_NOT_AVAILABLE) "current" else "unavailable"
        }.addOnFailureListener { if (!resume) state = "unavailable" }
    }
    DisposableEffect(lifecycle, manager) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) check(resume = true) }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    OutlinedButton(onClick = { check(resume = false) }, enabled = state != "checking") {
        Text(lt(language, "Санҷиши навсозӣ", "Проверить обновление", "Check for update"))
    }
    when (state) {
        "checking" -> Text(lt(language, "Навсозиро меҷӯем…", "Проверяем обновление…", "Checking for an update…"))
        "current" -> Text(lt(language, "Версияи нав дастрас нест.", "Новой версии нет.", "No newer version is available."))
        "cancelled" -> Text(lt(language, "Навсозӣ анҷом наёфт.", "Обновление не завершилось.", "The update was not completed."))
        "unavailable" -> Text(lt(language, "Google Play навсозиро дастрас накард.", "Google Play не предоставил обновление.",
            "Google Play did not provide an update."))
    }
}
