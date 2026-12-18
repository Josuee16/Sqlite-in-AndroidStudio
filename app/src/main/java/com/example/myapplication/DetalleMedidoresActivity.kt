package com.example.myapplication

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetalleMedidoresActivity : AppCompatActivity() {

    private lateinit var dbHelper: MedidorDbHelper
    private lateinit var lvMedidores: ListView
    private var medidores: List<Medidor> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle_medidores)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = MedidorDbHelper(this)
        lvMedidores = findViewById(R.id.lvMedidores)
        lvMedidores.emptyView = findViewById<TextView>(R.id.tvVacio)

        lvMedidores.setOnItemClickListener { _, _, position, _ ->
            mostrarDetalle(medidores[position])
        }
    }

    // Se recarga cada vez que la pantalla vuelve a mostrarse
    override fun onResume() {
        super.onResume()
        cargarMedidores()
    }

    private fun cargarMedidores() {
        medidores = dbHelper.obtenerTodos()
        // Formato pedido: "007 - 12/12/26"
        val items = medidores.map { "${it.codigo} - ${it.fecha}" }
        lvMedidores.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
    }

    private fun mostrarDetalle(m: Medidor) {
        val mensaje = """
            Código: ${m.codigo}
            Consumo: ${m.consumo}
            Barrio: ${m.barrio}
            Latitud: ${m.latitud}
            Longitud: ${m.longitud}
            Fecha: ${m.fecha}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Medidor ${m.codigo}")
            .setMessage(mensaje)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
