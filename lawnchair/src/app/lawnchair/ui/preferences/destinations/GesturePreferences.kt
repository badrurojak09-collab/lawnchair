package app.lawnchair.ui.preferences.destinations

import android.content.Intent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.lawnchair.gestures.config.GestureHandlerConfig
import app.lawnchair.gestures.handlers.SleepMode
import app.lawnchair.hyperos.panel.HyperosPanelActivity
import app.lawnchair.preferences.getAdapter
import app.lawnchair.preferences2.preferenceManager2
import app.lawnchair.ui.preferences.LocalIsExpandedScreen
import app.lawnchair.ui.preferences.components.GestureHandlerPreference
import app.lawnchair.ui.preferences.components.controls.ListPreference
import app.lawnchair.ui.preferences.components.layout.PreferenceGroup
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.preferences.components.layout.PreferenceTemplate
import com.android.launcher3.R
import com.patrykmichalik.opto.core.setBlocking
import kotlinx.coroutines.launch

@Composable
fun GesturePreferences(
    modifier: Modifier = Modifier,
) {
    val prefs = preferenceManager2()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    PreferenceLayout(
        label = stringResource(id = R.string.gestures_label),
        backArrowVisible = !LocalIsExpandedScreen.current,
        modifier = modifier,
    ) {
        PreferenceGroup {
            GestureHandlerPreference(
                adapter = prefs.doubleTapGestureHandler.getAdapter(),
                label = stringResource(id = R.string.gesture_double_tap),
            )
            GestureHandlerPreference(
                adapter = prefs.swipeUpGestureHandler.getAdapter(),
                label = stringResource(id = R.string.gesture_swipe_up),
            )
            GestureHandlerPreference(
                adapter = prefs.swipeDownGestureHandler.getAdapter(),
                label = stringResource(id = R.string.gesture_swipe_down),
            )
            GestureHandlerPreference(
                adapter = prefs.twoFingerSwipeUpGestureHandler.getAdapter(),
                label = stringResource(id = R.string.gesture_two_finger_swipe_up),
            )
            GestureHandlerPreference(
                adapter = prefs.twoFingerSwipeDownGestureHandler.getAdapter(),
                label = stringResource(id = R.string.gesture_two_finger_swipe_down),
            )
            GestureHandlerPreference(
                adapter = prefs.homePressGestureHandler.getAdapter(),
                label = stringResource(id = R.string.gesture_home_tap),
            )
            GestureHandlerPreference(
                adapter = prefs.backPressGestureHandler.getAdapter(),
                label = stringResource(id = R.string.gesture_back_tap),
            )
        }
        PreferenceGroup(heading = stringResource(id = R.string.sleep_mode_label)) {
            ListPreference(
                adapter = prefs.sleepMode.getAdapter(),
                entries = SleepMode.entries(),
                label = stringResource(id = R.string.sleep_mode_label),
            )
        }
        PreferenceGroup(heading = stringResource(id = R.string.hyperos_mode_heading)) {
            PreferenceTemplate(
                title = { Text(text = stringResource(id = R.string.hyperos_mode_apply)) },
                description = {
                    Text(text = stringResource(id = R.string.hyperos_mode_apply_summary))
                },
                onClick = {
                    scope.launch {
                        prefs.swipeDownGestureHandler.setBlocking(
                            GestureHandlerConfig.HyperosControlCenter,
                        )
                        prefs.sleepMode.setBlocking(SleepMode.DEVICE_ADMIN)
                        prefs.enableLabelInDock.setBlocking(false)
                        prefs.showIconLabelsOnHomeScreen.setBlocking(false)
                        prefs.homeIconSizeFactor.setBlocking(1.06f)
                        prefs.homeIconLabelSizeFactor.setBlocking(0.9f)
                        prefs.hotseatBackgroundCornerRadius.setBlocking(28f)
                    }
                },
            )
            PreferenceTemplate(
                title = { Text(text = stringResource(id = R.string.hyperos_mode_open_panel)) },
                description = {
                    Text(text = stringResource(id = R.string.hyperos_mode_open_panel_summary))
                },
                onClick = {
                    context.startActivity(Intent(context, HyperosPanelActivity::class.java))
                },
            )
        }
    }
}
