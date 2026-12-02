package com.example.parkolohazkezelo

import android.R
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkolohazkezelo.ui.theme.ParkolohazKezeloTheme
import java.time.LocalTime
import kotlin.jvm.java

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("parkolohaz", MODE_PRIVATE)
        setContent {

            var parkolasiDij by remember {
                mutableStateOf(
                    prefs.getInt("parkolasiDij", 0)
                )
            }

            var darkMode by remember {
                mutableStateOf(prefs.getBoolean("darkMode",false))
            }

            MaterialTheme(
                colorScheme = if(darkMode) darkColorScheme() else lightColorScheme()
            ) {
                parkolohazScreen(
                    parkolasiDij = parkolasiDij,
                    darkMode = darkMode,
                    onUserNameChange = {
                            newDij ->
                        parkolasiDij = newDij
                        prefs.edit().putInt("parkolasiDij", newDij).apply()
                    },
                    onDarkModeChange = { enabled ->
                        darkMode = enabled
                        prefs.edit().putBoolean("darkMode", enabled).apply()
                    }
                )
            }
        }
    }
}

@Composable
fun parkolohazScreen(
    parkolasiDij: Int,
    darkMode: Boolean,
    onUserNameChange: (Int) -> Unit,
    onDarkModeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current

    val db = remember {
        ParkolohazDatabaseHelper(context.applicationContext)
    }

    var cars by remember {
        mutableStateOf(db.getAllCars())
    }

    var plate by remember {
        mutableStateOf("")
    }

    var plateError: Boolean by remember {
        mutableStateOf(false)
    }

    var arrival_time by remember {
        mutableStateOf(0)
    }

    var departure_time by remember {
        mutableStateOf(0)
    }

    var fee by remember {
        mutableStateOf(600)
    }

    var showDijDialog by remember {
        mutableStateOf(parkolasiDij == 0)
    }

    var dijInput by remember {
        mutableStateOf(parkolasiDij)
    }

    var carToDelete by remember { mutableStateOf<Car?>(null) }

    var searchQuery by remember {
        mutableStateOf("")
    }

    var viewCurrent by remember {
        mutableStateOf(true)
    }

    val displayCars = cars
        .filter { if(viewCurrent) it.departure_time == 0 else it.departure_time != 0 }
        .filter { it.plate.contains(searchQuery.trim(), ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .safeDrawingPadding()
            .padding(16.dp)
    ){
        Text(
            text = "Parkolóház",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(12.dp))

        if(parkolasiDij != 0){
            Text(
                text = "Üdvözlett,\n a jelnelegi parkolási díj ${parkolasiDij}!"
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        dijInput = parkolasiDij
                        showDijDialog = true
                    }
                ) { Text("Parkolásidíj módosítása") }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Sötét mód")
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = darkMode,
                        onCheckedChange = onDarkModeChange
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = plate,
            onValueChange = {plate = it},
            label = { Text("Rendszám: ")},
            isError = plateError,
            supportingText = {
                if (plateError) {
                    Text("A rendszám már szerepel a listában!")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        Button(
            enabled = plate.isNotBlank() && cars.count { it.departure_time == 0 } < 10,

            onClick = {
                if(db.findPlate(plate)){
                    plateError = true
                }
                else{
                    arrival_time = (System.currentTimeMillis() / 60000).toInt()
                    db.addCar(plate, arrival_time, 0, 0)
                    Toast.makeText(
                        context, "Az járművet felvetük a paroklóházba!",
                        Toast.LENGTH_SHORT
                    ).show()
                    cars = db.getAllCars()
                    plate = ""
                    arrival_time = 0
                    departure_time = 0
                    fee = 0
                }
            }
        ) {
            Text("Jármű felvétele")
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Férőhelyek: ${cars.count { it.departure_time == 0 }}/10",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (cars.size >= 10) Color.Red else MaterialTheme.colorScheme.onBackground
                )
                if(cars.size >= 10){
                    Text(
                        text = "A parkolóház tele van!",
                        color = Color.Red
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (viewCurrent) {
                    Button(
                        onClick = { viewCurrent = true }
                    ) { Text("Jelenleg") }

                    OutlinedButton(
                        onClick = { viewCurrent = false }
                    ) { Text("Előzmények") }

                } else {
                    OutlinedButton(
                        onClick = { viewCurrent = true }
                    ) { Text("Jelenleg") }

                    Button(
                        onClick = { viewCurrent = false }
                    ) { Text("Előzmények") }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Keresés rendszám alapján") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        if(viewCurrent){
            if(cars.count { it.departure_time == 0 } == 0){
                Text("Jelneleg a parkolóház üres!")
            }
        }
        else{
            if(cars.count { it.departure_time != 0 } == 0){
                Text("Jelneleg az előzmények üres!")
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(displayCars, key={it.id}){
                car ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = car.plate,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                        append("Érkezés ideje: ")
                                    }
                                    append("%d:%02d".format(car.arrival_time / 60, car.arrival_time % 60))
                                }
                            )
                        }

                        Row() {
                            if(viewCurrent){
                                TextButton(
                                    onClick = {
                                        departure_time = (System.currentTimeMillis() / 60000).toInt()
                                        fee = maxOf(1, (departure_time - car.arrival_time + 59) / 60) * parkolasiDij

                                        db.updateCar(car.id, car.plate, car.arrival_time, departure_time, fee)

                                        Toast.makeText(
                                            context,
                                            "Távozás rögzítve. Fizetendő: $fee Ft",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        cars = db.getAllCars()
                                        departure_time = 0
                                        fee = 0
                                    }
                                ) { Text("Távozás") }
                            } else {
                                TextButton(
                                    onClick = {
                                        val intent = Intent(context, ReceiptActivity::class.java).apply {
                                            putExtra("plate", car.plate)
                                            putExtra("arrival", car.arrival_time)
                                            putExtra("departure", car.departure_time)
                                            putExtra("fee", car.fee)
                                        }
                                        context.startActivity(intent)
                                    }
                                ) { Text("Részletek") }

                                TextButton(
                                    onClick = { carToDelete = car }
                                ) { Text("Törlés", color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
        if(showDijDialog){
            AlertDialog(
                onDismissRequest = {
                    if(parkolasiDij != 0){
                        showDijDialog = false
                    }
                },
                title = {
                    Text("Felhasználó név")
                },
                text = {
                    Column() {
                        Text("Add meg a neved!")
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = dijInput.toString(),
                            onValueChange = {
                                dijInput = it.toInt()
                            },
                            label = {
                                Text("Neved")
                            }
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = dijInput != 0,
                        onClick = {
                            onUserNameChange(
                                dijInput
                            )
                            showDijDialog = false
                        }

                    ) { Text("Mentés")}
                },
                dismissButton = {
                    if(parkolasiDij != 0){
                        TextButton(
                            onClick = {
                                showDijDialog = false
                            }
                        ) {  Text("Mégse")}
                    }
                }
            )
        }

        carToDelete?.let { car ->
            AlertDialog(
                onDismissRequest = { carToDelete = null },
                title = { Text("Előzmény törlése") },
                text = { Text("Biztosan törölni szeretnéd a(z) ${car.plate} rendszámú autó bejegyzését?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (car.departure_time != 0) {
                                db.deleteCar(car.id)
                                cars = db.getAllCars()
                                Toast.makeText(context, "Az előzmény törölve.", Toast.LENGTH_SHORT).show()
                            }
                            carToDelete = null
                        }
                    ) { Text("Törlés") }
                },
                dismissButton = {
                    TextButton(onClick = { carToDelete = null }) { Text("Mégse") }
                }
            )
        }
    }
}

