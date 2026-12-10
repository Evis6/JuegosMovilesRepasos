package com.evis.repasoexamen

import android.app.Dialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * REPASO 1ª EVALUACIÓN: mosaico de TextViews de colores.
 *
 * Funcionamiento:
 *  1. Cada TextView del mosaico tiene un click que abre el diálogo de colores.
 *  2. El diálogo muestra una lista de colores (RadioGroup, solo uno seleccionable).
 *  3. Al pulsar "Aplicar color", el TextView DESDE EL QUE SE ABRIÓ cambia su fondo
 *     al color elegido, su texto al nombre de ese color y el color de la letra
 *     a negro o blanco según el contraste.
 */
class RepasoColoresActivity : AppCompatActivity() {

    // Todas las celdas del mosaico. Se rellenan en onCreate con findViewById.
    private lateinit var celdas: List<TextView>

    // Guarda la celda que abrió el diálogo (para saber a quién aplicar el color).
    private lateinit var celdaPulsada: TextView

    // Opciones del diálogo. Cada posición relaciona:
    //   idsOpciones[i]     -> RadioButton
    //   coloresOpciones[i] -> color de colors.xml
    //   nombresOpciones[i] -> texto de strings.xml
    private val idsOpciones = intArrayOf(
        R.id.rbBlanco, R.id.rbRojo, R.id.rbNaranja, R.id.rbAmarillo, R.id.rbVerde,
        R.id.rbCian, R.id.rbGris, R.id.rbAzul, R.id.rbVioleta, R.id.rbNegro
    )
    private val coloresOpciones = intArrayOf(
        R.color.repaso_blanco, R.color.repaso_rojo, R.color.repaso_naranja,
        R.color.repaso_amarillo, R.color.repaso_verde, R.color.repaso_cian,
        R.color.repaso_gris, R.color.repaso_azul, R.color.repaso_violeta,
        R.color.repaso_negro
    )
    private val nombresOpciones = intArrayOf(
        R.string.c_blanco, R.string.c_rojo, R.string.c_naranja, R.string.c_amarillo,
        R.string.c_verde, R.string.c_cian, R.string.c_gris, R.string.c_azul,
        R.string.c_violeta, R.string.c_negro
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.repaso_colores)

        // Quita el padding de las barras del sistema (igual que en el menú).
        findViewById<View>(R.id.repasoRoot)?.let { root ->
            ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // Recogemos las 10 celdas por su id.
        celdas = listOf(
            R.id.tvBlanco, R.id.tvRojo, R.id.tvNaranja, R.id.tvAmarillo, R.id.tvVerde,
            R.id.tvCian, R.id.tvGris, R.id.tvAzul, R.id.tvVioleta, R.id.tvNegro
        ).map { findViewById<TextView>(it) }

        // a cada TextView le ponemos el mismo click: abrir el diálogo.
        celdas.forEach { celda ->
            celda.setOnClickListener { abrirDialogo(celda) }
        }
    }

    /**
     * Crea y muestra el diálogo de colores.
     * @param celda el TextView que ha recibido el click (el que cambiará de color).
     */
    private fun abrirDialogo(celda: TextView) {
        celdaPulsada = celda

        // Dialog = ventana flotante por encima de la Activity.
        // setContentView carga el layout dialog_color.xml dentro del diálogo.
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_color)
        dialogo.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val grupo = dialogo.findViewById<RadioGroup>(R.id.rgColores)

        // El primer elemento aparece seleccionado por defecto.
        grupo.check(idsOpciones[0])

        // Cada botón de radio se pinta con su color correspondiente.
        idsOpciones.forEachIndexed { indice, idRadio ->
            dialogo.findViewById<RadioButton>(idRadio).buttonTintList =
                ColorStateList.valueOf(getColor(coloresOpciones[indice]))
        }

        // CardView "Aplicar color": lee la opción marcada, aplica el color y cierra.
        dialogo.findViewById<CardView>(R.id.cvAplicarColor).setOnClickListener {
            // checkedRadioButtonId devuelve el id del RadioButton marcado (-1 si ninguno).
            val indice = idsOpciones.indexOf(grupo.checkedRadioButtonId)
            if (indice >= 0) {
                aplicarColor(
                    getColor(coloresOpciones[indice]),
                    getString(nombresOpciones[indice])
                )
            }
            dialogo.dismiss() // cerrar el diálogo
        }

        dialogo.show()

        // Un Dialog normal se ajusta al contenido; le damos un ancho cómodo
        // (340dp) para que se vea como una ventana y no como una franja.
        val anchoDp = (340 * resources.displayMetrics.density).toInt()
        dialogo.window?.setLayout(anchoDp, WindowManager.LayoutParams.WRAP_CONTENT)
    }

    /**
     * Cambia el fondo de la celda pulsada, su texto (el nombre del nuevo color)
     * y pone el color del texto en negro o blanco según el brillo del fondo.
     */
    private fun aplicarColor(color: Int, nombre: String) {
        celdaPulsada.setBackgroundColor(color)
        celdaPulsada.text = nombre

        // Color.luminance() devuelve el brillo del color entre 0 (negro) y 1 (blanco).
        val fondoClaro = Color.luminance(color) > 0.5
        celdaPulsada.setTextColor(
            getColor(if (fondoClaro) R.color.repaso_negro else R.color.repaso_blanco)
        )
    }
}
