import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.http.content.staticResources
import kotlinx.serialization.Serializable

@Serializable
data class Stock(val symbol: String, val price: Double)

fun main() {
    embeddedServer(Netty, port = 8080) {
        module()
    }.start(wait = true)
}

fun Application.module() {

    install(ContentNegotiation) {
        json()
    }

    routing {

        get("/") {
            call.respondText("Server is online at Lehman College.")
        }

        get("/greet/{name}") {
            val name = call.parameters["name"] ?: "Guest"
            call.respondText("Hello, $name! Welcome to CMP 269.")
        }

        val grades = mapOf("123" to 95, "456" to 82)

        get("/grade/{studentId}") {
            val studentId = call.parameters["studentId"]
            val grade = studentId?.let { grades[it] }

            if (grade != null) {
                call.respondText("Student $studentId has grade $grade")
            } else {
                call.respondText(
                    "Student not found",
                    status = HttpStatusCode.NotFound
                )
            }
        }

        staticResources("/static", "static")

        get("/api/stock/{symbol}") {
            val symbol = call.parameters["symbol"] ?: "UNKNOWN"
            val stock = Stock(symbol, 150.25)
            call.respond(stock)
        }
    }
}