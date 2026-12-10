package com.evis.repasoexamen

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Juego 3 en Raya. Es el mismo código que ya tenías en MainActivity,
 * solo que ahora está en su propia Activity para poder abrirlo desde el menú.
 */
class TresRayaActivity : AppCompatActivity() {

    private val tablero = IntArray(9)
    private var turno = 1
    private lateinit var tvJugador: TextView
    private lateinit var casillas: List<ImageView>

    private var juegoTerminado: Boolean = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.tres_raya)
        findViewById<android.view.View>(R.id.main)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
            inicializarVistas()
        }


    }


    private fun inicializarVistas() {
        tvJugador = findViewById(R.id.tvJugador)
        casillas=listOf(findViewById(R.id.ivCasilla00),
            findViewById(R.id.ivCasilla01),
            findViewById(R.id.ivCasilla02),
            findViewById(R.id.ivCasilla10),
            findViewById(R.id.ivCasilla11),
            findViewById(R.id.ivCasilla12),
            findViewById(R.id.ivCasilla20),
            findViewById(R.id.ivCasilla21),
            findViewById(R.id.ivCasilla22)
        )

        for (i in casillas.indices){
            casillas[i].setOnClickListener { alPulsarCasilla(i) }
        }
        initUI()
    }

    private fun alPulsarCasilla(i: Int) {
        if(juegoTerminado||tablero[i]!=0) {
            return
        }
        val jugadorActual=turno
        tablero[i]= jugadorActual
        val casilla = casillas[i]

        if(jugadorActual==1){


            casilla.setImageResource(R.drawable.outline_x_24)
            casilla.setBackgroundColor(getColor(R.color.color_jugador1))
            turno=2
            tvJugador.text = "Jugador 2"
        }else{

            casilla.setImageResource(R.drawable.outline_circle_24)
            casilla.setBackgroundColor(getColor(R.color.color_jugador2))
            turno=1
            tvJugador.text = "Jugador 1"
        }


        if(hayGanador(jugadorActual)){

            finalizarPartida("¡Ganó el Jugador $jugadorActual!")
            return
        }

        if(tableroLleno()){
           finalizarPartida("¡Empate!")
            return
        }

    }


    private fun tableroLleno(): Boolean{
        for(i in tablero){
            if(i==0) return false
        }
        return true
    }

    private fun hayGanador(jugador: Int): Boolean{
        return (tablero[0]==jugador && tablero[1]==jugador && tablero[2]==jugador ) ||
                (tablero[3]==jugador && tablero[4]==jugador && tablero[5]==jugador ) ||
                (tablero[6]==jugador && tablero[7]==jugador && tablero[8]==jugador ) ||
                (tablero[0]==jugador && tablero[3]==jugador && tablero[6]==jugador ) ||
                (tablero[1]==jugador && tablero[4]==jugador && tablero[7]==jugador ) ||
                (tablero[2]==jugador && tablero[5]==jugador && tablero[8]==jugador ) ||
                (tablero[0]==jugador && tablero[4]==jugador && tablero[8]==jugador ) ||
                (tablero[6]==jugador && tablero[4]==jugador && tablero[2]==jugador )

    }

    private fun finalizarPartida(mensaje: String){
        tvJugador.text= mensaje
        juegoTerminado=true

        if (turno==1) turno =2 else turno=1

        Handler(Looper.getMainLooper()).postDelayed({ initUI() }, 2000)
    }

    private fun reiniciarTableroLogico() {
        for (i in tablero.indices) {
            tablero[i] = 0
        }
        juegoTerminado = false
    }

    private fun initUI() {
        reiniciarTableroLogico()
        for (casilla in casillas) {
            casilla.setImageResource(0)
            casilla.setBackgroundColor(getColor(R.color.fondo_casilla))
        }
        tvJugador.text = "Jugador $turno"
    }

}
