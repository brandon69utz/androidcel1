package com.example.pro1

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity(), MessageClient.OnMessageReceivedListener {

    private lateinit var tvHeartRate: TextView
    private lateinit var tvAccel: TextView
    private lateinit var lvHistory: ListView
    private lateinit var btnSave: Button

    // Eliminamos Room para usar MongoDB (Realm SDK)
    // private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvHeartRate = findViewById(R.id.tvHeartRate)
        tvAccel = findViewById(R.id.tvAccel)
        lvHistory = findViewById(R.id.lvHistory)
        btnSave = findViewById(R.id.btnSave)

        // Inicializamos MongoManager con callback para cargar historial al estar listo
        MongoManager.init {
            runOnUiThread {
                loadHistory()
            }
        }

        btnSave.setOnClickListener {
            saveCurrentData()
        }
    }

    private fun loadHistory() {
        lifecycleScope.launch {
            val records = withContext(Dispatchers.IO) { MongoManager.getAllRecords() }
            
            // Usamos un adaptador personalizado para que se vea mejor
            val adapter = object : ArrayAdapter<MongoSensorRecord>(this@MainActivity, R.layout.item_history, records) {
                override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                    val view = convertView ?: layoutInflater.inflate(R.layout.item_history, parent, false)
                    val record = getItem(position)!!
                    
                    val tvType = view.findViewById<TextView>(R.id.tvItemType)
                    val tvValue = view.findViewById<TextView>(R.id.tvItemValue)
                    val tvTime = view.findViewById<TextView>(R.id.tvItemTime)
                    val indicator = view.findViewById<android.view.View>(R.id.indicator)
                    
                    tvType.text = if (record.type == "HR") "Ritmo Cardíaco" else "Acelerómetro"
                    tvValue.text = if (record.type == "HR") "${record.value} bpm" else record.value
                    tvTime.text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(record.timestamp)
                    
                    indicator.setBackgroundColor(if (record.type == "HR") 
                        ContextCompat.getColor(context, R.color.hr_red) 
                    else 
                        ContextCompat.getColor(context, R.color.accel_blue))
                    
                    return view
                }
            }
            lvHistory.adapter = adapter
        }
    }

    override fun onResume() {
        super.onResume()
        Wearable.getMessageClient(this).addListener(this)
    }

    override fun onPause() {
        super.onPause()
        Wearable.getMessageClient(this).removeListener(this)
    }

    override fun onMessageReceived(event: MessageEvent) {
        val data = String(event.data)
        when (event.path) {
            "/sensor/heart_rate" -> {
                runOnUiThread {
                    tvHeartRate.text = "Frecuencia Cardiaca: $data bpm"
                }
            }
            "/sensor/accelerometer" -> {
                runOnUiThread {
                    tvAccel.text = "Acelerómetro: $data"
                }
            }
        }
    }

    private fun saveCurrentData() {
        val hr = tvHeartRate.text.toString()
        val accel = tvAccel.text.toString()
        
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (hr.contains("bpm")) {
                    val value = hr.split(": ")[1]
                    MongoManager.insertRecord("HR", value)
                }
                if (!accel.contains("--")) {
                    val value = accel.split(": ")[1]
                    MongoManager.insertRecord("Accel", value)
                }
            }
            Toast.makeText(this@MainActivity, "Datos guardados en MongoDB Atlas", Toast.LENGTH_SHORT).show()
            loadHistory()
        }
    }
}
