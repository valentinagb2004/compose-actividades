package com.`val`.actividaddos
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Si tú ya tienes Theme generado por Android Studio, puedes envolver aquí:
            // TuTheme { ImcScreen() }
            ImcScreen()
        }
    }
}

/**
 * 1) ImcScreen()
 * - Contiene el Scaffold
 * - Maneja el estado
 * - Controla el Snackbar
 * - Coordina los demás componentes
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImcScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Estado de inputs
    var nombre by remember { mutableStateOf("") }
    var pesoKg by remember { mutableStateOf("") }
    var estaturaM by remember { mutableStateOf("") }

    // Estado de resultado (solo para mostrar)
    var resultado by remember { mutableStateOf(ResultadoImcUi()) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("CalculadoraIMC") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Blue,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            BotonCalcularImc(
                onClick = {
                    val peso = pesoKg.trim().toDoubleOrNull()
                    val estatura = estaturaM.trim().toDoubleOrNull()

                    val datosValidos =
                        peso != null && estatura != null &&
                                peso > 0.0 && estatura > 0.0

                    if (!datosValidos) {
                        scope.launch { snackbarHostState.showSnackbar("Ingrese datos válidos") }
                        return@BotonCalcularImc
                    }

                    val imc = peso!! / (estatura!! * estatura)
                    val categoria = categoriaImc(imc)

                    resultado = ResultadoImcUi(
                        nombre = nombre.trim(),
                        imc = String.format("%.2f", imc),
                        categoria = categoria
                    )

                    scope.launch { snackbarHostState.showSnackbar("Cálculo realizado correctamente") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            FormularioImc(
                nombre = nombre,
                onNombreChange = { nombre = it },
                pesoKg = pesoKg,
                onPesoKgChange = { pesoKg = it },
                estaturaM = estaturaM,
                onEstaturaMChange = { estaturaM = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ResultadoImc(resultado = resultado)
        }
    }
}

/**
 * 2) FormularioImc()
 * - Muestra los tres campos de texto
 * - Recibe valores y callbacks
 * - No calcula nada
 */
@Composable
fun FormularioImc(
    nombre: String,
    onNombreChange: (String) -> Unit,
    pesoKg: String,
    onPesoKgChange: (String) -> Unit,
    estaturaM: String,
    onEstaturaMChange: (String) -> Unit
) {
    OutlinedTextField(
        value = nombre,
        onValueChange = onNombreChange,
        label = { Text("Nombre") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedTextField(
        value = pesoKg,
        onValueChange = onPesoKgChange,
        label = { Text("Peso (kg)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedTextField(
        value = estaturaM,
        onValueChange = onEstaturaMChange,
        label = { Text("Estatura (m)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * 3) ResultadoImc()
 * - Solo muestra resultados
 * - No contiene lógica de cálculo
 * - Formato obligatorio:
 *   Nombre: ___
 *   IMC: ___
 *   Categoría: ___
 */
@Composable
fun ResultadoImc(resultado: ResultadoImcUi) {
    Text(text = "Nombre: ${resultado.nombre}")
    Text(text = "IMC: ${resultado.imc}")
    Text(text = "Categoría: ${resultado.categoria}")
}

/**
 * 4) BotonCalcularImc()
 * - Encapsula el FloatingActionButton
 * - Recibe la acción por parámetro
 */
@Composable
fun BotonCalcularImc(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color.Blue,
        contentColor = Color.White
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Calcular IMC"
        )
    }
}

/** Modelo UI para mostrar (sin lógica) */
data class ResultadoImcUi(
    val nombre: String = "",
    val imc: String = "",
    val categoria: String = ""
)

/** Lógica (fuera del Composable de resultado) */
fun categoriaImc(imc: Double): String {
    return when {
        imc < 18.5 -> "Bajo peso"
        imc < 25.0 -> "Normal"
        imc < 30.0 -> "Sobrepeso"
        else -> "Obesidad"
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewImcScreen() {
    ImcScreen()
}