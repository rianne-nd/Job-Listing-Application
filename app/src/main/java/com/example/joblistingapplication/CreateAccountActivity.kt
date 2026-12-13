package com.example.joblistingapplication

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CreateAccountActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_create_account)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etFullName = findViewById<EditText>(R.id.etSignUpFullName)
        val etEmail = findViewById<EditText>(R.id.etSignUpEmail)
        val etPassword = findViewById<EditText>(R.id.etSignUpPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etSignUpConfirmPassword)
        val btnSubmit = findViewById<Button>(R.id.btnCreateAccountSubmit)
        val tvGoToLogin = findViewById<TextView>(R.id.tvGoToLogin)
        val btnTogglePassword = findViewById<android.widget.ImageButton>(R.id.btnSignUpTogglePassword)
        val btnToggleConfirm = findViewById<android.widget.ImageButton>(R.id.btnSignUpToggleConfirmPassword)
        //back arrow (stale button fixed)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnSignUpBack)
        btnBack.setOnClickListener { finish() }

        //show or hide the passwords (eye icons)
        var passwordVisible = false
        btnTogglePassword.setOnClickListener {
            passwordVisible = !passwordVisible
            etPassword.transformationMethod = if (passwordVisible) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
        }
        var confirmVisible = false
        btnToggleConfirm.setOnClickListener {
            confirmVisible = !confirmVisible
            etConfirmPassword.transformationMethod = if (confirmVisible) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
        }

        //start authentication
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()

        //go to login page
        tvGoToLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        btnSubmit.setOnClickListener {
            //user input
            val name = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            //check the inputs
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener { result ->
                        //uid field from created account
                        val userid = result.user!!.uid

                        //firestore query - save the user profile (doc id = auth uid)
                        conn.collection("tbl_users").document(userid).set(
                            mapOf(
                                //field to value
                                "user_id" to userid,
                                "name" to name,
                                "email" to email,
                                "skills" to listOf(""),
                                "bio" to ""
                            )
                        ).addOnSuccessListener {
                            //pop up notification
                            Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show()

                            //logout
                            auth.signOut()

                            //redirect to login
                            val intent = Intent(this, LoginActivity::class.java)
                            startActivity(intent)
                        }.addOnFailureListener {
                            Toast.makeText(this, "Failed to save profile: " + it.message, Toast.LENGTH_SHORT).show()
                        }
                    }.addOnFailureListener {
                        //email already used or invalid password
                        Toast.makeText(this, "Sign up failed: " + it.message, Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}