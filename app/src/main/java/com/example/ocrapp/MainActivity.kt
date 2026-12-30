package com.example.ocrapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import android.widget.Button
import android.widget.TextView
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : AppCompatActivity() {

    private lateinit var resultText: TextView
    private val recognizer = TextRecognition.getClient(
        ChineseTextRecognizerOptions.Builder().build()
    )

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { runOcr(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        resultText = findViewById(R.id.resultText)
        val btnPick = findViewById<Button>(R.id.btnPick)

        btnPick.setOnClickListener {
            pickImage.launch("image/*")
        }
    }

    private fun runOcr(uri: Uri) {
        val image = InputImage.fromFilePath(this, uri)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                resultText.text = visionText.text
            }
            .addOnFailureListener { e ->
                resultText.text = "识别失败：${e.message}"
            }
    }
}
