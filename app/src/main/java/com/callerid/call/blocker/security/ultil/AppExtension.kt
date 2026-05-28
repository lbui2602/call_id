package com.callerid.call.blocker.security.ultil

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.MediaMetadataRetriever
import android.media.RingtoneManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Parcelable
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.webkit.MimeTypeMap
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.callerid.call.blocker.security.getApplication
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.lang.System.currentTimeMillis
import java.net.NetworkInterface
import java.net.SocketException
import java.text.DecimalFormat
import java.util.Locale
import java.util.Objects
import java.util.regex.Pattern


fun verifyPhoneNumber(phone: String): Boolean {
    val phonePattern = Pattern.compile(
        "^\\+?[0-9]\\d{3,14}\$"
    )
    val phonePattern1 = Pattern.compile(
        "^(\\+\\d{1,2}\\s?)?\\(?\\d{3}\\)?[\\s.-]?\\d{3}[\\s.-]?\\d{4}\$"
    )
    val phonePattern2 = Pattern.compile(
        "^\\s*(?:\\+?(\\d{1,3}))?[-. (]*(\\d{3})[-. )]*(\\d{3})[-. ]*(\\d{4})(?: *x(\\d+))?\\s*\$"
    )
    val isValid = phonePattern2.matcher(phone.trim()).matches()
    return isValid
}

fun isValidPhoneNumber(phone: String, region: String = "IN"): Boolean {
    val phoneUtil = PhoneNumberUtil.getInstance()
    return try {
        val numberProto = phoneUtil.parse(phone, region)
        phoneUtil.isValidNumber(numberProto)
    } catch (e: NumberParseException) {
        false
    }
}

fun Context.checkNotification(): Boolean {
    return if (Build.VERSION.SDK_INT >= 33) {
        ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

fun getFirstWord(input: String): String {
    return input.trim().split("\\s+".toRegex()).firstOrNull() ?: ""
}

fun getLastWord(input: String): String {
    return input.trim().substringAfter(" ")
}

fun verifyEmail(email: String): Boolean {
    val emailPattern = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@(.+)$"
    )
    val isValid = emailPattern.matcher(email.trim()).matches()
    return isValid
}

fun hasReadCallLogPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CALL_LOG
    ) == PackageManager.PERMISSION_GRANTED
}

fun hasContactsPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CONTACTS
    ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
}

fun hasReadPhoneStatePermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_PHONE_STATE
    ) == PackageManager.PERMISSION_GRANTED
}

fun hasCallPhonePermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CALL_PHONE
    ) == PackageManager.PERMISSION_GRANTED
}

fun Activity.setLocaleApp(language: String?) {
    val locale: Locale = when (language) {
        "zh-rTW" -> Locale("zh", "TW")
        "zh-TW" -> Locale("zh", "TW")
        "zh-rCN" -> Locale("zh", "CN")
        "pt-rBR" -> Locale("pt", "BR")
        else -> Locale(language)
    }
    Locale.setDefault(locale)
    val res: Resources = resources
    val configuration = Configuration(res.configuration)
    configuration.setLocale(locale)
    configuration.setLayoutDirection(locale)
    createConfigurationContext(configuration)
}
//request
fun requestReadCallLogPermission(activity: Activity, requestCode: Int) {
    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.READ_CALL_LOG), requestCode)
}

fun requestContactsPermission(activity: Activity, requestCode: Int) {
    ActivityCompat.requestPermissions(
        activity,
        arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS),
        requestCode
    )
}

fun requestReadPhoneStatePermission(activity: Activity, requestCode: Int) {
    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.READ_PHONE_STATE), requestCode)
}

fun requestCallPhonePermission(activity: Activity, requestCode: Int) {
    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.CALL_PHONE), requestCode)
}


fun getFileName(context: Context, uri: Uri): String? {
    var name: String? = null
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            name = it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
        }
    }
    return name
}

fun Uri.uriToFile(): File? {
    return try {
        val inputStream: InputStream? = getApplication().contentResolver.openInputStream(this)
        val fileName = getFileName(getApplication(), this) ?: "temp_file"
        val file = File(getApplication().cacheDir, fileName)

        // Ghi dữ liệu từ InputStream vào File
        val outputStream = FileOutputStream(file)
        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        file
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun String?.formatStringNumber(format: String): String {
    return try {
        this?.run {
            DecimalFormat(format).format(this.toInt())
        } ?: ""
    } catch (ex: NumberFormatException) {
        this ?: ""
    }
}

fun drawableToBitmap(context: Context, drawable: Drawable): Bitmap {
    if (drawable is BitmapDrawable) {
        return drawable.bitmap
    }

    val bitmap = Bitmap.createBitmap(
        drawable.intrinsicWidth,
        drawable.intrinsicHeight,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)

    return bitmap
}

fun setPaddingEx(
    context: Context,
    view: View,
    resId: Int? = null,
    resetPadding: Boolean = false
) {
    if (resetPadding) {
        view.setPadding(0, 0, 0, 0)
    } else if (resId != null) {
        val paddingLeft = context.resources.getDimensionPixelSize(resId)
        val paddingTop = context.resources.getDimensionPixelSize(resId)
        val paddingRight = context.resources.getDimensionPixelSize(resId)
        val paddingBottom = context.resources.getDimensionPixelSize(resId)

        view.setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom)
    }
}

fun setPaddingHorEx(
    context: Context,
    view: View,
    resId: Int? = null,
    resetPadding: Boolean = false
) {
    if (resetPadding) {
        view.setPadding(0, 0, 0, 0)
    } else if (resId != null) {
        val paddingLeft = context.resources.getDimensionPixelSize(resId)
        val paddingRight = context.resources.getDimensionPixelSize(resId)

        view.setPadding(paddingLeft, 0, paddingRight, 0)
    }
}

fun setPaddingVerEx(
    context: Context,
    view: View,
    resId: Int? = null,
    resetPadding: Boolean = false
) {
    if (resetPadding) {
        view.setPadding(0, 0, 0, 0)
    } else if (resId != null) {
        val paddingTop = context.resources.getDimensionPixelSize(resId)
        val paddingBottom = context.resources.getDimensionPixelSize(resId)

        view.setPadding(0, paddingTop, 0, paddingBottom)
    }
}

fun setPaddingCusEx(
    context: Context,
    view: View,
    resIdTop: Int,
    resIdBottom: Int,
    resIdStart: Int,
    resIdEnd: Int,
) {
    val paddingTop = context.resources.getDimensionPixelSize(resIdTop)
    val paddingBottom = context.resources.getDimensionPixelSize(resIdBottom)
    val paddingStart = context.resources.getDimensionPixelSize(resIdStart)
    val paddingEnd = context.resources.getDimensionPixelSize(resIdEnd)

    view.setPadding(paddingStart, paddingTop, paddingEnd, paddingBottom)

}

fun saveImageToExternalStorage(context: Context, drawableId: Int, fileName: String): Boolean {
    val bitmap = BitmapFactory.decodeResource(context.resources, drawableId)

    val filePath =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString()
    val dir = File(filePath)

    // Tạo thư mục nếu chưa tồn tại
    if (!dir.exists()) {
        dir.mkdirs()
    }

    // Tạo file mới
    val file = File(dir, "$fileName.jpg")

    try {
        val outputStream: OutputStream = FileOutputStream(file)
        // Nén bitmap và lưu vào file
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        outputStream.flush()
        outputStream.close()

        return true
    } catch (e: IOException) {
        e.printStackTrace()
        return false
    }
}

private fun hasDrawOverlayPermission(context: Context): Boolean {
    return Settings.canDrawOverlays(context)
}


fun isImageDownloaded(fileName: String): Boolean {
    val filePath =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString()
    val file = File(filePath, "$fileName.jpg")
    return file.exists()
}

fun getImageBitmap(path: String): Bitmap? {
    val mediaMetadataRetriever = MediaMetadataRetriever()
    mediaMetadataRetriever.setDataSource(path)

    val albumArt: ByteArray? = mediaMetadataRetriever.embeddedPicture

    val bitmap = if (albumArt != null) {
        BitmapFactory.decodeByteArray(albumArt, 0, albumArt.size)
    } else {
        null
    }

    mediaMetadataRetriever.release()
    return bitmap
}

fun formatDuration(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return String.format("%02d:%02d", minutes, seconds)
}

fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"

    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
    val formattedSize = bytes / Math.pow(1024.0, digitGroups.toDouble())

    return String.format("%.2f %s", formattedSize, units[digitGroups])
}

fun formatBitrate(bitrate: Int): String {
    if (bitrate <= 0) return "0 kbps"

    val kbps = bitrate / 1000
    return "$kbps kbps"
}

fun bitmapToByteArray(bitmap: Bitmap?): ByteArray? {
    if (bitmap == null) return null
    val stream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
    return stream.toByteArray()
}

fun byteArrayToBitmap(byteArray: ByteArray?): Bitmap? {
    if (byteArray == null || byteArray.isEmpty()) return null
    return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
}

fun getMediaStoreAlbumCoverUri(albumId: Long): Uri {
    val sArtworkUri = "content://media/external/audio/albumart".toUri()
    return ContentUris.withAppendedId(sArtworkUri, albumId)
}

fun createDocumentIntent(types: Array<String>, allowedMultiple: Boolean): Intent {
    return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = if (types.isNotEmpty()) {
            putExtra(Intent.EXTRA_MIME_TYPES, types)
            types[0]
        } else "*/*"
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, allowedMultiple)
        addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    }
}

fun hasWriteSettingsPermission(context: Context): Boolean {
    return Settings.System.canWrite(context)
}

fun TextView.setColorText(color: Int) {
    this.setTextColor(ContextCompat.getColor(context, color))
}

fun TextView.setStyleText(@FontRes font: Int) {
    this.typeface = ResourcesCompat.getFont(context, font)
}

fun TextView.setTextColorGradient(colorGradient1: String, colorGradient2: String) {
    val paint = this.paint
    val width = paint.measureText(this.text.toString())
    val textShader: Shader = LinearGradient(
        0f, 0f, width, this.textSize, intArrayOf(
            Color.parseColor(colorGradient1),
            Color.parseColor(colorGradient2)
        ), null, Shader.TileMode.REPEAT
    )
    this.paint.shader = textShader
}

fun View.setBackGroundDrawable(drawableRes: Int) {
    this.background = ContextCompat.getDrawable(context, drawableRes)
}

fun showActivity(context: Context, activity: Class<*>, bundle: Bundle? = null) {
    val intent = Intent(context, activity)
    intent.putExtras(bundle ?: Bundle())
    context.startActivity(intent)
}

fun Class<*>.isMyServiceRunning(context: Context): Boolean {
    val manager = context.getSystemService(AppCompatActivity.ACTIVITY_SERVICE) as ActivityManager
    for (service in manager.getRunningServices(Int.MAX_VALUE)) {
        if (this.name == service.service.className) {
            return true
        }
    }
    return false
}

fun View.hide() {
    try {
        this.run {
            this.visibility = View.GONE
        }
    } catch (e: java.lang.Exception) {
        this.run {
            this.visibility = View.GONE
        }
    }
}

fun View.show() {
    try {
        this.run {
            this.visibility = View.VISIBLE
        }
    } catch (e: java.lang.Exception) {
        this.run {
            this.visibility = View.GONE
        }
    }
}

fun View.invisible() {
    try {
        this.run {
            this.visibility = View.INVISIBLE
        }
    } catch (e: java.lang.Exception) {
        this.run {
            this.visibility = View.GONE
        }
    }
}

fun <T : View> T.onClickDelay(block: T.() -> Unit) {

    onClick(200, block)
}

private var lastClick = 0L
fun <T : View> T.onClick(delayBetweenClick: Long = 0, block: T.() -> Unit) {
    setOnClickListener {
        when {
            delayBetweenClick <= 0 -> {
                block()
            }

            System.currentTimeMillis() - lastClick > delayBetweenClick -> {
                lastClick = System.currentTimeMillis()
                block()
            }

            else -> {

            }
        }
    }
}


fun View.hideKeyboard() {
    val inputMethodManager =
        context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(this.windowToken, 0)
}

fun Activity.showKeyboard(editText: View) {
    val imm = this.getSystemService(Activity.INPUT_METHOD_SERVICE) as? InputMethodManager
    imm?.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
}

fun hasNetworkAvailable(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val nw = connectivityManager.activeNetwork ?: return false
    val actNw = connectivityManager.getNetworkCapabilities(nw) ?: return false
    return when {
        actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
        actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
        actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
        actNw.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> true
        else -> false
    }
}

fun setAsRingtoneOrNotification(context: Context, k: File, type: Int) {
    val values = ContentValues()
    values.put(MediaStore.MediaColumns.TITLE, k.name)
    values.put(MediaStore.MediaColumns.MIME_TYPE, getMIMEType(k.absolutePath))
    values.put(MediaStore.Audio.Media.IS_RINGTONE, true)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val newUri: Uri? = context.contentResolver
            .insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
        try {
            if (newUri != null) {
                context.contentResolver.openOutputStream(newUri).use { os ->

                    val size = k.length().toInt()
                    val bytes = ByteArray(size)
                    try {
                        val buf =
                            BufferedInputStream(FileInputStream(k))
                        buf.read(bytes, 0, bytes.size)
                        buf.close()
                        os?.write(bytes)
                        os?.close()
                        os?.flush()
                    } catch (e: IOException) {
                        Log.d("ntt", "" + e.printStackTrace())
                    }

                }
            }
        } catch (ignored: Exception) {
            Log.d("ntt", "ignored" + ignored.printStackTrace())
        }
        RingtoneManager.setActualDefaultRingtoneUri(
            context, type,
            newUri
        )
    } else {
        values.put(MediaStore.MediaColumns.DATA, k.absolutePath)
        val uri = MediaStore.Audio.Media.getContentUriForPath(
            k
                .absolutePath
        )
        if (uri != null) {
            context.contentResolver.delete(
                uri,
                MediaStore.MediaColumns.DATA + "=\"" + k.absolutePath + "\"",
                null
            )
        }
        val newUri: Uri? = uri?.let { context.contentResolver.insert(it, values) }
        RingtoneManager.setActualDefaultRingtoneUri(
            context, type,
            newUri
        )
        MediaStore.Audio.Media.getContentUriForPath(
            k
                .absolutePath
        )?.let {
            context.contentResolver
                .insert(
                    it, values
                )
        }

    }
}

fun getRoundedCornerBitmap(bitmap: Bitmap, cornerRadius: Int): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

    val canvas = Canvas(output)
    val paint = Paint()
    val rect = Rect(0, 0, width, height)
    val rectF = RectF(rect)

    paint.isAntiAlias = true
    canvas.drawARGB(0, 0, 0, 0)
    canvas.drawRoundRect(rectF, cornerRadius.toFloat(), cornerRadius.toFloat(), paint)

    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    canvas.drawBitmap(bitmap, rect, rect, paint)

    return output
}

fun getRoundedCornerBitmap2(bitmap: Bitmap, cornerRadius: Float): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

    val canvas = Canvas(output)
    val paint = Paint()
    paint.isAntiAlias = true

    val path = Path()
    path.moveTo(0f, cornerRadius)
    path.lineTo(0f, height - cornerRadius)
    path.quadTo(0f, height.toFloat(), cornerRadius, height.toFloat())
    path.lineTo(width.toFloat(), height.toFloat())
    path.lineTo(width.toFloat(), 0f)
    path.lineTo(cornerRadius, 0f)
    path.quadTo(0f, 0f, 0f, cornerRadius)

    canvas.drawPath(path, paint)

    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    canvas.drawBitmap(bitmap, 0f, 0f, paint)

    return output
}


fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        BitmapFactory.decodeStream(inputStream)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun getSongFileUri(songId: Long): Uri {
    return ContentUris.withAppendedId(
        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
        songId
    )
}

private fun getMIMEType(url: String?): String? {
    var mType: String? = null
    val mExtension = MimeTypeMap.getFileExtensionFromUrl(url)
    if (mExtension != null) {
        mType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(mExtension)
    }
    return mType
}

fun AppCompatActivity.iS10Band(): Boolean {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
}

fun AppCompatActivity.volatility(): Int {
    return if (iS10Band()) 15 else 1500
}

const val DEFAULT_DEBOUNCE_INTERVAL = 350L
const val BOOLEAN_DEFAULT = false
const val INT_DEFAULT = 0
const val LONG_DEFAULT = 0L
const val DOUBLE_DEFAULT = 0.0
const val FLOAT_DEFAULT = 0f
const val STRING_DEFAULT = ""

abstract class DebouncedOnClickListener(
    private val delayBetweenClicks: Long = DEFAULT_DEBOUNCE_INTERVAL
) : View.OnClickListener {
    private var lastClickTimestamp = -1L

    abstract fun onDebouncedClick(v: View)

    override fun onClick(v: View) {
        val now = currentTimeMillis()
        if (lastClickTimestamp == -1L || now >= (lastClickTimestamp + delayBetweenClicks)) {
            onDebouncedClick(v)
        }
        lastClickTimestamp = now
    }
}

private var lastClickTimestampGlobal = -1L

abstract class GlobalDebouncedOnClickListener(
    private val delayBetweenClicks: Long = DEFAULT_DEBOUNCE_INTERVAL
) : View.OnClickListener {

    abstract fun onDebouncedClick(v: View)

    override fun onClick(v: View) {
        val now = currentTimeMillis()
        if (lastClickTimestampGlobal == -1L || now >= (lastClickTimestampGlobal + delayBetweenClicks)) {
            onDebouncedClick(v)
        }
        lastClickTimestampGlobal = now
    }
}


fun View.setOnSafeClick(
    delayBetweenClicks: Long = DEFAULT_DEBOUNCE_INTERVAL,
    click: (view: View) -> Unit
) {
    setOnClickListener(object : DebouncedOnClickListener(delayBetweenClicks) {
        override fun onDebouncedClick(v: View) = click(v)
    })
}

fun View.setOnSafeGlobalClick(
    delayBetweenClicks: Long = DEFAULT_DEBOUNCE_INTERVAL,
    click: (view: View) -> Unit
) {
    setOnClickListener(object : GlobalDebouncedOnClickListener(delayBetweenClicks) {
        override fun onDebouncedClick(v: View) = click(v)
    })
}

fun View.setOnScaleClick(action: (() -> Unit)) {
    setOnSafeClick {
        scaleAnimation()
        action()
    }
}

fun View.scaleAnimation() {
    animate()
        .scaleX(1.3f)
        .scaleY(1.3f)
        .setDuration(150)
        .setInterpolator(DecelerateInterpolator())
        .withEndAction {
            ViewCompat.animate(this)
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(50).interpolator = AccelerateInterpolator()
        }
}


fun View.enable() {
    isEnabled = true
}

fun View.disable() {
    isEnabled = false
}

fun View.hideKeyBoard() {
    val imm = context.applicationContext.getSystemService(
        Context.INPUT_METHOD_SERVICE
    ) as? InputMethodManager
    imm?.hideSoftInputFromWindow(windowToken, 0)
}

fun View.showKeyBoard() {
    val imm = context.applicationContext.getSystemService(
        Context.INPUT_METHOD_SERVICE
    ) as? InputMethodManager
    imm?.showSoftInput(this, 0)
}

fun getAppString(
    @StringRes stringId: Int,
    context: Context? = getApplication()
): String {
    return context?.getString(stringId) ?: ""
}

fun getAppString(
    @StringRes stringId: Int,
    context: Context? = getApplication(),
    vararg params: Any,
): String {
    return context?.getString(stringId, *params) ?: ""
}

fun getAppFont(
    @FontRes fontId: Int,
    context: Context? = getApplication()
): Typeface? {
    return context?.let {
        ResourcesCompat.getFont(it, fontId)
    }
}

fun getAppDrawable(
    @DrawableRes drawableId: Int,
    context: Context? = getApplication()
): Drawable? {
    return context?.let {
        ContextCompat.getDrawable(it, drawableId)
    }
}

fun getAppDimensionPixel(
    @DimenRes dimenId: Int,
    context: Context? = getApplication()
): Int {
    return context?.resources?.getDimensionPixelSize(dimenId) ?: -1
}

fun getAppDimension(
    @DimenRes dimenId: Int,
    context: Context? = getApplication()
): Float {
    return context?.resources?.getDimension(dimenId) ?: -1f
}

fun getAppColor(
    @ColorRes colorRes: Int,
    context: Context? = getApplication()
): Int {
    return context?.let {
        ContextCompat.getColor(it, colorRes)
    } ?: Color.TRANSPARENT
}

fun getSelfIpAddress(): String {
    var selfIp = ""
    try {
        val enumNetworkInterfaces = NetworkInterface
            .getNetworkInterfaces()
        while (enumNetworkInterfaces.hasMoreElements()) {
            val networkInterface = enumNetworkInterfaces
                .nextElement()
            val enumInetAddress = networkInterface
                .inetAddresses
            while (enumInetAddress.hasMoreElements()) {
                val inetAddress = enumInetAddress
                    .nextElement()

                if (inetAddress.isSiteLocalAddress) {
                    selfIp = inetAddress.hostAddress.toString()
                }
            }
        }
    } catch (e: SocketException) {
        e.printStackTrace()
        Log.e("GET_IP", "IP NOT FOUND")
    }
    return selfIp
}

inline fun <reified T : Parcelable> Bundle.putParcelableList(key: String, list: List<T>) {
    this.putParcelableArray(key, list.toTypedArray())
}

fun <T : Parcelable> Bundle.getParcelableList(key: String, clazz: Class<T>): List<T> {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelableArrayList(key, clazz)?.toList().orEmpty()
    } else {
        this.getParcelableArrayList<T>(key)?.toList().orEmpty()
    }
}

fun <T : Parcelable> Bundle.getParcelableX(key: String, clazz: Class<T>): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelable(key, clazz)
    } else {
        @Suppress("DEPRECATION")
        getParcelable(key)
    }
}

fun <T : Parcelable> Intent.getParcelableExtraX(key: String, clazz: Class<T>): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelableExtra(key, clazz)
    } else {
        @Suppress("DEPRECATION")
        getParcelableExtra(key)
    }
}


fun AppCompatActivity.setFullScreen(viewRoot: View) {
    val windowInsetsController: WindowInsetsControllerCompat? =
        if (Build.VERSION.SDK_INT >= 30) {
            ViewCompat.getWindowInsetsController(window.decorView)
        } else WindowInsetsControllerCompat(window, viewRoot)

    if (windowInsetsController == null) {
        return
    }
    windowInsetsController.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())

    window.decorView.setOnSystemUiVisibilityChangeListener { i: Int ->
        if (i == 0) {
            Handler().postDelayed({
                val windowInsetsController1: WindowInsetsControllerCompat? =
                    if (Build.VERSION.SDK_INT >= 30) {
                        ViewCompat.getWindowInsetsController(window.decorView)
                    } else {
                        WindowInsetsControllerCompat(window, viewRoot)
                    }
                Objects.requireNonNull(windowInsetsController1)
                    ?.hide(WindowInsetsCompat.Type.navigationBars())
            }, 3000)
        }
    }

    // hide bottom nav system
    val decorView = window.decorView
    val uiOptions =
        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    decorView.systemUiVisibility = uiOptions

    // caculator padding top status bar
    ViewCompat.setOnApplyWindowInsetsListener(viewRoot) { v, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
        insets
    }
}





