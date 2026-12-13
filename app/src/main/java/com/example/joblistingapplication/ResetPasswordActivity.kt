package com.example.joblistingapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class ResetPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_password)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etEmail = findViewById<EditText>(R.id.etResetEmail)
        val btnSend = findViewById<Button>(R.id.btnSendResetLink)
        val btnCancel = findViewById<Button>(R.id.btnResetCancel)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnResetBack)

        //start authentication
        val auth = FirebaseAuth.getInstance()

        //back to login
        btnBack.setOnClickListener { finish() }
        btnCancel.setOnClickListener { finish() }

        btnSend.setOnClickListener {
            //user input
            val email = etEmail.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
            } else {
                auth.sendPasswordResetEmail(email)
                    .addOnSuccessListener {
                        //pop up notification
                        Toast.makeText(this, "Reset link sent to your email", Toast.LENGTH_LONG).show()
                        finish()
                    }.addOnFailureListener {
                        Toast.makeText(this, "Failed: " + it.message, Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}