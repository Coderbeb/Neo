package com.neo.assistant.executor

import android.content.Context
import com.neo.assistant.core.CommandAction
import com.neo.assistant.utils.LogManager
import com.neo.assistant.voice.ResponseTemplates
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ActionExecutor — the command router.
 *
 * Receives a CommandAction from CommandBrain and delegates
 * to the correct controller. Returns the TTS response text.
 *
 * 3 execution strategies:
 * 1. Direct API — WiFi, Bluetooth, volume, etc.
 * 2. Settings panel + Accessibility — hotspot, airplane, etc.
 * 3. Full Accessibility — in-app navigation, typing, etc.
 */
@Singleton
class ActionExecutor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val logManager: LogManager,
    private val hardwareController: HardwareController,
    private val appController: AppController,
    private val callController: CallController,
    private val mediaController: MediaController,
    private val utilityController: UtilityController,
    private val navigationController: NavigationController
) {
    companion object {
        private const val TAG = "ActionExec"
    }

    data class ExecutionResult(
        val success: Boolean,
        val responseText: String,
        val language: String = "hi"
    )

    /**
     * Executes a command action and returns the TTS response.
     */
    suspend fun execute(action: CommandAction): ExecutionResult {
        logManager.logInfo(TAG, "Executing: ${action::class.simpleName}")

        return try {
            when (action) {
                // ─── Navigation ─────────────────────────────────────
                is CommandAction.GoHome -> hardwareController.goHome()
                is CommandAction.GoBack -> hardwareController.goBack()
                is CommandAction.RecentApps -> hardwareController.recentApps()
                is CommandAction.OpenNotifications -> hardwareController.openNotifications()
                is CommandAction.OpenQuickSettings -> hardwareController.openQuickSettings()
                is CommandAction.ScrollDown -> hardwareController.scrollDown()
                is CommandAction.ScrollUp -> hardwareController.scrollUp()
                is CommandAction.SwipeLeft -> hardwareController.swipeLeft()
                is CommandAction.SwipeRight -> hardwareController.swipeRight()
                is CommandAction.ScrollToTop -> hardwareController.scrollToTop()
                is CommandAction.ScrollToBottom -> hardwareController.scrollToBottom()
                is CommandAction.LockScreen -> hardwareController.lockScreen()

                // ─── App Control ────────────────────────────────────
                is CommandAction.OpenApp -> appController.openApp(action.appName)
                is CommandAction.CloseApp -> appController.closeApp(action.appName)
                is CommandAction.ListApps -> appController.listApps()
                is CommandAction.SwitchApp -> hardwareController.recentApps()
                is CommandAction.ClearNotifications -> hardwareController.clearNotifications()

                // ─── Screen Interaction ─────────────────────────────
                is CommandAction.ReadScreen -> hardwareController.readScreen()
                is CommandAction.ListClickables -> hardwareController.listClickables()
                is CommandAction.ClickItem -> hardwareController.clickItem(action.index)
                is CommandAction.TapText -> hardwareController.tapText(action.text)
                is CommandAction.LongPress -> hardwareController.longPress(action.text)
                is CommandAction.TypeText -> hardwareController.typeText(action.text)
                is CommandAction.ClearText -> hardwareController.clearText()
                is CommandAction.FocusNext -> hardwareController.focusNext()
                is CommandAction.FocusPrevious -> hardwareController.focusPrevious()

                // ─── Hardware Toggles ───────────────────────────────
                is CommandAction.WifiOn -> hardwareController.setWifi(true)
                is CommandAction.WifiOff -> hardwareController.setWifi(false)
                is CommandAction.WifiStatus -> hardwareController.getWifiStatus()
                is CommandAction.BluetoothOn -> hardwareController.setBluetooth(true)
                is CommandAction.BluetoothOff -> hardwareController.setBluetooth(false)
                is CommandAction.FlashlightOn -> hardwareController.setFlashlight(true)
                is CommandAction.FlashlightOff -> hardwareController.setFlashlight(false)
                is CommandAction.HotspotOn -> hardwareController.setHotspot(true)
                is CommandAction.HotspotOff -> hardwareController.setHotspot(false)
                is CommandAction.LocationOn -> hardwareController.setLocation(true)
                is CommandAction.LocationOff -> hardwareController.setLocation(false)
                is CommandAction.AutoRotateOn -> hardwareController.setAutoRotate(true)
                is CommandAction.AutoRotateOff -> hardwareController.setAutoRotate(false)
                is CommandAction.DndOn -> hardwareController.setDnd(true)
                is CommandAction.DndOff -> hardwareController.setDnd(false)
                is CommandAction.AirplaneOn -> hardwareController.setAirplane(true)
                is CommandAction.AirplaneOff -> hardwareController.setAirplane(false)
                is CommandAction.MobileDataOn -> hardwareController.setMobileData(true)
                is CommandAction.MobileDataOff -> hardwareController.setMobileData(false)
                is CommandAction.VolumeUp -> hardwareController.volumeUp()
                is CommandAction.VolumeDown -> hardwareController.volumeDown()
                is CommandAction.VolumeMute -> hardwareController.volumeMute()
                is CommandAction.VolumeFull -> hardwareController.volumeFull()
                is CommandAction.SetVolume -> hardwareController.setVolume(action.level)
                is CommandAction.BrightnessUp -> hardwareController.brightnessUp()
                is CommandAction.BrightnessDown -> hardwareController.brightnessDown()
                is CommandAction.BrightnessFull -> hardwareController.setBrightness(255)
                is CommandAction.BrightnessLow -> hardwareController.setBrightness(30)
                is CommandAction.SetBrightness -> hardwareController.setBrightness(action.level)
                is CommandAction.BatteryStatus -> hardwareController.getBatteryStatus()

                // ─── Calls ──────────────────────────────────────────
                is CommandAction.MakeCall -> callController.makeCall(action.contact)
                is CommandAction.DialNumber -> callController.dialNumber(action.number)
                is CommandAction.AnswerCall -> callController.answerCall()
                is CommandAction.EndCall -> callController.endCall()
                is CommandAction.RejectCall -> callController.rejectCall()
                is CommandAction.SpeakerOn -> callController.setSpeaker(true)
                is CommandAction.SpeakerOff -> callController.setSpeaker(false)
                is CommandAction.MuteCall -> callController.setMute(true)
                is CommandAction.UnmuteCall -> callController.setMute(false)
                is CommandAction.Redial -> callController.redial()

                // ─── SMS ────────────────────────────────────────────
                is CommandAction.SendSms -> callController.sendSms(action.contact, action.message)
                is CommandAction.ReadSms -> callController.readSms()
                is CommandAction.ReadSmsFrom -> callController.readSmsFrom(action.contact)

                // ─── Media ──────────────────────────────────────────
                is CommandAction.MediaPlay -> mediaController.play()
                is CommandAction.MediaPause -> mediaController.pause()
                is CommandAction.MediaNext -> mediaController.next()
                is CommandAction.MediaPrevious -> mediaController.previous()
                is CommandAction.MediaStop -> mediaController.stop()
                is CommandAction.PlaySong -> mediaController.playSong(action.query)
                is CommandAction.WhatsPlaying -> mediaController.whatsPlaying()

                // ─── Utilities ──────────────────────────────────────
                is CommandAction.TellTime -> utilityController.tellTime()
                is CommandAction.TellDate -> utilityController.tellDate()
                is CommandAction.SetAlarm -> utilityController.setAlarm(action.hour, action.minute)
                is CommandAction.SetTimer -> utilityController.setTimer(action.seconds)
                is CommandAction.CancelAlarm -> utilityController.cancelAlarm()
                is CommandAction.TakePhoto -> utilityController.takePhoto()
                is CommandAction.SearchGoogle -> utilityController.searchGoogle(action.query)
                is CommandAction.SearchYouTube -> utilityController.searchYouTube(action.query)
                is CommandAction.TakeNote -> utilityController.takeNote(action.text)
                is CommandAction.ReadNotes -> utilityController.readNotes()
                is CommandAction.SetReminder -> utilityController.setReminder(action.time, action.text)
                is CommandAction.StopwatchStart -> utilityController.stopwatchStart()
                is CommandAction.StopwatchStop -> utilityController.stopwatchStop()
                is CommandAction.StopwatchReset -> utilityController.stopwatchReset()
                is CommandAction.Calculator -> utilityController.calculate(action.expression)

                // ─── Security ───────────────────────────────────────
                is CommandAction.UnlockPhone -> ExecutionResult(false, ResponseTemplates.PIN_REQUIRED_HI)
                is CommandAction.LockPhone -> hardwareController.lockScreen()
                is CommandAction.ChangePin -> ExecutionResult(false, "PIN change Phase 8 mein hoga")
                is CommandAction.LockApp -> ExecutionResult(false, "App lock Phase 8 mein hoga")
                is CommandAction.EmergencyCall -> callController.dialNumber("112")

                // ─── Autonomous ─────────────────────────────────────
                is CommandAction.SendWhatsApp -> ExecutionResult(false, "WhatsApp automation Phase 8 mein hoga")
                is CommandAction.PlayYouTube -> utilityController.searchYouTube(action.query)
                is CommandAction.ReadLastChat -> ExecutionResult(false, "Chat reading Phase 8 mein hoga")
                is CommandAction.WhatsAppCall -> ExecutionResult(false, "WhatsApp call Phase 8 mein hoga")

                // ─── Navigation ─────────────────────────────────────
                is CommandAction.NavigateTo -> navigationController.navigateTo(action.place)
                is CommandAction.WhereAmI -> navigationController.whereAmI()

                // ─── UPI ────────────────────────────────────────────
                is CommandAction.SendUpiPayment -> ExecutionResult(false, "UPI payment Phase 8 mein hoga")

                // ─── Meta ───────────────────────────────────────────
                is CommandAction.Help -> ExecutionResult(true, ResponseTemplates.HELP_HI)
                is CommandAction.StopCancel -> ExecutionResult(true, "Theek hai, ruk gaya")
                is CommandAction.RepeatLast -> ExecutionResult(false, "Repeat not yet implemented")
                is CommandAction.SpeakSlower -> {
                    // TTSManager will handle this
                    ExecutionResult(true, "Ab dheere bolunga")
                }
                is CommandAction.SpeakFaster -> {
                    ExecutionResult(true, "Ab tez bolunga")
                }
                is CommandAction.OpenSettings -> {
                    appController.openApp("settings")
                }

                // ─── Unknown ────────────────────────────────────────
                is CommandAction.Unknown -> {
                    ExecutionResult(false, ResponseTemplates.NOT_UNDERSTOOD_HI)
                }
            }
        } catch (e: Exception) {
            logManager.logError(TAG, "Execution failed: ${e.message}")
            ExecutionResult(
                false,
                ResponseTemplates.format(
                    ResponseTemplates.ACTION_FAILED_HI,
                    "reason" to (e.message ?: "Unknown error")
                )
            )
        }
    }
}
