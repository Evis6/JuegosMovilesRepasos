package com.evis.repasoexamen

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Pantalla principal: un menú con un botón para cada juego.
 * Cada juego está en su propia Activity (TresRayaActivity, MemoryActivity...).
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.menu)

        // Este bloque ya lo usabas: quita el padding de las barras del sistema.
        findViewById<View>(R.id.main)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // Intent + startActivity: sirven para abrir otra Activity (otra pantalla).
        // Intent(this, ClaseDestino::class.java) indica a qué pantalla quieres ir.
        findViewById<Button>(R.id.btnTresRaya).setOnClickListener {
            startActivity(Intent(this, TresRayaActivity::class.java))
        }

        findViewById<Button>(R.id.btnMemory).setOnClickListener {
            startActivity(Intent(this, MemoryActivity::class.java))
        }

        findViewById<Button>(R.id.btnDotHunter).setOnClickListener {
            startActivity(Intent(this, DotHunterActivity::class.java))
        }

        findViewById<Button>(R.id.btnRepasoColores).setOnClickListener {
            startActivity(Intent(this, RepasoColoresActivity::class.java))
        }

        findViewById<Button>(R.id.btnPixelArt).setOnClickListener {
            startActivity(Intent(this, PixelArtActivity::class.java))
        }
    }
}
