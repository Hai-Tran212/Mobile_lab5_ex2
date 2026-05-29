package com.example.exe2

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * TODO: This file was causing a Redeclaration error with MainActivity.java.
 * If you want to use this Kotlin version, delete MainActivity.java and rename this class back to MainActivity.
 * Otherwise, you can safely delete this file.
 */
class MainActivityKotlin : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}
