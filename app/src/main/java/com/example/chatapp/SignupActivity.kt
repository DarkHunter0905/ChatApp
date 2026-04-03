package com.example.chatapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSignup: Button
    private lateinit var tvLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        // Firebase init
        auth = FirebaseAuth.getInstance()

        // UI binding
        etName = findViewById(R.id.etNameSignup)
        etEmail = findViewById(R.id.etEmailSignup)
        etPassword = findViewById(R.id.etPasswordSignup)
        btnSignup = findViewById(R.id.btnSignup)
        tvLogin = findViewById(R.id.tvGoToLogin)

        btnSignup.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // DEBUG
            Toast.makeText(this, "Signup button clicked", Toast.LENGTH_SHORT).show()
            Log.d("DEBUG", "Signup clicked")

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            } else if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            } else {
                signupUser(name, email, password)
            }
        }

        tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun signupUser(name: String, email: String, password: String) {

        Log.d("DEBUG", "Calling Firebase signup...")

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val uid = auth.currentUser?.uid

                    if (uid == null) {
                        Toast.makeText(this, "UID error", Toast.LENGTH_SHORT).show()
                        return@addOnCompleteListener
                    }

                    val database = FirebaseDatabase.getInstance().reference

                    val userMap = HashMap<String, String>()
                    userMap["uid"] = uid
                    userMap["name"] = name
                    userMap["email"] = email
                    userMap["profileImage"] = "default"

                    database.child("Users").child(uid).setValue(userMap)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Signup Successful", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }
                        .addOnFailureListener { e ->
                            val errorMsg = e.message ?: "Database error"
                            Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                            Log.e("DB_ERROR", errorMsg)
                        }

                } else {
                    val errorMsg = task.exception?.message ?: "Unknown error"
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                    Log.e("SIGNUP_ERROR", errorMsg)
                }
            }
    }
}