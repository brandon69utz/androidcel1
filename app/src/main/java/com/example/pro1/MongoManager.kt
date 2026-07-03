package com.example.pro1

import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import io.realm.kotlin.mongodb.App
import io.realm.kotlin.mongodb.Credentials
import io.realm.kotlin.mongodb.sync.SyncConfiguration
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId

// Modelo para MongoDB Atlas
class MongoSensorRecord : RealmObject {
    @PrimaryKey
    var _id: ObjectId = ObjectId()
    var type: String = ""
    var value: String = ""
    var timestamp: Long = System.currentTimeMillis()
}

object MongoManager {
    private var realm: Realm? = null
    
    // Reemplaza con tu App ID de MongoDB Atlas (App Services)
    private const val APP_ID = "mongodb://localhost:27017"
    private val app = App.create(APP_ID)

    fun init(onComplete: () -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Autenticación anónima para la práctica
                val user = app.login(Credentials.anonymous())
                
                val config = SyncConfiguration.Builder(user, setOf(MongoSensorRecord::class))
                    .initialSubscriptions { realm ->
                        add(realm.query<MongoSensorRecord>(), "sensorSubscription")
                    }
                    .build()
                
                realm = Realm.open(config)
                onComplete()
            } catch (e: Exception) {
                // Fallback a local si no hay internet o no hay App ID
                val config = RealmConfiguration.Builder(schema = setOf(MongoSensorRecord::class))
                    .name("local_sensors.realm")
                    .build()
                realm = Realm.open(config)
                onComplete()
            }
        }
    }

    suspend fun insertRecord(type: String, value: String) {
        realm?.write {
            copyToRealm(MongoSensorRecord().apply {
                this.type = type
                this.value = value
            })
        }
    }

    fun getAllRecords(): List<MongoSensorRecord> {
        return realm?.query<MongoSensorRecord>()?.find() ?: emptyList()
    }
}
