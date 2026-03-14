package com.mountrich.whatsapp_clone

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.mountrich.whatsapp_clone.Model.User
import com.mountrich.whatsapp_clone.databinding.ActivitySignUpBinding

class SignUpActivity : AppCompatActivity() {

    lateinit var binding: ActivitySignUpBinding
    lateinit var auth: FirebaseAuth
    lateinit var database: FirebaseDatabase
    lateinit var progressDialog: ProgressDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySignUpBinding.inflate(LayoutInflater.from(this@SignUpActivity))
        setContentView(binding.root)

        supportActionBar?.hide()

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        progressDialog = ProgressDialog(this@SignUpActivity)
        progressDialog.setTitle("Create User")
        progressDialog.setMessage("We are creating your account")

        binding.tvAlreadyAcc.setOnClickListener {
            startActivity(Intent(this@SignUpActivity, SignInActivity::class.java))
        }

        binding.btnSignUp.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val username = binding.etName.text.toString().trim()

            if (email.isEmpty() || password.isEmpty() || username.isEmpty()) {
                Toast.makeText(this@SignUpActivity, "All Fields are required", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            signUpUser(email, password)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.signUpActivity)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


    }

    fun signUpUser(email: String, password: String) {
        progressDialog.show()
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this) { task ->
            progressDialog.dismiss()
            if (task.isSuccessful) {

                Toast.makeText(this@SignUpActivity, "User Sign Up Successful", Toast.LENGTH_SHORT)
                    .show()
                val userId = task.result.user!!.uid

                val user = User(userName = binding.etName.text.toString(), password = password, email = email, userId = userId)
                database.getReference().child("Users").child(userId).setValue(user)

                binding.etName.setText("")
                binding.etEmail.setText("")
                binding.etPassword.setText("")
            } else {
                Toast.makeText(this@SignUpActivity, task.exception?.message, Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }
}