package com.example.melike

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // XML'deki öğeleri bul
        val editTextUsername = findViewById<EditText>(R.id.editTextUsername)
        val editTextPassword = findViewById<EditText>(R.id.editTextPassword)
        val buttonLogin = findViewById<Button>(R.id.buttonLogin)

        // Giriş butonuna tıklama olayı
        buttonLogin.setOnClickListener {
            val username = editTextUsername.text.toString().trim()
            val password = editTextPassword.text.toString().trim()

            // Kullanıcı adı: admin, Şifre: mlk12
            if (username == "admin" && password == "mlk12") {
                // Giriş başarılı - HomeActivity'ye git
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finish() // Login ekranını kapat
            } else {
                // Hatalı giriş
                Toast.makeText(
                    this,
                    "❌ Hatalı kullanıcı adı veya şifre!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}