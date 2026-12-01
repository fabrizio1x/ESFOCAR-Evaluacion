package com.duoc.esfocar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [EvaluacionEntity::class, UsuarioEntity::class, DocumentoEntity::class],
    version = 5,
    exportSchema = false
)
abstract class EsfocarDatabase : RoomDatabase() {

    abstract fun evaluacionDao(): EvaluacionDao

    abstract fun usuarioDao(): UsuarioDao

    abstract fun documentoDao(): DocumentoDao

    companion object {
        @Volatile
        private var instancia: EsfocarDatabase? = null

        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `usuarios` (" +
                        "`correo` TEXT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`hashContrasena` TEXT NOT NULL, " +
                        "`sal` TEXT NOT NULL, " +
                        "PRIMARY KEY(`correo`))"
                )
            }
        }

        val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `documentos` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`ruta` TEXT NOT NULL, " +
                        "`tipoMime` TEXT NOT NULL, " +
                        "`fecha` INTEGER NOT NULL)"
                )
            }
        }

        val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `usuarios` ADD COLUMN `cargo` TEXT NOT NULL DEFAULT 'Docente'")
            }
        }

        val MIGRACION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `evaluaciones` ADD COLUMN `remoteId` INTEGER")
            }
        }

        val CUENTAS_DEMO = object : RoomDatabase.Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                UsuariosDemo.entidades().forEach { usuario ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO usuarios (correo, nombre, cargo, hashContrasena, sal) VALUES (?, ?, ?, ?, ?)",
                        arrayOf(usuario.correo, usuario.nombre, usuario.cargo, usuario.hashContrasena, usuario.sal)
                    )
                }
                db.execSQL(
                    "INSERT OR IGNORE INTO evaluaciones (id, aspirante, rubricaId, rubricaTitulo, nota, observaciones, fotoRuta, fecha) VALUES (1, 'Aspirante González', 'rubrica_tiro', 'Instrucción de Tiro Polígono', 6.5, 'Excelente postura táctica y manejo seguro del armamento reglamentario. Mantener disciplina de respiración.', NULL, ?)",
                    arrayOf(System.currentTimeMillis() - 86400000L)
                )
            }
        }

        fun obtener(context: Context): EsfocarDatabase {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    EsfocarDatabase::class.java,
                    "esfocar.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4, MIGRACION_4_5)
                    .addCallback(CUENTAS_DEMO)
                    .build()
                    .also { instancia = it }
            }
        }
    }
}
