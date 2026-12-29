package com.sql.morsecode

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private val textToMorseMap = mapOf(
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
        'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
        'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
        'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
        'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
        'Z' to "--..", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
        '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.",
        '0' to "-----", ' ' to "/"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_morse)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etInput = findViewById<EditText>(R.id.etInput)
        val tvOutput = findViewById<TextView>(R.id.tvOutput)
        val btnToMorse = findViewById<Button>(R.id.btnToMorse)
        val btnPlayAudio = findViewById<Button>(R.id.btnPlayAudio)
        val btnSos = findViewById<Button>(R.id.btnSos)
        val btnSendSms = findViewById<Button>(R.id.btnSendSms)
        val switchStealth = findViewById<Switch>(R.id.switchStealth)
        val signalIndicator = findViewById<View>(R.id.signalIndicator)

        // Quick SOS Preset
        btnSos.setOnClickListener {
            etInput.setText("SOS")
            Toast.makeText(this, "Loaded SOS Emergency Preset", Toast.LENGTH_SHORT).show()
        }

        // GPS SMS Emergency Dispatcher
        btnSendSms.setOnClickListener {
            // Simulated precise coordinates (Chennai center / your current test area)
            val latitude = 13.0827
            val longitude = 80.2707
            val mapsLink = "https://maps.google.com/?q=$latitude,$longitude"
            val emergencyMsg = "EMERGENCY! I need immediate assistance. My current GPS location is: $mapsLink"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("smsto:")
                putExtra("sms_body", emergencyMsg)
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "SMS app not found", Toast.LENGTH_SHORT).show()
            }
        }

        // Text to Morse Translation
        btnToMorse.setOnClickListener {
            val input = etInput.text.toString().uppercase()
            if (input.isEmpty()) {
                Toast.makeText(this, "Type something first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val result = StringBuilder()
            for (char in input) {
                result.append(textToMorseMap[char] ?: char)
                result.append(" ")
            }
            tvOutput.text = result.toString().trim()
        }

        // Transmit Signal (Tri-modal: Audio, Light, Haptic with Stealth Switch)
        btnPlayAudio.setOnClickListener {
            val text = etInput.text.toString().uppercase()
            val isStealthActive = switchStealth.isChecked

            if (text.isEmpty()) {
                Toast.makeText(this, "Type something first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val modeMsg = if (isStealthActive) "Executing Stealth Haptic Mode..." else "Transmitting Multi-Sensory Signal..."
            Toast.makeText(this, modeMsg, Toast.LENGTH_SHORT).show()

            thread {
                val toneGen = if (!isStealthActive) ToneGenerator(AudioManager.STREAM_MUSIC, 100) else null
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                val cameraManager = if (!isStealthActive) getSystemService(Context.CAMERA_SERVICE) as CameraManager else null
                val cameraId = try { cameraManager?.cameraIdList?.firstOrNull() } catch (e: Exception) { null }

                for (char in text) {
                    val morseCode = textToMorseMap[char]
                    if (morseCode != null) {
                        for (symbol in morseCode) {
                            runOnUiThread { signalIndicator.setBackgroundColor(android.graphics.Color.RED) }

                            when (symbol) {
                                '.' -> {
                                    toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
                                    vibrator.vibrate(VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE))
                                    if (!isStealthActive) {
                                        try { cameraId?.let { cameraManager?.setTorchMode(it, true) } } catch (_: Exception) {}
                                    }
                                    Thread.sleep(150)
                                    if (!isStealthActive) {
                                        try { cameraId?.let { cameraManager?.setTorchMode(it, false) } } catch (_: Exception) {}
                                    }
                                    Thread.sleep(200)
                                }
                                '-' -> {
                                    toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 450)
                                    vibrator.vibrate(VibrationEffect.createOneShot(450, VibrationEffect.DEFAULT_AMPLITUDE))
                                    if (!isStealthActive) {
                                        try { cameraId?.let { cameraManager?.setTorchMode(it, true) } } catch (_: Exception) {}
                                    }
                                    Thread.sleep(450)
                                    if (!isStealthActive) {
                                        try { cameraId?.let { cameraManager?.setTorchMode(it, false) } } catch (_: Exception) {}
                                    }
                                    Thread.sleep(500)
                                }
                                '/' -> {
                                    Thread.sleep(700)
                                }
                            }
                            runOnUiThread { signalIndicator.setBackgroundColor(android.graphics.Color.GRAY) }
                        }
                        Thread.sleep(300)
                    }
                }
                toneGen?.release()
            }
        }
    }
}
