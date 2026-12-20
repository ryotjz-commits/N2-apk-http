
package com.noviahome.multiesp

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "esp_devices")
data class EspDeviceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val deviceId: String,
    val name: String,
    val location: String,

    // Kolom protokol tetap dipertahankan untuk migrasi data lama.
    val protocol: String,

    val relayCount: Int,
    val relayNames: String = "",

    // N2 direct HTTP + Cloudflare configuration
    val localBaseUrl: String = "",
    val cloudflareBaseUrl: String = "",
    val cloudflareAppTokenEncrypted: String = "",

    // Legacy compatibility columns retained for Room schema migration; not used by N2 adapter.
    val blynkTokenEncrypted: String = "",
    val blynkVirtualPins: String = "",

    // Legacy broker columns retained for schema compatibility only.
    val mqttHost: String = "",
    val mqttPort: Int = 1883,
    val mqttUsername: String = "",
    val mqttPasswordEncrypted: String = "",
    val mqttClientId: String = "",
    val mqttTls: Boolean = false,
    val mqttTopics: String = "",
    val monitoringIntervalSec: Int = 5,

    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "relay_events", indices = [Index("deviceId"), Index("timestamp")])
data class RelayEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long,
    val deviceName: String,
    val relayIndex: Int,
    val relayName: String,
    val eventType: String,
    val detail: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface RelayEventDao {
    @Insert suspend fun insert(event: RelayEventEntity)
    @Query("SELECT * FROM relay_events ORDER BY timestamp DESC LIMIT 300")
    fun observeRecent(): Flow<List<RelayEventEntity>>
    @Query("DELETE FROM relay_events WHERE deviceId = :deviceId")
    suspend fun deleteForDevice(deviceId: Long)
    @Query("DELETE FROM relay_events WHERE timestamp < :before")
    suspend fun deleteBefore(before: Long)
}

@Dao
interface DeviceDao {

    @Query("SELECT * FROM esp_devices ORDER BY id ASC")
    fun observeAll(): Flow<List<EspDeviceEntity>>

    @Query("SELECT COUNT(*) FROM esp_devices")
    suspend fun count(): Int

    @Query("SELECT * FROM esp_devices WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): EspDeviceEntity?

    @Insert
    suspend fun insert(device: EspDeviceEntity): Long

    @Update
    suspend fun update(device: EspDeviceEntity)

    @Query("DELETE FROM esp_devices WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM esp_devices")
    suspend fun deleteAll()
}

@Database(
    entities = [EspDeviceEntity::class, RelayEventEntity::class],
    version = 4,
    exportSchema = false
)
abstract class DeviceDatabase : RoomDatabase() {

    abstract fun deviceDao(): DeviceDao
    abstract fun relayEventDao(): RelayEventDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE esp_devices ADD COLUMN monitoringIntervalSec INTEGER NOT NULL DEFAULT 5")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS relay_events (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, deviceId INTEGER NOT NULL, deviceName TEXT NOT NULL, relayIndex INTEGER NOT NULL, relayName TEXT NOT NULL, eventType TEXT NOT NULL, detail TEXT NOT NULL, timestamp INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_relay_events_deviceId ON relay_events(deviceId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_relay_events_timestamp ON relay_events(timestamp)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE esp_devices ADD COLUMN localBaseUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE esp_devices ADD COLUMN cloudflareBaseUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE esp_devices ADD COLUMN cloudflareAppTokenEncrypted TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE esp_devices SET protocol='N2_HTTP', blynkTokenEncrypted='', blynkVirtualPins='', mqttHost='', mqttUsername='', mqttPasswordEncrypted='', mqttClientId='', mqttTls=0, mqttTopics='' WHERE protocol IN ('BLYNK','BLYNK_MQTT','BLYNK_MQTT_CONVERTER','MQTT_BROKER')")
            }
        }

        @Volatile
        private var INSTANCE: DeviceDatabase? = null

        fun getDatabase(context: Context): DeviceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DeviceDatabase::class.java,
                    "novia_multi_esp.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
