package com.mountrich.whatsapp_clone

import android.R.attr.onClick
import android.content.Intent
import android.net.Uri
import android.net.http.UrlRequest
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ActionMode
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage
import com.mountrich.whatsapp_clone.databinding.ActivityMainBinding
import com.mountrich.whatsapp_clone.databinding.ActivityProfileBinding
import java.net.URI

class ProfileActivity : AppCompatActivity() {
//    private lateinit var googleSignInClient: GoogleSignInClient
//    lateinit var auth: FirebaseAuth
//    lateinit var storage: FirebaseStorage
//    lateinit var database: FirebaseDatabase
//    lateinit var binding: ActivityProfileBinding
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        binding = ActivityProfileBinding.inflate(layoutInflater)
//        enableEdgeToEdge()
//        setContentView(binding.root)
//
//        auth = FirebaseAuth.getInstance()
//        storage = FirebaseStorage.getInstance()
//        database = FirebaseDatabase.getInstance()
//
//        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//            .requestIdToken(getString(R.string.default_web_client_id))
//            .requestEmail()
//            .build()
//        googleSignInClient = GoogleSignIn.getClient(this, gso)
//
//        val uid = auth.currentUser?.uid ?: return
//
//        database.reference
//            .child("Users")
//            .child(uid)
//            .child("profileImage")
//            .get()
//            .addOnSuccessListener { snapshot ->
//
//                if (snapshot.exists()) {
//
//                    val imageUrl = snapshot.getValue(String::class.java)
//
//                    imageUrl?.let {
//                        Glide.with(this)
//                            .load(it)
//                            .into(binding.ivWhatsapp)
//                    }
//                }
//            }
//            .addOnFailureListener {
//                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
//            }
//
//        val launcher = registerForActivityResult(
//            ActivityResultContracts.GetContent()
//        ) { uri: Uri? ->
//
//            uri?.let {
//
//                binding.ivWhatsapp.setImageURI(it)
//
//                val uid = auth.currentUser?.uid ?: return@let
//
//                val reference = storage.reference
//                    .child("profile_images")
//                    .child(uid)
//
//                reference.putFile(it)
//                    .addOnSuccessListener {
//
//                        reference.downloadUrl
//                            .addOnSuccessListener { downloadUri ->
//
//                                database.reference
//                                    .child("Users")
//                                    .child(uid)
//                                    .child("profileImage")
//                                    .setValue(downloadUri.toString())
//                                    .addOnSuccessListener {
//
//                                        Toast.makeText(
//                                            this,
//                                            "Image Uploaded Successfully",
//                                            Toast.LENGTH_SHORT
//                                        ).show()
//
//                                        Glide.with(this)
//                                            .load(downloadUri)
//                                            .into(binding.ivWhatsapp)
//                                    }
//                            }
//                    }
//            }
//        }
//
//        binding.btnSelectImage.setOnClickListener {
//            launcher.launch("image/*")
//        }
//
//        FirebaseMessaging.getInstance().token
//            .addOnSuccessListener { token ->
//                println("FCM Token: $token")
//            }
//
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainActivity)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//    }
//
//
//    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
//        menuInflater.inflate(R.menu.home_menu, menu)
//        return super.onCreateOptionsMenu(menu)
//    }
//
//    override fun onOptionsItemSelected(item: MenuItem): Boolean {
//
//        when (item.itemId) {
//            R.id.logout -> {
//                auth.signOut()
//                googleSignInClient.signOut()
//
//                val intent = Intent(this@ProfileActivity, SignInActivity::class.java)
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                startActivity(intent)
//                finish()
//            }
//
//            R.id.setting -> {
//
//            }
//        }
//        return super.onOptionsItemSelected(item)
//    }
}