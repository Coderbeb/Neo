package com.neo.assistant.core

/**
 * CommandAction — sealed class representing ALL possible Neo commands.
 * Each variant carries the parameters needed for execution.
 */
sealed class CommandAction {

    // ─── Navigation ─────────────────────────────────────────────────────────
    data object GoHome : CommandAction()
    data object GoBack : CommandAction()
    data object RecentApps : CommandAction()
    data object OpenNotifications : CommandAction()
    data object OpenQuickSettings : CommandAction()
    data object ScrollDown : CommandAction()
    data object ScrollUp : CommandAction()
    data object SwipeLeft : CommandAction()
    data object SwipeRight : CommandAction()
    data object ScrollToTop : CommandAction()
    data object ScrollToBottom : CommandAction()
    data object LockScreen : CommandAction()

    // ─── App Control ────────────────────────────────────────────────────────
    data class OpenApp(val appName: String) : CommandAction()
    data class CloseApp(val appName: String) : CommandAction()
    data object ListApps : CommandAction()
    data object SwitchApp : CommandAction()
    data object ClearNotifications : CommandAction()

    // ─── Screen Interaction ─────────────────────────────────────────────────
    data object ReadScreen : CommandAction()
    data object ListClickables : CommandAction()
    data class ClickItem(val index: Int) : CommandAction()
    data class TapText(val text: String) : CommandAction()
    data class LongPress(val text: String) : CommandAction()
    data class TypeText(val text: String) : CommandAction()
    data object ClearText : CommandAction()
    data object FocusNext : CommandAction()
    data object FocusPrevious : CommandAction()

    // ─── Call Management ────────────────────────────────────────────────────
    data class MakeCall(val contact: String) : CommandAction()
    data class DialNumber(val number: String) : CommandAction()
    data object AnswerCall : CommandAction()
    data object EndCall : CommandAction()
    data object RejectCall : CommandAction()
    data object SpeakerOn : CommandAction()
    data object SpeakerOff : CommandAction()
    data object MuteCall : CommandAction()
    data object UnmuteCall : CommandAction()
    data object Redial : CommandAction()

    // ─── SMS ────────────────────────────────────────────────────────────────
    data class SendSms(val contact: String, val message: String) : CommandAction()
    data object ReadSms : CommandAction()
    data class ReadSmsFrom(val contact: String) : CommandAction()

    // ─── Hardware ───────────────────────────────────────────────────────────
    data object WifiOn : CommandAction()
    data object WifiOff : CommandAction()
    data object WifiStatus : CommandAction()
    data object BluetoothOn : CommandAction()
    data object BluetoothOff : CommandAction()
    data object HotspotOn : CommandAction()
    data object HotspotOff : CommandAction()
    data object LocationOn : CommandAction()
    data object LocationOff : CommandAction()
    data object FlashlightOn : CommandAction()
    data object FlashlightOff : CommandAction()
    data object AutoRotateOn : CommandAction()
    data object AutoRotateOff : CommandAction()
    data object DndOn : CommandAction()
    data object DndOff : CommandAction()
    data object AirplaneOn : CommandAction()
    data object AirplaneOff : CommandAction()
    data object VolumeUp : CommandAction()
    data object VolumeDown : CommandAction()
    data object VolumeMute : CommandAction()
    data object VolumeFull : CommandAction()
    data class SetVolume(val level: Int) : CommandAction()
    data object BrightnessUp : CommandAction()
    data object BrightnessDown : CommandAction()
    data object BrightnessFull : CommandAction()
    data object BrightnessLow : CommandAction()
    data class SetBrightness(val level: Int) : CommandAction()
    data object BatteryStatus : CommandAction()
    data object MobileDataOn : CommandAction()
    data object MobileDataOff : CommandAction()

    // ─── Media ──────────────────────────────────────────────────────────────
    data object MediaPlay : CommandAction()
    data object MediaPause : CommandAction()
    data object MediaNext : CommandAction()
    data object MediaPrevious : CommandAction()
    data object MediaStop : CommandAction()
    data class PlaySong(val query: String) : CommandAction()
    data object WhatsPlaying : CommandAction()

    // ─── Utilities ──────────────────────────────────────────────────────────
    data object TellTime : CommandAction()
    data object TellDate : CommandAction()
    data class SetAlarm(val hour: Int, val minute: Int) : CommandAction()
    data class SetTimer(val seconds: Int) : CommandAction()
    data object CancelAlarm : CommandAction()
    data object TakePhoto : CommandAction()
    data class SearchGoogle(val query: String) : CommandAction()
    data class SearchYouTube(val query: String) : CommandAction()
    data class TakeNote(val text: String) : CommandAction()
    data object ReadNotes : CommandAction()
    data class SetReminder(val time: Long, val text: String) : CommandAction()
    data object StopwatchStart : CommandAction()
    data object StopwatchStop : CommandAction()
    data object StopwatchReset : CommandAction()
    data class Calculator(val expression: String) : CommandAction()

    // ─── Security ───────────────────────────────────────────────────────────
    data object UnlockPhone : CommandAction()
    data object LockPhone : CommandAction()
    data object ChangePin : CommandAction()
    data class LockApp(val appName: String) : CommandAction()
    data object EmergencyCall : CommandAction()

    // ─── Autonomous ─────────────────────────────────────────────────────────
    data class SendWhatsApp(val contact: String, val message: String) : CommandAction()
    data class PlayYouTube(val query: String) : CommandAction()
    data class ReadLastChat(val contact: String) : CommandAction()
    data class WhatsAppCall(val contact: String) : CommandAction()

    // ─── Navigation/Maps ────────────────────────────────────────────────────
    data class NavigateTo(val place: String) : CommandAction()
    data object WhereAmI : CommandAction()

    // ─── UPI ────────────────────────────────────────────────────────────────
    data class SendUpiPayment(val contact: String, val amount: String, val app: String) : CommandAction()

    // ─── Meta ───────────────────────────────────────────────────────────────
    data object Help : CommandAction()
    data object StopCancel : CommandAction()
    data object RepeatLast : CommandAction()
    data object SpeakSlower : CommandAction()
    data object SpeakFaster : CommandAction()
    data object OpenSettings : CommandAction()

    // ─── Unknown ────────────────────────────────────────────────────────────
    data class Unknown(val rawText: String) : CommandAction()
}
