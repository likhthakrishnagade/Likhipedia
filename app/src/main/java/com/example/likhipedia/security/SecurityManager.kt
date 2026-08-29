package com.example.likhipedia.security

import android.content.Context
import java.security.MessageDigest

class SecurityManager(context: Context) {

    private val preferences =
        context.getSharedPreferences(
            "likhipedia_security",
            Context.MODE_PRIVATE
        )

    companion object {
        private const val USER_NAME = "user_name"
        private const val PASSCODE_HASH = "passcode_hash"

        private const val QUESTION_1 = "question_1"
        private const val QUESTION_2 = "question_2"
        private const val QUESTION_3 = "question_3"
        private const val QUESTION_4 = "question_4"
        private const val QUESTION_5 = "question_5"
        private const val QUESTION_6 = "question_6"
        private const val QUESTION_7 = "question_7"

        private const val ANSWER_1 = "answer_1"
        private const val ANSWER_2 = "answer_2"
        private const val ANSWER_3 = "answer_3"
        private const val ANSWER_4 = "answer_4"
        private const val ANSWER_5 = "answer_5"
        private const val ANSWER_6 = "answer_6"
        private const val ANSWER_7 = "answer_7"
    }

    fun isSecuritySetup(): Boolean {
        return preferences.contains(PASSCODE_HASH)
    }

    fun isPasscodeSet(): Boolean {
        return preferences.contains(PASSCODE_HASH)
    }

    // ---------------------------------------------------------
    // USER NAME
    // ---------------------------------------------------------

    fun saveUserName(name: String) {
        preferences.edit()
            .putString(USER_NAME, name.trim())
            .apply()
    }

    fun getUserName(): String {
        return preferences.getString(USER_NAME, "") ?: ""
    }

    // ---------------------------------------------------------
    // PASSCODE
    // ---------------------------------------------------------

    fun savePasscode(passcode: String) {
        preferences.edit()
            .putString(
                PASSCODE_HASH,
                hash(passcode)
            )
            .apply()
    }

    fun checkPasscode(passcode: String): Boolean {
        val savedHash =
            preferences.getString(
                PASSCODE_HASH,
                null
            )

        return savedHash != null &&
                savedHash == hash(passcode)
    }

    // ---------------------------------------------------------
    // SAVE QUESTIONS + ANSWERS
    // ---------------------------------------------------------

    fun saveSecurityQuestions(
        questions: List<String>,
        answers: List<String>
    ) {
        require(questions.size == 7) {
            "Exactly 7 questions are required."
        }

        require(answers.size == 7) {
            "Exactly 7 answers are required."
        }

        val editor = preferences.edit()

        val questionKeys = listOf(
            QUESTION_1, QUESTION_2, QUESTION_3, QUESTION_4,
            QUESTION_5, QUESTION_6, QUESTION_7
        )

        val answerKeys = listOf(
            ANSWER_1, ANSWER_2, ANSWER_3, ANSWER_4,
            ANSWER_5, ANSWER_6, ANSWER_7
        )

        for (i in 0 until 7) {
            editor.putString(questionKeys[i], questions[i])
            editor.putString(
                answerKeys[i],
                hash(normalizeAnswer(answers[i]))
            )
        }

        editor.apply()
    }

    // ---------------------------------------------------------
    // GET QUESTIONS
    // ---------------------------------------------------------

    fun getSecurityQuestions(): List<String> {
        return listOf(
            preferences.getString(QUESTION_1, "") ?: "",
            preferences.getString(QUESTION_2, "") ?: "",
            preferences.getString(QUESTION_3, "") ?: "",
            preferences.getString(QUESTION_4, "") ?: "",
            preferences.getString(QUESTION_5, "") ?: "",
            preferences.getString(QUESTION_6, "") ?: "",
            preferences.getString(QUESTION_7, "") ?: ""
        )
    }

    // ---------------------------------------------------------
    // CHECK ALL 7 ANSWERS
    // ---------------------------------------------------------

    fun checkSecurityAnswers(
        answers: List<String>
    ): Boolean {
        if (answers.size != 7) return false

        val answerKeys = listOf(
            ANSWER_1, ANSWER_2, ANSWER_3, ANSWER_4,
            ANSWER_5, ANSWER_6, ANSWER_7
        )

        for (i in 0 until 7) {
            val savedAnswer = preferences.getString(
                answerKeys[i],
                null
            )

            val enteredAnswer = hash(
                normalizeAnswer(answers[i])
            )

            if (savedAnswer == null || savedAnswer != enteredAnswer) {
                return false
            }
        }

        return true
    }

    private fun normalizeAnswer(answer: String): String {
        return answer
            .trim()
            .lowercase()
            .replace("\\s+".toRegex(), " ")
    }

    private fun hash(value: String): String {
        val bytes = MessageDigest
            .getInstance("SHA-256")
            .digest(value.toByteArray())

        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }
}