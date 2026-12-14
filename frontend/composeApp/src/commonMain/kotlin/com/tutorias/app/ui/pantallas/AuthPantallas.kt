package com.tutorias.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tutorias.app.data.ValidadorPassword
import com.tutorias.app.ui.Iconos
import com.tutorias.app.ui.theme.Indigo
import com.tutorias.app.ui.theme.Rojo
import com.tutorias.app.viewmodel.AuthViewModel

/** Fondo y tarjeta centrada: se ve bien en el celular y en una pantalla ancha de navegador. */
@Composable
private fun MarcoAuth(contenido: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Indigo, Color(0xFF312E81))))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) { Icon(Iconos.Materias, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp)) }
            Spacer(Modifier.height(12.dp))
            Text("Tutorías", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text("Agenda asesorías con tus profesores", color = Color.White.copy(alpha = 0.8f))
            Spacer(Modifier.height(24.dp))
            Card(
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    contenido()
                }
            }
        }
    }
}

@Composable
fun LoginPantalla(
    alEntrar: () -> Unit,
    irARegistro: () -> Unit,
    vm: AuthViewModel = viewModel(key = "login") { AuthViewModel() },
) {
    val estado by vm.estado.collectAsState()

    MarcoAuth {
        Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = estado.correo,
            onValueChange = vm::onCorreo,
            label = { Text("Correo") },
            leadingIcon = { Icon(Iconos.Correo, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = estado.password,
            onValueChange = vm::onPassword,
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )
        estado.error?.let { Text(it, color = Rojo, style = MaterialTheme.typography.bodySmall) }
        Button(
            onClick = { vm.login(alEntrar) },
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
            if (estado.cargando) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Entrar")
        }
        TextButton(onClick = irARegistro, modifier = Modifier.fillMaxWidth()) {
            Text("¿No tienes cuenta? Regístrate")
        }
        Text(
            "Demo: alumno@demo.com / 123456",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun RegistroPantalla(
    alEntrar: () -> Unit,
    alRegresar: () -> Unit,
    vm: AuthViewModel = viewModel(key = "registro") { AuthViewModel() },
) {
    val estado by vm.estado.collectAsState()

    MarcoAuth {
        Text("Crear cuenta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = estado.nombre, onValueChange = vm::onNombre,
            label = { Text("Nombre completo *") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = estado.correo, onValueChange = vm::onCorreo,
            label = { Text("Correo *") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        OutlinedTextField(
            value = estado.password, onValueChange = vm::onPassword,
            label = { Text("Contraseña *") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            supportingText = { Text(ValidadorPassword.REGLAS) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )
        OutlinedTextField(
            value = estado.matricula, onValueChange = vm::onMatricula,
            label = { Text("Matrícula") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = estado.carrera, onValueChange = vm::onCarrera,
            label = { Text("Carrera") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        estado.error?.let { Text(it, color = Rojo, style = MaterialTheme.typography.bodySmall) }
        Button(
            onClick = { vm.registrar(alEntrar) },
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
            if (estado.cargando) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Registrarme")
        }
        TextButton(onClick = alRegresar, modifier = Modifier.fillMaxWidth()) {
            Text("Ya tengo cuenta")
        }
    }
}
