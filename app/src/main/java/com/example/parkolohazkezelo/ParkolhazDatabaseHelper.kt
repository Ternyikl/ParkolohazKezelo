package com.example.parkolohazkezelo

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.mutableStateOf

data class Car(
    val id: Int,
    val plate: String,
    val arrival_time: Int,
    val departure_time: Int,
    val fee: Int

)

class ParkolohazDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "student.db", null, 1) {

    //adatbázistábla létrehozása
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
                CREATE TABLE cars (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plate TEXT NOT NULL,
                arrival_time INTEGER NOT NULL,
                departure_time INTEGER NOT NULL,
                fee INTEGER NOT NULL
                
                )
            """.trimIndent()
        )
    }

    //adatbázis verzió váltás történik
    override fun onUpgrade(
        db: SQLiteDatabase, oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS cars")
        onCreate(db)
    }


    //CREATE
    fun addCar(plate: String, arrival_time: Int, departure_time: Int, fee: Int) {
        val values = ContentValues().apply {
            put("plate", plate)
            put("arrival_time", arrival_time)
            put("departure_time", departure_time)
            put("fee", fee)

        }
        writableDatabase.insert(
            "cars", null,
            values
        )
    }

    //READ
    fun getAllCars(): List<Car> {

        val cars = mutableListOf<Car>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time, departure_time, fee FROM cars ORDER by ID DESC", null
        )
        cursor.use {
            while (it.moveToNext()) {
                val car = Car(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    plate = it.getString(it.getColumnIndexOrThrow("plate")),
                    arrival_time = it.getInt(it.getColumnIndexOrThrow("arrival_time")),
                    departure_time = it.getInt(it.getColumnIndexOrThrow("departure_time")),
                    fee = it.getInt(it.getColumnIndexOrThrow("fee"))

                )
                cars.add(car)
            }
        }
        return cars
    }

    //UPDATE
    fun updateCar(id: Int, plate: String, arrival_time: Int, departure_time: Int, fee: Int){
        val values = ContentValues().apply {
            put("plate", plate)
            put("arrival_time", arrival_time)
            put("departure_time", departure_time)
            put("fee", fee)
        }
        writableDatabase.update(
            "cars",
            values, "id = ?",arrayOf(id.toString())
        )
    }

    //DELETE
    fun deleteCar(id: Int){
        writableDatabase.delete(
            "cars", "id = ?",
            arrayOf(id.toString())
        )
    }

    fun findPlate(plate: String) = getLastCarByPlate(plate)?.departure_time == 0

    fun getLastCarByPlate(plate: String): Car? {
        val cursor = readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time, departure_time, fee FROM cars WHERE plate = ? ORDER BY id DESC LIMIT 1",
            arrayOf(plate)
        )
        return cursor.use {
            if (it.moveToFirst()) {
                Car(
                    id = it.getInt(0),
                    plate = it.getString(1),
                    arrival_time = it.getInt(2),
                    departure_time = it.getInt(3),
                    fee = it.getInt(4)
                )
            } else null
        }
    }
}