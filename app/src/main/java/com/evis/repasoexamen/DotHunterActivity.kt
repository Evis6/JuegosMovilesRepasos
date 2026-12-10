package com.evis.repasoexamen

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Dot Hunter (ejercicio del examen).
 *
 * El tablero tiene 5 filas x 3 columnas = 15 casillas.
 * Cada casilla se guarda como un número del 0 al 14:
 *   fila    = numero / 3
 *   columna = numero % 3
 * Así no hace falta una matriz de dos dimensiones.
 */
class DotHunterActivity : AppCompatActivity() {

    private var cazador = 0
    private var presa = 0
    private var obstaculo = 0
    private var puntos = 0
    private var juegoTerminado = false

    private lateinit var tvMessage: TextView
    private lateinit var tvScore: TextView
    private lateinit var casillasExterior: List<CardView>
    private lateinit var casillasInterior: List<CardView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.examen_prueba2025)

        findViewById<View>(R.id.main)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        inicializarVistas()
    }

    private fun inicializarVistas() {
        tvMessage = findViewById(R.id.tvMessage)
        tvScore = findViewById(R.id.tvScore)

        // Para cada casilla guardamos el CardView de fuera y el de dentro,
        // porque cada uno tiene que cambiar de color por separado.
        casillasExterior = listOf(
            findViewById(R.id.casilla00), findViewById(R.id.casilla01), findViewById(R.id.casilla02),
            findViewById(R.id.casilla10), findViewById(R.id.casilla11), findViewById(R.id.casilla12),
            findViewById(R.id.casilla20), findViewById(R.id.casilla21), findViewById(R.id.casilla22),
            findViewById(R.id.casilla30), findViewById(R.id.casilla31), findViewById(R.id.casilla32),
            findViewById(R.id.casilla40), findViewById(R.id.casilla41), findViewById(R.id.casilla42)
        )

        casillasInterior = listOf(
            findViewById(R.id.casilla00dentro), findViewById(R.id.casilla01dentro), findViewById(R.id.casilla02dentro),
            findViewById(R.id.casilla10dentro), findViewById(R.id.casilla11dentro), findViewById(R.id.casilla12dentro),
            findViewById(R.id.casilla20dentro), findViewById(R.id.casilla21dentro), findViewById(R.id.casilla22dentro),
            findViewById(R.id.casilla30dentro), findViewById(R.id.casilla31dentro), findViewById(R.id.casilla32dentro),
            findViewById(R.id.casilla40dentro), findViewById(R.id.casilla41dentro), findViewById(R.id.casilla42dentro)
        )

        // Cada flecha llama a mover() con el cambio de fila y columna.
        // Arriba = fila -1, abajo = fila +1, izquierda = columna -1, derecha = columna +1.
        findViewById<ImageView>(R.id.btnUp).setOnClickListener { mover(-1, 0) }
        findViewById<ImageView>(R.id.btnDown).setOnClickListener { mover(1, 0) }
        findViewById<ImageView>(R.id.btnLeft).setOnClickListener { mover(0, -1) }
        findViewById<ImageView>(R.id.btnRight).setOnClickListener { mover(0, 1) }

        initUI()
    }

    // Estado inicial de la partida.
    private fun initUI() {
        juegoTerminado = false
        puntos = 0
        cazador = 0          // esquina superior izquierda
        presa = 0
        obstaculo = 0
        colocarPresaYObstaculo()
        pintarTablero()

        // getString() lee un texto del archivo strings.xml (es lo que pide el examen).
        tvMessage.setTextColor(getColor(R.color.white))
        tvScore.setTextColor(getColor(R.color.white))
        tvMessage.text = getString(R.string.initial_message1)
        tvScore.text = getString(R.string.initial_message2)

        // A los 4 segundos se muestran los textos de juego.
        // Handler + Looper ya los usabas en el 3 en raya: ejecuta el código después de X milisegundos.
        // El if evita que este texto pise un mensaje de victoria/derrota si la partida acaba antes.
        Handler(Looper.getMainLooper()).postDelayed({
            if (!juegoTerminado) {
                tvMessage.text = "Don't crash with green circles!"
                // Se usa $puntos (no un 0 fijo) por si ya ha cazado algo antes de los 4 segundos.
                tvScore.text = "Score: $puntos"
            }
        }, 4000)
    }

    // (0..14).random() devuelve un número aleatorio entre 0 y 14 (ambos incluidos).
    private fun posicionAleatoria(): Int {
        return (0..14).random()
    }

    // Coloca la presa y el obstáculo en casillas distintas a las ya ocupadas.
    private fun colocarPresaYObstaculo() {
        val obstaculoAnterior = obstaculo

        // do { ... } while: repite hasta que la condición deje de cumplirse.
        do {
            presa = posicionAleatoria()
        } while (presa == cazador || presa == obstaculo)

        do {
            obstaculo = posicionAleatoria()
        } while (obstaculo == cazador || obstaculo == presa || obstaculo == obstaculoAnterior)
    }

    private fun mover(cambioFila: Int, cambioColumna: Int) {
        if (juegoTerminado) {
            return
        }

        val fila = cazador / 3
        val columna = cazador % 3
        val nuevaFila = fila + cambioFila
        val nuevaColumna = columna + cambioColumna

        // Filtro para no salir del tablero: 5 filas (0..4) y 3 columnas (0..2).
        if (nuevaFila < 0 || nuevaFila > 4 || nuevaColumna < 0 || nuevaColumna > 2) {
            return
        }

        cazador = nuevaFila * 3 + nuevaColumna

        // Derrota: el cazador ha chocado con el obstáculo.
        if (cazador == obstaculo) {
            pintarTablero()
            terminarJuego("You lose!", "You crashed! Score: $puntos")
            return
        }

        // Si el cazador cae sobre la presa, suma un punto.
        if (cazador == presa) {
            puntos++
            tvScore.text = "Score: $puntos"

            // Victoria al llegar a 10 puntos.
            if (puntos == 10) {
                pintarTablero()
                terminarJuego("You win!", "You reached 10 points\nCongratulations!")
                return
            }

            // La presa y el obstáculo se mueven a otras casillas.
            colocarPresaYObstaculo()
        }

        pintarTablero()
    }

    private fun terminarJuego(mensaje: String, textoPuntos: String) {
        juegoTerminado = true
        tvMessage.text = mensaje
        tvScore.text = textoPuntos

        // Cambia el color del texto: verde si ganas, rojo si pierdes.
        if (mensaje == "You win!") {
            tvMessage.setTextColor(getColor(R.color.verde_ganar))
        } else {
            tvMessage.setTextColor(getColor(R.color.rojo_perder))
        }

        // A los 3 segundos se reinicia la interfaz (como indica el enunciado).
        Handler(Looper.getMainLooper()).postDelayed({ initUI() }, 3000)
    }

    // Pinta las 15 casillas según el estado del juego.
    private fun pintarTablero() {
        for (i in 0 until 15) {
            // when es como una cadena de if/else pero más corta.
            when (i) {
                cazador -> {
                    // Cazador: círculo exterior rojo y centro blanco.
                    // setCardBackgroundColor() es el método de CardView para cambiar su fondo
                    // (android:background no funciona bien en un CardView).
                    casillasExterior[i].setCardBackgroundColor(getColor(R.color.Background_title))
                    casillasInterior[i].setCardBackgroundColor(getColor(R.color.white))
                }

                presa -> {
                    // Presa: exterior del color del tablero (no se ve) y centro negro.
                    casillasExterior[i].setCardBackgroundColor(getColor(R.color.background_tablero))
                    casillasInterior[i].setCardBackgroundColor(getColor(R.color.black))
                }

                obstaculo -> {
                    // Obstáculo: exterior verde claro y centro verde oscuro.
                    casillasExterior[i].setCardBackgroundColor(getColor(R.color.obstaculo_fondo))
                    casillasInterior[i].setCardBackgroundColor(getColor(R.color.obstaculo_centro))
                }

                else -> {
                    // Casilla vacía: los dos círculos del mismo color.
                    casillasExterior[i].setCardBackgroundColor(getColor(R.color.casilla_fondo))
                    casillasInterior[i].setCardBackgroundColor(getColor(R.color.casilla_fondo))
                }
            }
        }
    }
}
