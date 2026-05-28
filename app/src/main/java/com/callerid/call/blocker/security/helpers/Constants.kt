package com.callerid.call.blocker.security.helpers

import com.callerid.call.blocker.security.models.RefreshMessages
import com.simplemobiletools.commons.helpers.TAB_CALL_HISTORY
import com.simplemobiletools.commons.helpers.TAB_CONTACTS
import com.simplemobiletools.commons.helpers.TAB_FAVORITES
import org.greenrobot.eventbus.EventBus
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import kotlin.math.abs
import kotlin.random.Random

// shared prefs

const val LINK_POLICY = "https://sites.google.com/view/tarikpolicy"
const val WEB_CLIENT_ID = "392089957793-d7pbmojdjkvnlv2ddt6sjrvqpd2v30hg.apps.googleusercontent.com"

const val SPEED_DIAL = "speed_dial"
const val REMEMBER_SIM_PREFIX = "remember_sim_"
const val GROUP_SUBSEQUENT_CALLS = "group_subsequent_calls"
const val OPEN_DIAL_PAD_AT_LAUNCH = "open_dial_pad_at_launch"
const val DISABLE_PROXIMITY_SENSOR = "disable_proximity_sensor"
const val DISABLE_SWIPE_TO_ANSWER = "disable_swipe_to_answer"
const val SHOW_TABS = "show_tabs"
const val FAVORITES_CONTACTS_ORDER = "favorites_contacts_order"
const val FAVORITES_CUSTOM_ORDER_SELECTED = "favorites_custom_order_selected"
const val WAS_OVERLAY_SNACKBAR_CONFIRMED = "was_overlay_snackbar_confirmed"
const val DIALPAD_VIBRATION = "dialpad_vibration"
const val DIALPAD_BEEPS = "dialpad_beeps"
const val HIDE_DIALPAD_NUMBERS = "hide_dialpad_numbers"
const val ALWAYS_SHOW_FULLSCREEN = "always_show_fullscreen"
const val PINNED_CONVERSATIONS = "pinned_conversations"
const val IS_ARCHIVE_AVAILABLE = "is_archive_available"
const val ENABLE_DELIVERY_REPORTS = "enable_delivery_reports"
const val SEND_LONG_MESSAGE_MMS = "send_long_message_mms"
const val SEND_GROUP_MESSAGE_MMS = "send_group_message_mms"
const val USE_RECYCLE_BIN = "use_recycle_bin"
const val THREAD_ID = "thread_id"
const val SCHEDULED_MESSAGE_ID = "scheduled_message_id"
const val THREAD_TITLE = "thread_title"
const val THREAD_IMAGE = "thread_image"
const val MESSAGE_ID = "message_id"
const val THREAD_PHONE_NUMBER = "thread_phone_number"
const val THREAD_TEXT = "thread_text"
const val THREAD_NUMBER = "thread_number"
const val THREAD_ATTACHMENT_URI = "thread_attachment_uri"
const val THREAD_ATTACHMENT_URIS = "thread_attachment_uris"
const val IS_RECYCLE_BIN = "is_recycle_bin"
const val USE_SIMPLE_CHARACTERS = "use_simple_characters"
const val SEARCHED_MESSAGE_ID = "searched_message_id"
const val SEND_ON_ENTER = "send_on_enter"
const val SOFT_KEYBOARD_HEIGHT = "soft_keyboard_height"
const val MMS_FILE_SIZE_LIMIT = "mms_file_size_limit"
const val IS_MMS = "is_mms"
const val NOTIFICATION_CHANNEL = "sms_messenger"
const val LOCK_SCREEN_VISIBILITY = "lock_screen_visibility"
const val BLOCKED_KEYWORDS = "blocked_keywords"
const val BLOCK_CALL_TYPE = "block_call_type"
const val ENABLE_COMMON_SPAMMER = "enable_common_spammer"
const val ENABLE_PRIVATE_HIDDEN_NUMBER = "enable_private_hidden_number"
const val ENABLE_INTERNATIONAL_NUMBER = "enable_international_number"
const val ENABLE_NOT_IN_CONTACT = "enable_not_in_contact"
const val ENABLE_CALL_NOTIFICATION = "enable_call_notification"
const val ENABLE_MESSAGE_NOTIFICATION = "enable_message_notification"
const val ENABLE_VIBRATE = "enable_vibrate"
const val ENABLE_LOAD_DATA = "enable_load_data"
const val ENABLE_LOAD_DATA_SECOND = "enable_load_data_second"
const val FILE_SIZE_NONE = -1L
const val ALL_TABS_MASK = TAB_CONTACTS or TAB_FAVORITES or TAB_CALL_HISTORY
const val MESSAGES_LIMIT = 30
val tabsList = arrayListOf(TAB_CONTACTS, TAB_FAVORITES, TAB_CALL_HISTORY)
const val USE_SIM_ID_PREFIX = "use_sim_id_"
const val INTENT_FROM = "intent_from"
const val NOTIFICATION_SEARCH_ACTION = "notification_search_action"

private const val PATH = "com.com.callerid.call.blocker.security.action."
const val ACCEPT_CALL = PATH + "accept_call"
const val DECLINE_CALL = PATH + "decline_call"
const val MARK_AS_READ = PATH + "mark_as_read"
const val REPLY = PATH + "reply"

const val DIALPAD_TONE_LENGTH_MS = 150L // The length of DTMF tones in milliseconds

const val MIN_RECENTS_THRESHOLD = 50
const val MIN_RECENTS_FILTER_THRESHOLD = 50

const val TIME_SHOW_SEARCH_NOTIFICATION = 1 ///Minutes
const val TIME_SHOW_ACTIVITY_INFO_LOCK_SCREEN = 15 ///Minutes
const val TIME_SHOW_NOTIFICATION = 1 ///Minutes
fun refreshMessages() {
    EventBus.getDefault().post(RefreshMessages())
}

/** Not to be used with real messages persisted in the telephony db. This is for internal use only (e.g. scheduled messages, notification ids etc). */
fun generateRandomId(length: Int = 9): Long {
    val millis = DateTime.now(DateTimeZone.UTC).millis
    val random = abs(Random(millis).nextLong())
    return random.toString().takeLast(length).toLong()
}

// intent launch request codes
const val PICK_PHOTO_INTENT = 42
const val PICK_VIDEO_INTENT = 49
const val PICK_SAVE_FILE_INTENT = 43
const val CAPTURE_PHOTO_INTENT = 44
const val CAPTURE_VIDEO_INTENT = 45
const val CAPTURE_AUDIO_INTENT = 46
const val PICK_DOCUMENT_INTENT = 47
const val PICK_CONTACT_INTENT = 48

const val THREAD_DATE_TIME = 1
const val THREAD_RECEIVED_MESSAGE = 2
const val THREAD_SENT_MESSAGE = 3
const val THREAD_SENT_MESSAGE_ERROR = 4
const val THREAD_SENT_MESSAGE_SENT = 5
const val THREAD_SENT_MESSAGE_SENDING = 6
const val THREAD_LOADING = 7

// view types for attachment list
const val ATTACHMENT_DOCUMENT = 7
const val ATTACHMENT_MEDIA = 8
const val ATTACHMENT_VCARD = 9

const val LOCK_SCREEN_SENDER_MESSAGE = 1
const val LOCK_SCREEN_SENDER = 2


const val FILE_SIZE_100_KB = 102_400L
const val FILE_SIZE_200_KB = 204_800L
const val FILE_SIZE_300_KB = 307_200L
const val FILE_SIZE_600_KB = 614_400L
const val FILE_SIZE_1_MB = 1_048_576L
const val FILE_SIZE_2_MB = 2_097_152L