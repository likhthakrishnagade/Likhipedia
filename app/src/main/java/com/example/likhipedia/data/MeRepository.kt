package com.example.likhipedia.data

import android.content.Context

class MeRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "likhipedia_me",
        Context.MODE_PRIVATE
    )

    fun getProfile(): MeProfile {

        return MeProfile(
            name = preferences.getString("name", "") ?: "",
            aboutMe = preferences.getString("aboutMe", "") ?: "",
            thingsILove = preferences.getString("thingsILove", "") ?: "",
            myFavorites = preferences.getString("myFavorites", "") ?: "",
            thingsImLearning = preferences.getString(
                "thingsImLearning",
                ""
            ) ?: "",
            myDreams = preferences.getString(
                "myDreams",
                ""
            ) ?: "",
            letterToFutureMe = preferences.getString(
                "letterToFutureMe",
                ""
            ) ?: "",
            profileImageUri = preferences.getString(
                "profileImageUri",
                ""
            ) ?: ""
        )
    }

    fun saveProfile(profile: MeProfile) {

        preferences.edit()
            .putString("name", profile.name)
            .putString("aboutMe", profile.aboutMe)
            .putString("thingsILove", profile.thingsILove)
            .putString("myFavorites", profile.myFavorites)
            .putString(
                "thingsImLearning",
                profile.thingsImLearning
            )
            .putString(
                "myDreams",
                profile.myDreams
            )
            .putString(
                "letterToFutureMe",
                profile.letterToFutureMe
            )
            .putString(
                "profileImageUri",
                profile.profileImageUri
            )
            .apply()
    }
}