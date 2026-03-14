package com.mountrich.whatsapp_clone

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.mountrich.whatsapp_clone.Model.User
import com.mountrich.whatsapp_clone.databinding.ActivitySettingBinding
import com.squareup.picasso.Picasso


class SettingActivity : AppCompatActivity() {
    lateinit var binding: ActivitySettingBinding
    lateinit var auth: FirebaseAuth
    lateinit var progressDialog: ProgressDialog
    lateinit var db: FirebaseDatabase
    lateinit var storage: FirebaseStorage
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseDatabase.getInstance()
        storage = FirebaseStorage.getInstance()

        supportActionBar?.hide()

        progressDialog = ProgressDialog(this@SettingActivity)
        progressDialog.setTitle("Image uploading")
        progressDialog.setMessage("image uploading  ,please wait..")

        loadData()

        binding.backBtn.setOnClickListener {
            val intent = Intent(this@SettingActivity, MainActivity::class.java)
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            finish()
        }

        val imageLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) { imageUrl ->


                //internal storage
                binding.profileImage.setImageURI(imageUrl)

                val storageRef = storage.reference
                    .child("Profile_Images")
                    .child(auth.uid.toString() + ".jpg")

                imageUrl?.let {
                    progressDialog.show()
                    //upload image to firebase storage
                    storageRef.putFile(imageUrl).addOnSuccessListener { taskSnapshot ->
                        Toast.makeText(
                            this@SettingActivity,
                            "Image uploaded to storage ",
                            Toast.LENGTH_SHORT
                        ).show()

                        //getting image url from firebase storage
                        storageRef.downloadUrl.addOnSuccessListener { downloadUrl ->

                            //upload image url to firebase database
                            db.reference
                                .child("Users")
                                .child(auth.uid.toString())
                                .child("profileImage")
                                .setValue(downloadUrl.toString())
                                .addOnSuccessListener {
                                    progressDialog.dismiss()
                                    Toast.makeText(
                                        this@SettingActivity,
                                        "Image url uploaded to database",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }


                        }.addOnFailureListener {
                            progressDialog.dismiss()
                        }


                    }.addOnFailureListener {
                        progressDialog.dismiss()
                        Toast.makeText(this, "Upload Failed", Toast.LENGTH_SHORT).show()
                    }
                }


            }

        binding.btnAddImage.setOnClickListener {
            imageLauncher.launch("image/*")
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settingActivity)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        binding.btnSave.setOnClickListener {
            val username = binding.etUserName.text.toString().trim()
            val about = binding.etAbout.text.toString().trim()

            val obj = HashMap<String,Any>()
            obj["userName"] = username
            obj["about"] = about

            //update user info

            db.reference.child("Users")
                .child(auth.uid.toString())
                .updateChildren(obj).addOnSuccessListener {
                    Toast.makeText(
                        this@SettingActivity,
                        "Profile updated successfully ",
                        Toast.LENGTH_SHORT
                    ).show()
                }

        }
    }

    private fun loadData() {
        db.reference
            .child("Users")
            .child(auth.currentUser?.uid ?: return)
            .addListenerForSingleValueEvent(object : ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot) {
                   if(snapshot.exists()){
                      val user =  snapshot.getValue(User::class.java)
                       user?.let {
                           binding.etUserName.setText(user.userName)
                           binding.etAbout.setText(user.about)

                           val imageUrl = user.profileImage


                           if(imageUrl.isNotEmpty()){
                               Picasso.get().load(imageUrl).placeholder(R.drawable.profile_img).into(binding.profileImage)
                           }

                       }


                   }
                }

                override fun onCancelled(error: DatabaseError) {
                    TODO("Not yet implemented")
                }

            })

    }
}


