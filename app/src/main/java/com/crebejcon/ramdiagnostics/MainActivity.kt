package com.crebejcon.ramdiagnostics

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 12, 18)
    private val panel = Color.rgb(27, 25, 38)
    private val accent = Color.rgb(157, 105, 255)
    private lateinit var imagePreview: ImageView
    private lateinit var imageInfo: TextView
    private lateinit var deviceInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshDiagnostics()
    }

    @Deprecated("Using the platform document picker for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICK_IMAGE_REQUEST || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            contentResolver.openInputStream(uri)?.use { stream ->
                val bitmap = BitmapFactory.decodeStream(stream)
                if (bitmap == null) {
                    Toast.makeText(this, "Não foi possível abrir essa imagem.", Toast.LENGTH_SHORT).show()
                } else {
                    imagePreview.setImageBitmap(bitmap)
                    imageInfo.text = "Imagem carregada\nResolução: ${bitmap.width} × ${bitmap.height}\nFormato: imagem local"
                }
            } ?: run {
                imageInfo.text = "Não foi possível acessar o arquivo selecionado."
            }
        } catch (e: Exception) {
            imageInfo.text = "Falha ao abrir imagem: ${e.localizedMessage ?: "erro desconhecido"}"
        }
    }

    private fun buildScreen() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { addView(content) }
        setContentView(scroll)

        content.addView(label("REAL CITY", 13, accent, true))
        content.addView(label("DIAGNOSTICS", 27, Color.WHITE, true))
        content.addView(label("Ferramentas locais de imagem e diagnóstico do Android.", 14, 0xFFB8B4C7.toInt()))

        content.addView(sectionTitle("ANÁLISE DE IMAGEM"))
        imagePreview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(panel)
            minimumHeight = 180
            contentDescription = "Pré-visualização da imagem selecionada"
        }
        content.addView(imagePreview, matchWrap())
        imageInfo = label("Nenhuma imagem selecionada.", 14, 0xFFE0DCEC.toInt())
        content.addView(imageInfo)
        content.addView(actionButton("Selecionar imagem do aparelho") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        })
        content.addView(label("A análise é feita apenas na imagem escolhida. O aplicativo não captura outros apps nem cria sobreposições.", 12, 0xFFAAA4B9.toInt()))

        content.addView(sectionTitle("DIAGNÓSTICO DO DISPOSITIVO"))
        deviceInfo = label("Carregando informações…", 14, Color.WHITE)
        content.addView(deviceInfo)
        content.addView(actionButton("Atualizar diagnóstico") { refreshDiagnostics() })
        content.addView(label("Privacidade: nenhuma conta, telemetria ou envio de imagens. Os arquivos permanecem no dispositivo.", 12, 0xFFAAA4B9.toInt()))
    }

    private fun refreshDiagnostics() {
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)
        val runtime = Runtime.getRuntime()
        deviceInfo.text = buildString {
            append("Fabricante: ${Build.MANUFACTURER}\n")
            append("Modelo: ${Build.MODEL}\n")
            append("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
            append("Arquitetura: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "não identificada"}\n")
            append("Núcleos disponíveis: ${runtime.availableProcessors()}\n")
            append("Memória total do aparelho: ${memory.totalMem / 1024 / 1024} MB\n")
            append("Memória livre do aparelho: ${memory.availMem / 1024 / 1024} MB\n")
            append("Limite de heap do app: ${runtime.maxMemory() / 1024 / 1024} MB")
        }
    }

    private fun sectionTitle(text: String): View = label(text, 13, accent, true).apply {
        setPadding(0, 26, 0, 10)
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 7, 0, 7)
        }

    private fun actionButton(text: String, action: () -> Unit) =
        Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent))
            setOnClickListener { action() }
        }

    private fun matchWrap() =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = 8
        }

    companion object {
        private const val PICK_IMAGE_REQUEST = 41
    }
}
