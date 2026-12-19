package com.alpesh.appledacbridge

import android.app.Activity
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioMixerAttributes
import android.media.AudioAttributes
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {
    private lateinit var audioManager: AudioManager
    private lateinit var content: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var deviceText: TextView
    private lateinit var formatsText: TextView
    private lateinit var bitPerfectText: TextView
    private lateinit var actionButton: Button
    private var selectedDevice: AudioDeviceInfo? = null
    private var selectedMixer: AudioMixerAttributes? = null
    private var bitPerfectEnabled = false

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) = refresh()
        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) = refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        buildUi()
        if (Build.VERSION.SDK_INT >= 23) audioManager.registerAudioDeviceCallback(deviceCallback, null)
        refresh()
    }

    override fun onResume() { super.onResume(); refresh() }

    override fun onDestroy() {
        if (Build.VERSION.SDK_INT >= 23) audioManager.unregisterAudioDeviceCallback(deviceCallback)
        super.onDestroy()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(Color.rgb(11, 13, 18))
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)

        root.addView(text("APPLE DAC BRIDGE", 12, Color.rgb(167, 139, 250), true))
        root.addView(text("Your USB audio dashboard", 27, Color.WHITE, true).apply {
            setPadding(0, dp(8), 0, dp(5))
        })
        root.addView(text("OPPO Reno 13  ·  ColorOS 16  ·  TRN Black Pearl", 13, 0xFF9CA3AF.toInt(), false))
        root.addView(space(20))

        statusText = text("Checking USB audio…", 17, Color.WHITE, true)
        deviceText = text("Connect your TRN Black Pearl using USB-C.", 14, 0xFFB8BEC9.toInt(), false)
        formatsText = text("Supported formats will appear here.", 14, 0xFFB8BEC9.toInt(), false)
        bitPerfectText = text("Bit-perfect mode: not checked", 15, 0xFFFFD166.toInt(), true)

        root.addView(card("CONNECTION", statusText, deviceText))
        root.addView(space(12))
        root.addView(card("DAC CAPABILITIES", formatsText))
        root.addView(space(12))
        root.addView(card("ANDROID MIXER", bitPerfectText,
            text("This setting applies only to audio played by this app's own UID. It cannot change Apple Music's audio path.", 12, 0xFF9CA3AF.toInt(), false)))
        root.addView(space(16))

        actionButton = Button(this).apply {
            text = "Enable bit-perfect for this app"
            isAllCaps = false
            setOnClickListener { configureBitPerfect() }
        }
        root.addView(actionButton, LinearLayout.LayoutParams(-1, dp(52)))
        root.addView(space(8))
        val refresh = Button(this).apply {
            text = "Refresh DAC status"
            isAllCaps = false
            setOnClickListener { refresh() }
        }
        root.addView(refresh, LinearLayout.LayoutParams(-1, dp(48)))
        root.addView(space(18))
        root.addView(text("IMPORTANT", 12, 0xFFA78BFA.toInt(), true))
        root.addView(text("Apple Music does not expose its playback stream to this app. This companion can inspect your USB DAC and request Android's bit-perfect mixer mode for its own playback, but it cannot force Apple Music to use that mode. A successful request is not proof that Apple Music is bit-perfect.", 13, 0xFF9CA3AF.toInt(), false))
        root.addView(space(14))
        root.addView(text("No root • No account access • No network connection", 11, 0xFF6B7280.toInt(), false))
    }

    private fun refresh() {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val usb = outputs.firstOrNull { it.type == AudioDeviceInfo.TYPE_USB_DEVICE || it.type == AudioDeviceInfo.TYPE_USB_HEADSET }
        selectedDevice = usb
        selectedMixer = null
        bitPerfectEnabled = false

        if (usb == null) {
            statusText.text = "●  No USB DAC detected"
            statusText.setTextColor(0xFFFFD166.toInt())
            deviceText.text = "Connect the TRN Black Pearl, then tap Refresh DAC status."
            formatsText.text = "No USB audio output currently exposed by Android."
            bitPerfectText.text = if (Build.VERSION.SDK_INT >= 34) "Bit-perfect mode: waiting for USB DAC" else "Bit-perfect mixer API requires Android 14+"
            actionButton.isEnabled = false
            actionButton.text = "Connect a USB DAC first"
            return
        }

        statusText.text = "●  USB audio output detected"
        statusText.setTextColor(0xFF7EE0A3.toInt())
        deviceText.text = "${usb.productName ?: usb.productName ?: "USB audio device"}\n${if (usb.isSink) "Playback output" else "Audio device"}  ·  Device ID ${usb.id}"
        val rates = usb.sampleRates?.takeIf { it.isNotEmpty() }?.joinToString(" / ") { "${it / 1000.0} kHz" } ?: "Not reported by Android"
        val encodings = usb.encodings?.takeIf { it.isNotEmpty() }?.joinToString { encodingName(it) } ?: "Not reported by Android"
        val channels = usb.channelCounts?.takeIf { it.isNotEmpty() }?.joinToString() ?: "Not reported"
        formatsText.text = "Sample rates: $rates\nEncodings: $encodings\nChannel counts: $channels"

        if (Build.VERSION.SDK_INT >= 34) {
            try {
                val supported = audioManager.getSupportedMixerAttributes(usb)
                selectedMixer = supported.firstOrNull { it.mixerBehavior == AudioMixerAttributes.MIXER_BEHAVIOR_BIT_PERFECT }
                val bp = selectedMixer
                bitPerfectText.text = if (bp != null) {
                    val f = bp.format
                    "●  Bit-perfect mode is offered by Android\n${f.sampleRate} Hz · ${encodingName(f.encoding)} · ${if (f.channelCount == 2) "Stereo" else "${f.channelCount} channels"}"
                } else {
                    "Bit-perfect mode: not offered for this USB device by the current Android audio driver."
                }
                bitPerfectText.setTextColor(if (bp != null) 0xFF7EE0A3.toInt() else 0xFFFFD166.toInt())
                actionButton.isEnabled = bp != null
                actionButton.text = if (bp != null) "Enable bit-perfect for this app" else "Bit-perfect unavailable"
            } catch (e: Exception) {
                bitPerfectText.text = "Could not query mixer support: ${e.javaClass.simpleName}"
                actionButton.isEnabled = false
            }
        } else {
            bitPerfectText.text = "Android 14 (API 34) or newer is required for the public bit-perfect mixer API."
            actionButton.isEnabled = false
        }
    }

    private fun configureBitPerfect() {
        val device = selectedDevice ?: return
        val mixer = selectedMixer ?: return
        if (Build.VERSION.SDK_INT < 34) return
        try {
            val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build()
            val ok = audioManager.setPreferredMixerAttributes(attrs, device, mixer)
            bitPerfectEnabled = ok
            bitPerfectText.text = if (ok) {
                "●  Android accepted bit-perfect mixer preference for Apple DAC Bridge.\n${mixer.format.sampleRate} Hz · ${encodingName(mixer.format.encoding)}\nThis does not affect Apple Music."
            } else {
                "Android rejected the bit-perfect mixer preference. The device/driver may not support it."
            }
            bitPerfectText.setTextColor(if (ok) 0xFF7EE0A3.toInt() else 0xFFFFD166.toInt())
            actionButton.text = if (ok) "Bit-perfect preference enabled" else "Try again"
        } catch (e: SecurityException) {
            bitPerfectText.text = "Permission denied: ${e.message ?: "MODIFY_AUDIO_SETTINGS"}"
        } catch (e: Exception) {
            bitPerfectText.text = "Could not enable mode: ${e.javaClass.simpleName}"
        }
    }

    private fun encodingName(value: Int): String = when (value) {
        AudioFormat.ENCODING_PCM_8BIT -> "PCM 8-bit"
        AudioFormat.ENCODING_PCM_16BIT -> "PCM 16-bit"
        AudioFormat.ENCODING_PCM_24BIT_PACKED -> "PCM 24-bit packed"
        AudioFormat.ENCODING_PCM_32BIT -> "PCM 32-bit"
        AudioFormat.ENCODING_PCM_FLOAT -> "PCM float"
        AudioFormat.ENCODING_DEFAULT -> "Default PCM"
        else -> "Encoding $value"
    }

    private fun card(title: String, vararg views: View): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = GradientDrawable().apply {
                setColor(0xFF171B25.toInt())
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), 0xFF292F3D.toInt())
            }
        }
        box.addView(text(title, 11, 0xFFA78BFA.toInt(), true))
        box.addView(space(10))
        views.forEachIndexed { index, view ->
            box.addView(view)
            if (index != views.lastIndex) box.addView(space(7))
        }
        return box
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.START
        setLineSpacing(dp(3).toFloat(), 1f)
    }
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
