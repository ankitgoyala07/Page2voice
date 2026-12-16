package com.example.page2voice.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.page2voice.model.SignUpForm
import com.example.page2voice.model.UserModel
import com.example.page2voice.repository.UserRepo
import com.example.page2voice.repository.UserRepoImpl

class LoginViewModel(
    private val repo: UserRepo = UserRepoImpl()
) : ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _user = MutableLiveData<UserModel?>()
    val user: MutableLiveData<UserModel?> get() = _user

    private val _allUser = MutableLiveData<List<UserModel>?>()
    val allUser: MutableLiveData<List<UserModel>?> get() = _allUser

    // Authentication
    fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.login(email, password) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun register(
        form: SignUpForm,
        callback: (Boolean, String, String?) -> Unit
    ) {
        form.validationError()?.let { error ->
            callback(false, error, null)
            return
        }

        _loading.postValue(true)
        repo.register(form.email.trim(), form.password) { created, message, userId ->
            if (!created || userId == null) {
                _loading.postValue(false)
                callback(false, message, null)
                return@register
            }

            repo.addUserToDatabase(userId, form.toUserModel(userId)) { saved, saveMessage ->
                _loading.postValue(false)
                callback(
                    saved,
                    if (saved) message else "Account created, but profile save failed: $saveMessage",
                    userId
                )
            }
        }
    }
    fun logout(
        callback: (Boolean, String) -> Unit
    ){
        _loading.postValue(true)
        try{
            repo.logout() { success, msg ->
                callback(success, msg)
            }
        }finally {
            _loading.postValue(false)
        }
    }


    fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ){
        _loading.postValue(true)
        repo.forgetPassword(email.trim()) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    // Database
    fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ){
        _loading.postValue(true)
        try{
            repo.addUserToDatabase(id, model) { success, msg ->
                callback(success, msg)
            }
        }finally {
            _loading.postValue(false)
        }
    }

    fun getUserById(
        id: String
    ){
        _loading.postValue(true)
        try{
            repo.getUserById(id) { success, msg, data ->
                if(success){
                    _user.postValue(data)
                }else{
                    _user.postValue(null)
                }
            }
        }finally {
            _loading.postValue(false)
        }
    }

    fun getAllUser(

    ){
        _loading.postValue(true)
        try{
            repo.getAllUser{ success, msg, data ->
                if(success){
                    _allUser.postValue(data)
                }else{
                    _allUser.postValue(null)
                }
            }
        }finally {
            _loading.postValue(false)
        }
    }

    fun editProfile(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ){
        _loading.postValue(true)
        try{
            repo.editProfile(id,model) { success, msg ->
                callback(success, msg)
            }
        }finally {
            _loading.postValue(false)
        }
    }

    fun deleteUser(
        id: String,
        callback: (Boolean, String) -> Unit
    ){
        _loading.postValue(true)
        try{
            repo.deleteUser(id) { success, msg ->
                callback(success, msg)
            }
        }finally {
            _loading.postValue(false)
        }
    }
}


