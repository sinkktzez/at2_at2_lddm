package com.fatec.at2_base

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class Carta(val id: Int, val nome: String, val tipo: String, val descricao: String)

@Serializable
data class NovaCarta(val nome: String, val tipo: String, val descricao: String)

val cartas = mutableListOf(
    Carta(1, "Liliana, Dreadhorde General", "Planeswalker", "Mestre necromante que convoca legiões de mortos-vivos."),
    Carta(2, "Nissa, Who Shakes the World", "Planeswalker", "Rakdos elemental que desperta a força latente da floresta."),
    Carta(3, "Forest Bear", "Criatura", "Bestial feroz do bosque ancestral.")
)
var proximoId = 4

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }

    routing {
        get("/cartas") {
            call.respond(cartas)
        }

        post("/cartas") {
            val novo = call.receive<NovaCarta>()
            val carta = Carta(
                id = proximoId++,
                nome = novo.nome,
                tipo = novo.tipo,
                descricao = novo.descricao
            )
            cartas.add(carta)
            call.respond(HttpStatusCode.Created, carta)
        }
    }
}
