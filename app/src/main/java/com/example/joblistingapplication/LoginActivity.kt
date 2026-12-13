package com.example.joblistingapplication

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etEmail = findViewById<EditText>(R.id.etLoginEmail)
        val etPassword = findViewById<EditText>(R.id.etLoginPassword)
        val btnSubmit = findViewById<Button>(R.id.btnLoginSubmit)
        val btnGoogle = findViewById<Button>(R.id.btnGoogle)
        val tvForgot = findViewById<TextView>(R.id.tvForgotPassword)
        val tvGoToSignUp = findViewById<TextView>(R.id.tvGoToSignUp)
        val btnToggle = findViewById<ImageButton>(R.id.btnLoginTogglePassword)

        //show or hide the password (eye icon)
        var passwordVisible = false
        btnToggle.setOnClickListener {
            passwordVisible = !passwordVisible
            etPassword.transformationMethod = if (passwordVisible) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
        }

        //start authentication
        val auth = FirebaseAuth.getInstance()

        //go to create account page
        tvGoToSignUp.setOnClickListener {
            val intent = Intent(this, CreateAccountActivity::class.java)
            startActivity(intent)
        }

        //go to reset password page
        tvForgot.setOnClickListener {
            val intent = Intent(this, ResetPasswordActivity::class.java)
            startActivity(intent)
        }

        btnSubmit.setOnClickListener {
            //user input
            val emailsi = etEmail.text.toString().trim()
            val passwordsi = etPassword.text.toString()

            auth.signInWithEmailAndPassword(emailsi, passwordsi)
                .addOnSuccessListener {

                    //pop up notification
                    Toast.makeText(this, "Log in Successfully",
                        Toast.LENGTH_SHORT).show()

                    //transfer to jobs feed
                    val intent = Intent(this, JobsFeedActivity::class.java)
                    startActivity(intent)
                    finish()
                }.addOnFailureListener {
                    //wrong email or password
                    Toast.makeText(this, "Login failed: " + it.message, Toast.LENGTH_SHORT).show()
                }
        }

        //google sign in
        btnGoogle.setOnClickListener {
            signInWithGoogle()
        }
    }

    private fun signInWithGoogle() {
        val button = findViewById<Button>(R.id.btnGoogle)
        button.isEnabled = false
        lifecycleScope.launch {
            try {
                val option = GetSignInWithGoogleOption.Builder(
                    getString(R.string.default_web_client_id)
                ).build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(option).build()
                val result = CredentialManager.create(this@LoginActivity)
                    .getCredential(this@LoginActivity, request)
                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential
                        .TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential
                        .createFrom(credential.data).idToken
                    val firebaseCredential = GoogleAuthProvider
                        .getCredential(token, null)
                    FirebaseAuth.getInstance()
                        .signInWithCredential(firebaseCredential)
                        .addOnSuccessListener { saveGoogleUser() }
                        .addOnFailureListener {
                            button.isEnabled = true
                            Toast.makeText(this@LoginActivity, it.message,
                                Toast.LENGTH_LONG).show()
                        }
                } else {
                    button.isEnabled = true
                    Toast.makeText(this@LoginActivity, "Invalid credential",
                        Toast.LENGTH_SHORT).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                button.isEnabled = true
                Toast.makeText(this@LoginActivity, e.message ?: "Sign-in cancelled",
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun saveGoogleUser() {
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser ?: return
        val conn = FirebaseFirestore.getInstance()
        val ref = conn.collection("tbl_users").document(user.uid)
        conn.runTransaction { transaction ->
            val existing = transaction.get(ref)
            if (!existing.exists()) {
                transaction.set(ref, mapOf(
                    "user_id" to user.uid,
                    "name" to (user.displayName ?: "User"),
                    "email" to (user.email ?: ""),
                    "skills" to listOf(""),
                    "bio" to ""
                ))
            }
        }.addOnSuccessListener {
            startActivity(Intent(this, JobsFeedActivity::class.java))
            finish()
        }.addOnFailureListener {
            auth.signOut()
            findViewById<Button>(R.id.btnGoogle).isEnabled = true
            Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
        }
    }
}