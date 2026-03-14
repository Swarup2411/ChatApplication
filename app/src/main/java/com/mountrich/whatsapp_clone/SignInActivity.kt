package com.mountrich.whatsapp_clone

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log

import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

import com.google.firebase.auth.*
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.auth.api.signin.*
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.FirebaseDatabase
import com.mountrich.whatsapp_clone.Model.User
import com.mountrich.whatsapp_clone.databinding.ActivitySignInBinding

class SignInActivity : AppCompatActivity() {
    lateinit var auth: FirebaseAuth
    lateinit var database: FirebaseDatabase
    lateinit var progressDialog: ProgressDialog
    private lateinit var googleSignInClient: GoogleSignInClient

    private val RC_SIGN_IN = 12
    lateinit var binding: ActivitySignInBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySignInBinding.inflate(LayoutInflater.from(this@SignInActivity))
        setContentView(binding.root)

        supportActionBar?.hide()
        progressDialog = ProgressDialog(this@SignInActivity)
        progressDialog.setTitle("Sign In  User")
        progressDialog.setMessage("signing your account ,please wait..")

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        binding.btnSignIn.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this@SignInActivity, "All Fields are required", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            signInUser(email,password)
        }



        val tvSignUpPage = findViewById<TextView>(R.id.tvNoAcc)
        tvSignUpPage.setOnClickListener {
            startActivity(Intent(this@SignInActivity, SignUpActivity::class.java))
        }



        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        binding.btnGoogle.setOnClickListener {
            signInWithGoogle()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.signInActivity)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

    }

    private fun signInUser(email: String, password: String) {
        progressDialog.show()
        auth.signInWithEmailAndPassword(email,password).addOnCompleteListener (this){task->
            progressDialog.hide()
            if(task.isSuccessful){

                Toast.makeText(this@SignInActivity, "Sign In Successful", Toast.LENGTH_SHORT)
                    .show()

                binding.etEmail.setText("")
                binding.etPassword.setText("")

                val intent = Intent(this@SignInActivity,MainActivity::class.java)
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                finish()

            }else{
                Toast.makeText(this@SignInActivity, task.exception?.message, Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }


    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        googleLauncher.launch(signInIntent)
    }

    private val googleLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == RESULT_OK) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {

                    val account = task.getResult(ApiException::class.java)
                    account.idToken?.let {
                        firebaseAuthWithGoogle(it)
                    } ?: run {
                        Toast.makeText(this, "Google token is null", Toast.LENGTH_SHORT).show()
                    }

                } catch (e: ApiException) {
                    Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        progressDialog.show()
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                progressDialog.dismiss()
                if (task.isSuccessful) {

                    val user = auth.currentUser
                    val uid: String = user?.uid.toString()
                    val user1 = User()
                    user1.userId = user?.uid.toString()
                    user1.email = user?.email.toString()
                    user1.profileImage = user?.photoUrl.toString()
                    user1.userName = user?.displayName.toString()

                    database.getReference().child("Users").child(uid).setValue(user1)

                    startActivity(Intent(this@SignInActivity, MainActivity::class.java))
                    finish()
                }else{
                    Toast.makeText(this@SignInActivity, task.exception?.message, Toast.LENGTH_SHORT)
                        .show()

                }
            }
    }
}