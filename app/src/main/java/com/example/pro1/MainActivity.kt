package com.example.proyecto

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val editText = findViewById<EditText>(R.id.editTextNombre)
        val boton = findViewById<Button>(R.id.btnMostrar)
        val textView = findViewById<TextView>(R.id.textViewResultado)

        boton.setOnClickListener {

            // Obtener texto de la caja
            val texto = editText.text.toString()

            // Mostrar texto en el label
            textView.text = texto

            // Mostrar alerta popup
            val alerta = AlertDialog.Builder(this)
            alerta.setTitle("Éxito")
            alerta.setMessage("Texto enviado correctamente")
            alerta.setPositiveButton("OK", null)
            alerta.show()
        }
    }
}