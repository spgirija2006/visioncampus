package com.visiontrack.campusconnect

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.visiontrack.campusconnect.utils.FirebaseHelper

class SplashActivity : AppCompatActivity() {
    private val firebaseHelper = FirebaseHelper()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            if (firebaseHelper.getCurrentUserUid() != null) {
                startActivity(Intent(this, HomeActivity::class.java))
            } else {
                // Point to the Choice Screen (Sign In / Sign Up)
                startActivity(Intent(this, AuthChoiceActivity::class.java))
            }
            finish()
        }, 2000)
    }
}
