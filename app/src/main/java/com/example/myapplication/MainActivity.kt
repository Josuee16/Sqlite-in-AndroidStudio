package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnRegistrar).setOnClickListener {
            // TODO(integración): cuando se una feature/registrar (Integrante 2), reemplazar por:
            //  startActivity(Intent(this, RegistrarMedidorActivity::class.java))
            //  y registrar .RegistrarMedidorActivity en el AndroidManifest.
            Toast.makeText(this, "Pantalla de registro pendiente de integrar", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnVerMediciones).setOnClickListener {
            startActivity(Intent(this, DetalleMedidoresActivity::class.java))
        }
    }
}
