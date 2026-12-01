package com.example.parkolohazkezelo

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkolohazkezelo.ui.theme.ParkolohazKezeloTheme
import java.time.LocalTime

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
        mutableStateOf(0)
    }

    var showNameDialog by remember {
        mutableStateOf(parkolasiDij == 0)
    }

    var dijInput by remember {
        mutableStateOf(parkolasiDij)
    }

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
                        showNameDialog = true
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
            enabled = plate.isNotBlank(),

            onClick = {
                if(db.findPlate(plate)){
                    plateError = true
                }
                else{
                    arrival_time = (System.currentTimeMillis() / 60000).toInt()
                    db.addCar(plate, arrival_time, departure_time, fee)
                    Toast.makeText(
                        context, "Az járművet felvetük a paroklóházba!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        ) {
            Text("Jármű felvétele")
        }
    }
}

