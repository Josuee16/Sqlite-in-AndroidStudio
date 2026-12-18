package com.example.myapplication

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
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
    private lateinit var btnGuardar: Button

    // Permite cancelar la búsqueda de ubicación si se cierra la pantalla
    private var busquedaUbicacion: CancellationSignal? = null

    // Datos del formulario que escribe el usuario (la ubicación se obtiene aparte)
    private data class DatosFormulario(val codigo: String, val consumo: Double, val barrio: String)

    // Pide el permiso de ubicación; si se concede, continúa con el guardado
    private val pedirPermisoUbicacion = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) {
            obtenerUbicacionYGuardar()
        } else {
            Toast.makeText(
                this,
                "Se necesita el permiso de ubicación para guardar el medidor",
                Toast.LENGTH_LONG
            ).show()
        }
    }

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
        btnGuardar = findViewById(R.id.btnGuardar)

        btnGuardar.setOnClickListener { guardar() }
    }

    private fun guardar() {
        // Primero se validan los campos que escribe el usuario
        if (leerFormulario() == null) return

        if (tienePermisoUbicacion()) {
            obtenerUbicacionYGuardar()
        } else {
            pedirPermisoUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    /** Valida Código, Consumo y Barrio. Devuelve null (y marca el error) si algo falta. */
    private fun leerFormulario(): DatosFormulario? {
        val codigo = etCodigo.text.toString().trim()
        val consumo = leerNumero(etConsumo)
        val barrio = etBarrio.text.toString().trim()

        if (codigo.isEmpty()) {
            etCodigo.error = "Ingrese el código del medidor"; return null
        }
        if (consumo == null || consumo < 0) {
            etConsumo.error = "Ingrese un consumo válido"; return null
        }
        if (barrio.isEmpty()) {
            etBarrio.error = "Ingrese el barrio"; return null
        }
        return DatosFormulario(codigo, consumo, barrio)
    }

    // El permiso ya se comprobó en guardar() o en pedirPermisoUbicacion antes de llamar aquí
    @SuppressLint("MissingPermission")
    private fun obtenerUbicacionYGuardar() {
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        if (!LocationManagerCompat.isLocationEnabled(locationManager)) {
            Toast.makeText(this, "Active la ubicación (GPS) del dispositivo", Toast.LENGTH_LONG).show()
            return
        }

        val proveedor = elegirProveedor(locationManager)
        if (proveedor == null) {
            Toast.makeText(this, "No hay un proveedor de ubicación disponible", Toast.LENGTH_LONG).show()
            return
        }

        mostrarBuscandoUbicacion(true)
        val cancelacion = CancellationSignal()
        busquedaUbicacion = cancelacion

        try {
            LocationManagerCompat.getCurrentLocation(
                locationManager,
                proveedor,
                cancelacion,
                ContextCompat.getMainExecutor(this)
            ) { ubicacionActual ->
                busquedaUbicacion = null
                mostrarBuscandoUbicacion(false)

                // Si no llega una ubicación nueva, se usa la última conocida
                val ubicacion = ubicacionActual ?: locationManager.getLastKnownLocation(proveedor)
                if (ubicacion != null) {
                    guardarConUbicacion(ubicacion)
                } else {
                    Toast.makeText(
                        this,
                        "No se pudo obtener la ubicación. Intente de nuevo",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } catch (e: SecurityException) {
            busquedaUbicacion = null
            mostrarBuscandoUbicacion(false)
            Toast.makeText(this, "Sin permiso de ubicación", Toast.LENGTH_LONG).show()
        }
    }

    /** Elige el mejor proveedor de ubicación que esté activo. */
    private fun elegirProveedor(locationManager: LocationManager): String? {
        val candidatos = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            candidatos += LocationManager.FUSED_PROVIDER
        }
        // Antes de Android 12 el GPS exige el permiso de ubicación precisa
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ||
            tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION)
        ) {
            candidatos += LocationManager.GPS_PROVIDER
        }
        candidatos += LocationManager.NETWORK_PROVIDER
        return candidatos.firstOrNull { locationManager.isProviderEnabled(it) }
    }

    private fun guardarConUbicacion(ubicacion: Location) {
        // Se vuelve a leer por si el usuario cambió algo mientras se buscaba la ubicación
        val datos = leerFormulario() ?: return

        // Se muestran en pantalla las coordenadas que se van a guardar
        etLatitud.setText(ubicacion.latitude.toString())
        etLongitud.setText(ubicacion.longitude.toString())

        val fecha = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date())
        val medidor = Medidor(
            datos.codigo, datos.consumo, datos.barrio,
            ubicacion.latitude, ubicacion.longitude, fecha
        )

        val id = dbHelper.insertar(medidor)
        if (id != -1L) {
            Toast.makeText(this, "Medidor guardado", Toast.LENGTH_SHORT).show()
            limpiarFormulario()
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun mostrarBuscandoUbicacion(buscando: Boolean) {
        btnGuardar.isEnabled = !buscando
        btnGuardar.setText(if (buscando) R.string.obteniendo_ubicacion else R.string.btn_guardar)
    }

    private fun tienePermisoUbicacion(): Boolean =
        tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION) ||
            tienePermiso(Manifest.permission.ACCESS_COARSE_LOCATION)

    private fun tienePermiso(permiso: String): Boolean =
        ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED

    // Acepta coma o punto como separador decimal
    private fun leerNumero(campo: EditText): Double? =
        campo.text.toString().trim().replace(',', '.').toDoubleOrNull()

    // Limpia lo que escribe el usuario; latitud y longitud quedan mostrando lo último guardado
    private fun limpiarFormulario() {
        etCodigo.text.clear()
        etConsumo.text.clear()
        etBarrio.text.clear()
        etCodigo.requestFocus()
    }

    override fun onDestroy() {
        busquedaUbicacion?.cancel()
        dbHelper.close()
        super.onDestroy()
    }
}
