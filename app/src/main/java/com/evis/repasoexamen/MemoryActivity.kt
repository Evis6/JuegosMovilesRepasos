package com.evis.repasoexamen

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Juego Memory.
 *
 * Reglas:
 *  - Al empezar se ve el diseño con todas las cartas 2 segundos.
 *  - Luego se ocultan todas y se juega.
 *  - Se pulsa una carta, se muestra; si se vuelve a pulsar la misma, no pasa nada.
 *  - Al pulsar una segunda carta:
 *      · Si son pareja -> acierto (se quedan visibles) y se sigue jugando.
 *      · Si no son pareja -> se ocultan las dos y se sigue jugando.
 *  - Con las 6 parejas acertadas se muestra "Victory!".
 */
class MemoryActivity : AppCompatActivity() {

    // Imagen de cada carta (6 parejas repartidas en 12 casillas).
    // El orden coincide con ivCarta00 ... ivCarta11 del layout.
    private val iconos = intArrayOf(
        R.drawable.outline_anchor_24,
        R.drawable.outline_arrow_circle_up_24,
        R.drawable.outline_arrow_circle_down_24,
        R.drawable.outline_arrow_circle_left_24,
        R.drawable.outline_arrow_circle_right_24,
        R.drawable.outline_x_24,
        R.drawable.outline_x_24,
        R.drawable.outline_arrow_circle_right_24,
        R.drawable.outline_arrow_circle_left_24,
        R.drawable.outline_arrow_circle_down_24,
        R.drawable.outline_arrow_circle_up_24,
        R.drawable.outline_anchor_24
    )

    // Color de fondo de cada carta cuando está descubierta.
    private val fondos = intArrayOf(
        R.color.memory_carta_teal,
        R.color.memory_carta_rojo,
        R.color.memory_carta_verde,
        R.color.memory_carta_amarillo,
        R.color.memory_carta_azul,
        R.color.memory_carta_celeste,
        R.color.memory_carta_celeste,
        R.color.memory_carta_azul,
        R.color.memory_carta_amarillo,
        R.color.memory_carta_verde,
        R.color.memory_carta_rojo,
        R.color.memory_carta_teal
    )

    private lateinit var tvPrueba: TextView
    private lateinit var imagenes: List<ImageView>

    private var primera = -1          // índice de la primera carta pulsada (-1 = ninguna)
    private var aciertos = 0
    private var juegoTerminado = false
    private var bloqueado = false     // true mientras se ocultan dos cartas que no son pareja

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.memory)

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
        tvPrueba = findViewById(R.id.tvPrueba)

        imagenes = listOf(
            findViewById(R.id.ivCarta00),
            findViewById(R.id.ivCarta01),
            findViewById(R.id.ivCarta02),
            findViewById(R.id.ivCarta03),
            findViewById(R.id.ivCarta04),
            findViewById(R.id.ivCarta05),
            findViewById(R.id.ivCarta06),
            findViewById(R.id.ivCarta07),
            findViewById(R.id.ivCarta08),
            findViewById(R.id.ivCarta09),
            findViewById(R.id.ivCarta10),
            findViewById(R.id.ivCarta11)
        )

        for (i in imagenes.indices) {
            imagenes[i].setOnClickListener { alPulsarCarta(i) }
        }

        initUI()
    }

    // Muestra el diseño inicial durante 2 segundos y luego empieza la partida.
    private fun initUI() {
        aciertos = 0
        primera = -1
        juegoTerminado = true   // mientras se ve el diseño no se puede pulsar
        bloqueado = false

        tvPrueba.text = ""
        tvPrueba.visibility = View.INVISIBLE

        for (i in imagenes.indices) {
            mostrarCarta(i)
        }

        Handler(Looper.getMainLooper()).postDelayed({ resetUI() }, 2000)
    }

    // Oculta todas las cartas y deja el color de fondo del título.
    private fun resetUI() {
        for (i in imagenes.indices) {
            ocultarCarta(i)
        }

        primera = -1
        juegoTerminado = false
        bloqueado = false
    }

    // Descubre una carta: pone su imagen y su color de fondo.
    private fun mostrarCarta(i: Int) {
        imagenes[i].setImageResource(iconos[i])
        imagenes[i].setBackgroundColor(getColor(fondos[i]))
    }

    // Vuelve a ocultar una carta.
    private fun ocultarCarta(i: Int) {
        imagenes[i].setImageResource(0)
        imagenes[i].setBackgroundColor(getColor(R.color.memory_titulo_fondo))
    }

    private fun alPulsarCarta(i: Int) {
        if (juegoTerminado || bloqueado) {
            return
        }

        // Si la carta ya está descubierta (incluida la misma que acabas de pulsar),
        // no se hace nada. drawable es null cuando la carta está oculta.
        if (imagenes[i].drawable != null) {
            return
        }

        mostrarCarta(i)

        // Primera carta del turno: solo se guarda y se espera a la segunda.
        if (primera == -1) {
            primera = i
            return
        }

        // Segunda carta: se compara con la primera.
        if (iconos[primera] == iconos[i]) {
            // Acierto: la pareja se queda visible y se sigue jugando.
            aciertos++
            primera = -1

            if (aciertos == 6) {
                terminarJuego("Victory!")
            }
        } else {
            // Fallo: se ocultan las dos cartas y se sigue jugando.
            bloqueado = true
            val primeraCarta = primera
            val segundaCarta = i

            Handler(Looper.getMainLooper()).postDelayed({
                ocultarCarta(primeraCarta)
                ocultarCarta(segundaCarta)
                primera = -1
                bloqueado = false
            }, 800)
        }
    }

    private fun terminarJuego(mensaje: String) {
        juegoTerminado = true
        tvPrueba.text = mensaje
        tvPrueba.visibility = View.VISIBLE

        // Tras 2 segundos se reinicia el juego (primero se ve el diseño 2 segundos).
        Handler(Looper.getMainLooper()).postDelayed({ initUI() }, 2000)
    }
}
