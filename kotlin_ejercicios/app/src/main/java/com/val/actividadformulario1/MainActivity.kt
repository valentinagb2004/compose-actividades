package com.`val`.actividadformulario1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.`val`.actividadformulario1.ui.theme.ActividadFormulario1Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ActividadFormulario1Theme {
                DatosBasicosApp()
            }
        }
    }
}

/** 1) Composable raíz de la pantalla */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatosBasicosApp() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Inputs
    var nombre by remember { mutableStateOf("") }
    var anioNacimiento by remember { mutableStateOf("") }
    var anioActual by remember { mutableStateOf("") }

    // Salida
    var resultado by remember { mutableStateOf(ResultadoDatos()) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = { BarraSuperior() },
        floatingActionButton = {
            BotonCalcular(
                onClick = {
                    val validacion = validarDatos(
                        nombre = nombre,
                        anioNacimiento = anioNacimiento,
                        anioActual = anioActual
                    )

                    if (validacion is Validacion.Error) {
                        scope.launch { snackbarHostState.showSnackbar(validacion.mensaje) }
                        return@BotonCalcular
                    }

                    val ok = validacion as Validacion.Ok
                    resultado = ResultadoDatos(
                        nombre = ok.nombre,
                        anioNacimiento = ok.nac.toString(),
                        anioActual = ok.act.toString(),
                        edad = (ok.act - ok.nac).toString()
                    )

                    scope.launch {
                        snackbarHostState.showSnackbar("Datos calculados correctamente")
                    }
                }
            )
        }
    ) { innerPadding ->
        ContenidoFormulario(
            modifier = Modifier.padding(innerPadding),
            nombre = nombre,
            onNombreChange = { nombre = it },
            anioNacimiento = anioNacimiento,
            onAnioNacimientoChange = { anioNacimiento = it },
            anioActual = anioActual,
            onAnioActualChange = { anioActual = it },
            resultado = resultado
        )
    }
}

/** 2) Top bar separada */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior() {
    TopAppBar(
        title = { Text("DatosBásicos") },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Blue,
            titleContentColor = Color.White
        )
    )
}

/** 3) Botón separado */
@Composable
fun BotonCalcular(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color.Blue,
        contentColor = Color.White
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Calcular"
        )
    }
}

/** 4) Contenido separado */
@Composable
fun ContenidoFormulario(
    modifier: Modifier = Modifier,
    nombre: String,
    onNombreChange: (String) -> Unit,
    anioNacimiento: String,
    onAnioNacimientoChange: (String) -> Unit,
    anioActual: String,
    onAnioActualChange: (String) -> Unit,
    resultado: ResultadoDatos
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        CampoTexto(
            value = nombre,
            onValueChange = onNombreChange,
            label = "Nombre",
            keyboardType = null
        )

        Espacio(8)

        CampoTexto(
            value = anioNacimiento,
            onValueChange = onAnioNacimientoChange,
            label = "Año de nacimiento",
            keyboardType = KeyboardType.Number
        )

        Espacio(8)

        CampoTexto(
            value = anioActual,
            onValueChange = onAnioActualChange,
            label = "Año actual",
            keyboardType = KeyboardType.Number
        )

        Espacio(16)

        ResultadoTexto(resultado = resultado)
    }
}

/** 5) Campo reusable */
@Composable
fun CampoTexto(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType?
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = if (keyboardType != null)
            KeyboardOptions(keyboardType = keyboardType)
        else
            KeyboardOptions.Default,
        modifier = Modifier.fillMaxWidth()
    )
}

/** 6) Espaciador */
@Composable
fun Espacio(dp: Int) {
    Spacer(modifier = Modifier.height(dp.dp))
}

/** 7) Resultado separado */
@Composable
fun ResultadoTexto(resultado: ResultadoDatos) {
    Text(
        text = "Nombre: ${resultado.nombre}   " +
                "Año de nacimiento: ${resultado.anioNacimiento}   " +
                "Año actual: ${resultado.anioActual}   " +
                "Edad: ${resultado.edad}"
    )
}

/** Modelo simple del resultado */
data class ResultadoDatos(
    val nombre: String = "",
    val anioNacimiento: String = "",
    val anioActual: String = "",
    val edad: String = ""
)

/** Validación limpia (para no meter lógica fea en UI) */
sealed class Validacion {
    data class Ok(val nombre: String, val nac: Int, val act: Int) : Validacion()
    data class Error(val mensaje: String) : Validacion()
}

fun validarDatos(nombre: String, anioNacimiento: String, anioActual: String): Validacion {
    val nombreTrim = nombre.trim()
    val nac = anioNacimiento.trim().toIntOrNull()
    val act = anioActual.trim().toIntOrNull()

    return when {
        nombreTrim.isEmpty() -> Validacion.Error("Ingrese el nombre")
        nac == null -> Validacion.Error("Año de nacimiento inválido")
        act == null -> Validacion.Error("Año actual inválido")
        act < nac -> Validacion.Error("El año actual no puede ser menor al de nacimiento")
        else -> Validacion.Ok(nombreTrim, nac, act)
    }
}