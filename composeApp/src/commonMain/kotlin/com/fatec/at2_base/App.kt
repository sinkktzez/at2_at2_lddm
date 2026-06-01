package com.fatec.at2_base

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import androidx.compose.foundation.shape.RoundedCornerShape

@Serializable
data class Carta(val id: Int, val nome: String, val tipo: String, val descricao: String)

@Serializable
data class NovaCarta(val nome: String, val tipo: String, val descricao: String)

val client = HttpClient {
    install(ContentNegotiation) { json() }
}

const val BASE_URL = "http://10.0.2.2:8080"

val tipos = listOf(
    "Criatura",
    "Feitiço",
    "Encantamento",
    "Artefato",
    "Planeswalker",
    "Terreno",
    "Instantâneo",
    "Outra"
)
val cardShape = RoundedCornerShape(16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF274018),
            secondary = Color(0xFFB98540),
            background = Color(0xFF0E0D0B),
            surface = Color(0xFF1F1A16),
            onPrimary = Color(0xFFF6E5B8),
            onSecondary = Color(0xFF1F1B10),
            onBackground = Color(0xFFE7DCC2),
            onSurface = Color(0xFFE7DAC2),
            error = Color(0xFFCF6679)
        )
    ) {
        var cartas by remember { mutableStateOf<List<Carta>>(emptyList()) }
        var nome by remember { mutableStateOf("") }
        var tipo by remember { mutableStateOf(tipos[0]) }
        var descricao by remember { mutableStateOf("") }
        var mensagem by remember { mutableStateOf("") }
        var mensagemErro by remember { mutableStateOf(false) }
        var expandido by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        fun carregar() {
            scope.launch {
                try {
                    cartas = client.get("$BASE_URL/cartas").body()
                    mensagem = ""
                } catch (e: Exception) {
                    mensagem = "Erro ao carregar cartas"
                    mensagemErro = true
                }
            }
        }

        LaunchedEffect(Unit) { carregar() }

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Magic: The Gathering",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color(0xFF2F2419),
                        titleContentColor = Color(0xFFF6E5B8)
                    )
                )
            },
            containerColor = Color(0xFF0E0D0B)
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { Spacer(Modifier.height(14.dp)) }

                item {
                    Card(
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A231D)),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text(
                                "Cadastrar Carta",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFF6E5B8)
                            )
                            Spacer(Modifier.height(14.dp))

                            OutlinedTextField(
                                value = nome,
                                onValueChange = { nome = it },
                                label = { Text("Nome da carta") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    textColor = Color(0xFFE7DCC2),
                                    cursorColor = Color(0xFFB98540),
                                    focusedBorderColor = Color(0xFFB98540),
                                    unfocusedBorderColor = Color(0xFF5A503F),
                                    focusedLabelColor = Color(0xFFF6E5B8),
                                    unfocusedLabelColor = Color(0xFFB8A689)
                                )
                            )
                            Spacer(Modifier.height(12.dp))

                            ExposedDropdownMenuBox(
                                expanded = expandido,
                                onExpandedChange = { expandido = !expandido }
                            ) {
                                OutlinedTextField(
                                    value = tipo,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Tipo da carta") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandido) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(
                                        textColor = Color(0xFFE7DCC2),
                                        cursorColor = Color(0xFFB98540),
                                        focusedBorderColor = Color(0xFFB98540),
                                        unfocusedBorderColor = Color(0xFF5A503F),
                                        focusedLabelColor = Color(0xFFF6E5B8),
                                        unfocusedLabelColor = Color(0xFFB8A689)
                                    )
                                )
                                ExposedDropdownMenu(
                                    expanded = expandido,
                                    onDismissRequest = { expandido = false }
                                ) {
                                    tipos.forEach { t ->
                                        DropdownMenuItem(
                                            text = { Text(t) },
                                            onClick = {
                                                tipo = t
                                                expandido = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = descricao,
                                onValueChange = { descricao = it },
                                label = { Text("Descrição da carta") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                maxLines = 4,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    textColor = Color(0xFFE7DCC2),
                                    cursorColor = Color(0xFFB98540),
                                    focusedBorderColor = Color(0xFFB98540),
                                    unfocusedBorderColor = Color(0xFF5A503F),
                                    focusedLabelColor = Color(0xFFF6E5B8),
                                    unfocusedLabelColor = Color(0xFFB8A689)
                                )
                            )
                            Spacer(Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (nome.isBlank()) {
                                        mensagem = "Preencha o nome da carta."
                                        mensagemErro = true
                                        return@Button
                                    }
                                    scope.launch {
                                        try {
                                            client.post("$BASE_URL/cartas") {
                                                contentType(ContentType.Application.Json)
                                                setBody(NovaCarta(nome, tipo, descricao))
                                            }
                                            nome = ""
                                            descricao = ""
                                            mensagem = "✓ Carta adicionada ao deck!"
                                            mensagemErro = false
                                            carregar()
                                        } catch (e: Exception) {
                                            mensagem = "Erro ao adicionar carta: ${e.message}"
                                            mensagemErro = true
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB98540))
                            ) {
                                Text("Adicionar ao deck", color = Color(0xFF1F170F))
                            }

                            if (mensagem.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    mensagem,
                                    color = if (mensagemErro) MaterialTheme.colorScheme.error else Color(0xFFB8A689)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Cartas do deck (${cartas.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFF6E5B8)
                    )
                }

                items(cartas) { carta ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2721)),
                        elevation = CardDefaults.cardElevation(5.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                carta.nome,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFF6E5B8)
                            )
                            Text(
                                carta.tipo,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB98540)
                            )
                            if (carta.descricao.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    carta.descricao,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD7C7AA)
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(18.dp)) }
            }
        }
    }
}
