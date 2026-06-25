package com.example.training

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val dbHelper = DBHelper(this)

        val name = findViewById<EditText>(R.id.editTextText)
        val email = findViewById<EditText>(R.id.editTextTextEmailAddress)
        val password = findViewById<EditText>(R.id.editTextNumberPassword)

        val login = findViewById<Button>(R.id.login)
        val loginPage = findViewById<Button>(R.id.login_page)

        login.setOnClickListener {

            val username = name.text.toString().trim()
            val userEmail = email.text.toString().trim()
            val userPassword = password.text.toString().trim()

            if (username.isEmpty() || userEmail.isEmpty() || userPassword.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                // Save to SQLite
                val sqlResult = dbHelper.insertData(
                    username,
                    userEmail,
                    userPassword
                )

                // Save to Firebase
                val database = FirebaseDatabase.getInstance()
                val usersRef = database.getReference("Users")

                val userId = usersRef.push().key!!

                val userData = hashMapOf(
                    "name" to username,
                    "email" to userEmail,
                    "password" to userPassword
                )

                usersRef.child(userId).setValue(userData)
                    .addOnSuccessListener {

                        if (sqlResult) {
                            Toast.makeText(
                                this,
                                "Registration successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                this,
                                "Firebase Saved, SQLite Failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        name.text.clear()
                        email.text.clear()
                        password.text.clear()
                    }
                    .addOnFailureListener { e ->

                        Toast.makeText(
                            this,
                            "Firebase Error: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
        }

        loginPage.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    MainActivity2::class.java
                )
            )
        }
    }
}