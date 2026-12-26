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
        if (requestCode != PICK_IMAGE_REQUEST) return

        if (resultCode != RESULT_OK) {
            imageInfo.text = "Nenhuma imagem foi selecionada."
            return
        }

        val uri = data?.data
        if (uri == null) {
            imageInfo.text = "O seletor não retornou um arquivo. Tente novamente."
            Toast.makeText(this, "Não foi possível receber a imagem.", Toast.LENGTH_LONG).show()
            return
        }

        imageInfo.text = "Carregando imagem selecionada…"
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                ?: throw IllegalStateException("O Android não conseguiu abrir o arquivo.")

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw IllegalArgumentException("O arquivo selecionado não é uma imagem compatível.")
            }

            val options = BitmapFactory.Options().apply {
                inSampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, 1600, 1600)
                inJustDecodeBounds = false
            }
            val bitmap = contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: throw IllegalStateException("Falha ao decodificar a imagem.")

            imagePreview.setImageBitmap(bitmap)
            imageInfo.text = "IMAGEM CARREGADA COM SUCESSO\nResolução original: ${bounds.outWidth} × ${bounds.outHeight}\nPrévia: ${bitmap.width} × ${bitmap.height}\nArquivo processado localmente."
            Toast.makeText(this, "Imagem carregada.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            imagePreview.setImageDrawable(null)
            imageInfo.text = "NÃO FOI POSSÍVEL CARREGAR\n${e.localizedMessage ?: "Formato ou arquivo não compatível."}"
            Toast.makeText(this, "Falha ao carregar a imagem.", Toast.LENGTH_LONG).show()
        }
    }

    private fun calculateSampleSize(width: Int, height: Int, maxWidth: Int, maxHeight: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= maxWidth && height / (sample * 2) >= maxHeight) {
            sample *= 2
        }
        return sample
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
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(panel)
            contentDescription = "Pré-visualização da imagem selecionada"
        }
        content.addView(imagePreview, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(220)
        ).apply { bottomMargin = dp(8) })

        imageInfo = label("Nenhuma imagem selecionada.", 14, 0xFFE0DCEC.toInt())
        content.addView(imageInfo)
        content.addView(actionButton("Selecionar imagem do aparelho") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            try {
                startActivityForResult(intent, PICK_IMAGE_REQUEST)
            } catch (e: Exception) {
                imageInfo.text = "Não foi possível abrir o seletor de arquivos."
                Toast.makeText(this, "Seletor de arquivos indisponível.", Toast.LENGTH_LONG).show()
            }
        })
        content.addView(label("A imagem escolhida é aberta e processada localmente. O app não captura outros aplicativos nem automatiza controles.", 12, 0xFFAAA4B9.toInt()))

        content.addView(sectionTitle("DIAGNÓSTICO DO DISPOSITIVO"))
        deviceInfo = label("Carregando informações…", 14, Color.WHITE)
        content.addView(deviceInfo)
        content.addView(actionButton("Atualizar diagnóstico") { refreshDiagnostics() })
        content.addView(label("Privacidade: nenhuma conta, telemetria ou envio de imagens.", 12, 0xFFAAA4B9.toInt()))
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
            append("Memória total: ${memory.totalMem / 1024 / 1024} MB\n")
            append("Memória livre: ${memory.availMem / 1024 / 1024} MB\n")
            append("Limite de memória do app: ${runtime.maxMemory() / 1024 / 1024} MB")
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

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val PICK_IMAGE_REQUEST = 41
    }
}
