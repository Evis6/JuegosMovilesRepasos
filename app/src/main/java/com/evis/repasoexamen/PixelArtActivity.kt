package com.evis.repasoexamen

import android.app.Dialog
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * PIXEL ART 5 x 10.
 *
 * - El tablero tiene 50 casillas (5 columnas x 10 filas) creadas en un bucle.
 * - Al pulsar una casilla se abre un diálogo con la paleta de colores.
 * - Al elegir un color, esa casilla se pinta.
 * - El botón LIMPIAR devuelve todas las casillas a su color inicial.
 *
 * Todo se construye con LinearLayouts anidados (sin GridLayout):
 *   tablero (vertical) -> 10 filas (horizontales) -> 5 casillas cada una.
 */
class PixelArtActivity : AppCompatActivity() {

    private lateinit var tablero: LinearLayout

    // Guardamos las 50 casillas para poder limpiarlas todas de golpe.
    private val casillas = mutableListOf<View>()

    // Paleta de colores del diálogo (todos están en colors.xml).
    private val paleta = intArrayOf(
        R.color.pixel_blanco, R.color.pixel_negro, R.color.pixel_rojo,
        R.color.pixel_naranja, R.color.pixel_amarillo, R.color.pixel_verde,
        R.color.pixel_cian, R.color.pixel_azul, R.color.pixel_violeta,
        R.color.pixel_gris, R.color.pixel_marron, R.color.pixel_rosa
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.pixel_art)

        // Quita el padding de las barras del sistema (igual que en el menú).
        findViewById<View>(R.id.pixelRoot)?.let { root ->
            ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        tablero = findViewById(R.id.tablero)

        crearTablero()

        // Botón para borrar todo lo pintado.
        findViewById<View>(R.id.btnLimpiar).setOnClickListener {
            casillas.forEach { it.setBackgroundColor(getColor(R.color.pixel_vacio)) }
        }
    }

    /**
     * Crea las 50 casillas y las añade al tablero.
     *
     * NUEVO: una vista también se puede crear en Kotlin, sin XML:
     *   View(this) crea un rectángulo vacío.
     * Y se puede montar una fila con LinearLayout + addView.
     */
    private fun crearTablero() {
        val lado = dp(50) // tamaño de cada casilla en píxeles

        // 10 filas
        for (fila in 1..10) {
            // Cada fila es un LinearLayout HORIZONTAL
            val filaLayout = LinearLayout(this)
            filaLayout.orientation = LinearLayout.HORIZONTAL

            // 5 casillas por fila
            for (columna in 1..5) {
                val casilla = View(this)
                casilla.setBackgroundColor(getColor(R.color.pixel_vacio))

                // LinearLayout.LayoutParams = tamaño y márgenes DENTRO de su padre.
                // Los márgenes de 2dp dejan ver el fondo oscuro -> efecto de cuadrícula.
                val params = LinearLayout.LayoutParams(lado, lado)
                params.setMargins(dp(2), dp(2), dp(2), dp(2))
                casilla.layoutParams = params

                // Cada casilla abre la paleta y se pinta a sí misma.
                casilla.setOnClickListener { abrirPaleta(casilla) }

                // addView mete la vista dentro de su LinearLayout.
                filaLayout.addView(casilla)
                casillas.add(casilla)
            }

            // La fila completa se añade al tablero vertical.
            tablero.addView(filaLayout)
        }
    }

    /**
     * Abre el diálogo de colores.
     * @param casilla la casilla que se va a pintar.
     */
    private fun abrirPaleta(casilla: View) {
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_paleta)
        dialogo.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val contenedor = dialogo.findViewById<LinearLayout>(R.id.contenedorColores)

        // La paleta se monta igual que el tablero: filas de 4 colores.
        var indice = 0
        for (fila in 1..3) {
            val filaLayout = LinearLayout(this)
            filaLayout.orientation = LinearLayout.HORIZONTAL

            for (columna in 1..4) {
                if (indice >= paleta.size) break

                val color = getColor(paleta[indice])
                indice++

                val muestra = View(this)

                // GradientDrawable = dibujo hecho en código (un rectángulo).
                // Le ponemos el color de relleno y un borde negro fino para que
                // se vea también el color blanco sobre el fondo blanco.
                val forma = GradientDrawable()
                forma.setColor(color)
                forma.setStroke(dp(1), getColor(R.color.pixel_borde))
                muestra.background = forma

                val params = LinearLayout.LayoutParams(dp(52), dp(52))
                params.setMargins(dp(4), dp(4), dp(4), dp(4))
                muestra.layoutParams = params

                // Al tocar una muestra: pinta la casilla y cierra el diálogo.
                muestra.setOnClickListener {
                    casilla.setBackgroundColor(color)
                    dialogo.dismiss()
                }

                filaLayout.addView(muestra)
            }

            contenedor.addView(filaLayout)
        }

        dialogo.show()

        // Ancho fijo de 300dp para que la paleta se vea como una ventana.
        dialogo.window?.setLayout(dp(300), WindowManager.LayoutParams.WRAP_CONTENT)
    }

    /**
     * Convierte dp a píxeles.
     * displayMetrics.density = píxeles que ocupa 1dp en esta pantalla
     * (por ejemplo 2.6 en un móvil de alta densidad).
     */
    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()
}
