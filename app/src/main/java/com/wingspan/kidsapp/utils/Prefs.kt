package com.wingspan.kidsapp.utils

import android.annotation.SuppressLint
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import androidx.core.content.edit
import javax.inject.Singleton
import kotlin.apply
import kotlin.jvm.java
import kotlin.text.isNullOrEmpty

@Singleton
class Prefs @Inject constructor(@ApplicationContext private val  context: Context) {

    private var prefs= context.getSharedPreferences("facebook_pref",Context.MODE_PRIVATE)

    companion object {


        const val KEY_ID="keyid"
        const val KEY_EMAIL="email"
        const val KEY_USERNAME="username"
        const val KEY_PLAN="plan"
        const val IS_LOGGED_IN="isLoggedIn"

    }


    fun saveSelectedKid(id: String, name: String) {
        prefs.edit()
            .putString("SELECTED_KID_ID", id)
            .putString("SELECTED_KID_NAME", name)
            .apply()
    }

    fun getSelectedKidId(): String? =
        prefs.getString("SELECTED_KID_ID", null)

    fun getSelectedKidName(): String? =
        prefs.getString("SELECTED_KID_NAME", null)


    fun isFirstTime(): Boolean{

        return prefs.getBoolean("KEY_IsFirstTime",true)
    }
    @SuppressLint("CommitPrefEdits")
    fun setFirstTime(){
        prefs.edit {
            putBoolean("KEY_IsFirstTime", false)
        }
    }

    fun saveLoginData(id:String,username:String,email:String){
        prefs.edit().apply(){
            putString(KEY_ID, id)
            putString(KEY_EMAIL, email)
            putString(KEY_USERNAME, username)
            putBoolean(IS_LOGGED_IN, true)

            apply()
        }
    }

    fun getUserID():String?=prefs.getString(KEY_ID, null)
    fun getUsername():String?=prefs.getString(KEY_USERNAME, null)
    fun getUserEmail():String?=prefs.getString(KEY_EMAIL, null)
    fun getPlan():String?=prefs.getString(KEY_PLAN,null)

    fun isLoggedIn(): Boolean = prefs.getBoolean(IS_LOGGED_IN, false)
    @SuppressLint("CommitPrefEdits")
    fun logoutUser(){
        prefs.edit().apply {
            putBoolean(IS_LOGGED_IN, false)

            apply() // Commit changes
        }

    }
}
