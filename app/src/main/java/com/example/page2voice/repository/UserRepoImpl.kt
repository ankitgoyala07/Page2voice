package com.example.page2voice.repository

import androidx.lifecycle.MutableLiveData
import com.example.page2voice.model.UserModel
import com.example.page2voice.repository.UserRepo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class UserRepoImpl : UserRepo {
    private val _users = MutableLiveData<UserModel>();
    val users : MutableLiveData<UserModel> get() = _users;

    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val database: FirebaseDatabase = FirebaseDatabase.getInstance()

    val ref: DatabaseReference = database.getReference("users")


    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Login successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(
                        true, "Registered successfully",
                        "${auth.currentUser?.uid}"
                    )
                } else {
                    callback(false, "${it.exception}", null)
                }
            }
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut();
            callback(true, "logout success")
        } catch (e: Exception) {
            callback(false, "${e.message}")
        }
    }

    override fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Reset email sent to $email")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id)
            .setValue(model).addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User added")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    ) {
        ref.child(id).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if(snapshot.exists()){
                    var user = snapshot.getValue(UserModel::class.java)
//                  if(user != null){
//                      callback(true,"data fetched",user)
//                  }
                    user.let {
                        callback(true,"data fetched",it)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false,"${error.message}",null)
            }
        })
    }

    override fun getAllUser(callback: (Boolean, String, List<UserModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if(snapshot.exists()){
                    var allUsers= mutableListOf<UserModel>();
                    for(user in snapshot.children){
                        val data = user.getValue(UserModel::class.java)
                        if(data != null){
                            allUsers.add(data)
                        }
                    }
                    callback(true,"data fetched",allUsers)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false,"${error.message}",null)
            }
        })
    }

    override fun editProfile(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id)
            .updateChildren(model.toMap()).addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User updated")
                } else {
                    callback(false, "${it.exception}")

                }
            }
    }

    override fun updateProfilePicture(id: String, imageUrl: String, callback: (Boolean, String) -> Unit) {
        ref.child(id).child("profilePictureUrl").setValue(imageUrl).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Profile photo updated")
            else callback(false, it.exception?.localizedMessage ?: "Could not save profile photo")
        }
    }

    override fun deleteUser(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id)
            .removeValue().addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User deleted")
                } else {
                    callback(false, "${it.exception}")

                }
            }
    }
}
