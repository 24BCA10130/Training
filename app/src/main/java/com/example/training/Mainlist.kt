package com.example.training

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class Mainlist : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mainlist)

        val viewData = findViewById<Button>(R.id.view_data)
        val updateBtn = findViewById<Button>(R.id.update)
        val deleteBtn = findViewById<Button>(R.id.delete)

        val dbHelper = DBHelper(this)


        viewData.setOnClickListener {

            val cursor = dbHelper.getData()

            if (cursor.count == 0) {
                AlertDialog.Builder(this)
                    .setTitle("Data")
                    .setMessage("No Data Found")
                    .setPositiveButton("OK", null)
                    .show()
            } else {

                val buffer = StringBuilder()

                while (cursor.moveToNext()) {
                    buffer.append("Username: ${cursor.getString(0)}\n")
                    buffer.append("Email: ${cursor.getString(1)}\n")
                    buffer.append("Password: ${cursor.getString(2)}\n\n")
                }

                AlertDialog.Builder(this)
                    .setTitle("Registered Users")
                    .setMessage(buffer.toString())
                    .setPositiveButton("OK", null)
                    .show()
            }

            cursor.close()
        }


        updateBtn.setOnClickListener {

            val layout = LinearLayout(this)
            layout.orientation = LinearLayout.VERTICAL

            val usernameEt = EditText(this)
            usernameEt.hint = "Enter Username"

            val emailEt = EditText(this)
            emailEt.hint = "Enter New Email"

            val passwordEt = EditText(this)
            passwordEt.hint = "Enter New Password"

            layout.addView(usernameEt)
            layout.addView(emailEt)
            layout.addView(passwordEt)

            AlertDialog.Builder(this)
                .setTitle("Update User")
                .setView(layout)
                .setPositiveButton("Update") { _, _ ->

                    val username = usernameEt.text.toString().trim()
                    val email = emailEt.text.toString().trim()
                    val password = passwordEt.text.toString().trim()

                    val isUpdatedSQLite = dbHelper.updateData(username, email, password)

                    val database = FirebaseDatabase.getInstance()
                    val reference = database.getReference("Users")

                    val userMap = hashMapOf<String, Any>(
                        "username" to username,
                        "email" to email,
                        "password" to password
                    )

                    reference.child(username).setValue(userMap)
                        .addOnSuccessListener {

                            if (isUpdatedSQLite) {
                                AlertDialog.Builder(this)
                                    .setTitle("Success")
                                    .setMessage("Updated in SQLite + Firebase")
                                    .setPositiveButton("OK", null)
                                    .show()
                            } else {
                                AlertDialog.Builder(this)
                                    .setTitle("Error")
                                    .setMessage("SQLite Update Failed (User Not Found)")
                                    .setPositiveButton("OK", null)
                                    .show()
                            }
                        }
                        .addOnFailureListener {

                            AlertDialog.Builder(this)
                                .setTitle("Error")
                                .setMessage("Firebase Update Failed")
                                .setPositiveButton("OK", null)
                                .show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }


        deleteBtn.setOnClickListener {

            val usernameEt = EditText(this)
            usernameEt.hint = "Enter Username to Delete"

            AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setView(usernameEt)
                .setPositiveButton("Delete") { _, _ ->

                    val username = usernameEt.text.toString().trim()

                    // 1️⃣ DELETE FROM SQLITE
                    val isDeletedSQLite = dbHelper.deleteData(username)

                    // 2️⃣ DELETE FROM FIREBASE
                    val database = FirebaseDatabase.getInstance()
                    val reference = database.getReference("Users")

                    reference.child(username).removeValue()
                        .addOnSuccessListener {

                            if (isDeletedSQLite) {
                                AlertDialog.Builder(this)
                                    .setTitle("Success")
                                    .setMessage("Deleted from SQLite + Firebase")
                                    .setPositiveButton("OK", null)
                                    .show()
                            } else {
                                AlertDialog.Builder(this)
                                    .setTitle("Error")
                                    .setMessage("SQLite Delete Failed (User Not Found)")
                                    .setPositiveButton("OK", null)
                                    .show()
                            }
                        }
                        .addOnFailureListener {

                            AlertDialog.Builder(this)
                                .setTitle("Error")
                                .setMessage("Firebase Delete Failed")
                                .setPositiveButton("OK", null)
                                .show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
