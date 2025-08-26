package com.example.myviewplaygroundapp

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myviewplaygroundapp.views.AnnotationImageOverlayView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val clearAllButton = findViewById<Button>(R.id.clear_all_btn)
        val annotationCanvas = findViewById<AnnotationImageOverlayView>(R.id.annotation_overlay_view)
        clearAllButton?.setOnClickListener {
            annotationCanvas?.reset()
        }
    }
}