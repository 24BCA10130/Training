package com.example.training

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity2 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        val username = findViewById<EditText>(R.id.user)
        val password = findViewById<EditText>(R.id.pass)
        val loginButton = findViewById<Button>(R.id.loginButton)


        loginButton.setOnClickListener {

            val user = username.text.toString().trim()
            val pass = password.text.toString().trim()

            if (user.isEmpty() || pass.isEmpty()) {

                Toast.makeText(
                    this,
                    "Enter Username and Password",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val dbHelper = DBHelper(this)
                val dbPassword = dbHelper.getPassword(user)

                if (dbPassword == null) {

                    Toast.makeText(
                        this,
                        "Username Not Found",
                        Toast.LENGTH_SHORT
                    ).show()

                } else if (dbPassword == pass) {

                    Toast.makeText(
                        this,
                        "Login Successful",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(this, Mainlist::class.java)
                    )
                    finish()

                } else {

                    Toast.makeText(
                        this,
                        "Incorrect Password",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }


    }
}