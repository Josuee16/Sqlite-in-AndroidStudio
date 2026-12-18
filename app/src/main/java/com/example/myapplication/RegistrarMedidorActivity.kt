package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegistrarMedidorActivity : AppCompatActivity() {

    private lateinit var dbHelper: MedidorDbHelper
    private lateinit var etCodigo: EditText
    private lateinit var etConsumo: EditText
    private lateinit var etBarrio: EditText
    private lateinit var etLatitud: EditText
    private lateinit var etLongitud: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registrar_medidor)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = MedidorDbHelper(this)

        etCodigo = findViewById(R.id.etCodigo)
        etConsumo = findViewById(R.id.etConsumo)
        etBarrio = findViewById(R.id.etBarrio)
        etLatitud = findViewById(R.id.etLatitud)
        etLongitud = findViewById(R.id.etLongitud)

        findViewById<Button>(R.id.btnGuardar).setOnClickListener { guardar() }
    }

    private fun guardar() {
        val codigo = etCodigo.text.toString().trim()
        val barrio = etBarrio.text.toString().trim()
        val consumo = leerNumero(etConsumo)
        val latitud = leerNumero(etLatitud)
        val longitud = leerNumero(etLongitud)

        // Validaciones
        if (codigo.isEmpty()) {
            etCodigo.error = "Ingrese el código del medidor"; return
        }
        if (consumo == null || consumo < 0) {
            etConsumo.error = "Ingrese un consumo válido"; return
        }
        if (barrio.isEmpty()) {
            etBarrio.error = "Ingrese el barrio"; return
        }
        if (latitud == null || latitud !in -90.0..90.0) {
            etLatitud.error = "Latitud entre -90 y 90"; return
        }
        if (longitud == null || longitud !in -180.0..180.0) {
            etLongitud.error = "Longitud entre -180 y 180"; return
        }

        val fecha = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date())
        val medidor = Medidor(codigo, consumo, barrio, latitud, longitud, fecha)

        val id = dbHelper.insertar(medidor)
        if (id != -1L) {
            Toast.makeText(this, "Medidor guardado", Toast.LENGTH_SHORT).show()
            limpiarFormulario()
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
        }
    }

    // Acepta coma o punto como separador decimal
    private fun leerNumero(campo: EditText): Double? =
        campo.text.toString().trim().replace(',', '.').toDoubleOrNull()

    private fun limpiarFormulario() {
        etCodigo.text.clear()
        etConsumo.text.clear()
        etBarrio.text.clear()
        etLatitud.text.clear()
        etLongitud.text.clear()
        etCodigo.requestFocus()
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
