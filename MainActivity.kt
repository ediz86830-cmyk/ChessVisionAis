package com.chessvisionai

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import android.widget.*
import android.graphics.Color
import java.io.File
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var fenInput: EditText
    private lateinit var result: TextView
    private lateinit var board: MoveBoard
    private lateinit var engine: StockfishUci

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        engine = StockfishUci(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 20)
            setBackgroundColor(Color.rgb(15, 20, 28))
        }

        val title = TextView(this).apply {
            text = "♟ CHESSVISION AI"
            textSize = 25f
            setTextColor(Color.WHITE)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Stockfish pozisyon analizörü · Çevrimdışı analiz"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 16)
        }
        root.addView(subtitle)

        fenInput = EditText(this).apply {
            setText("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            hint = "FEN pozisyonunu buraya yapıştır"
            textSize = 12f
            setSingleLine(false)
            setBackgroundColor(Color.rgb(34, 42, 54))
            setPadding(12, 12, 12, 12)
        }
        root.addView(fenInput)

        val analyze = Button(this).apply {
            text = "EN İYİ HAMLEYİ ANALİZ ET"
            setOnClickListener { analyzePosition() }
        }
        root.addView(analyze)

        board = MoveBoard(this)
        root.addView(board, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ).apply { topMargin = 16; bottomMargin = 12 })

        result = TextView(this).apply {
            text = "FEN girip analiz düğmesine bas. Yeşil ok önerilen hamleyi gösterecek."
            textSize = 15f
            setTextColor(Color.WHITE)
        }
        root.addView(result)
        setContentView(root)
    }

    private fun analyzePosition() {
        val fen = fenInput.text.toString().trim()
        if (fen.split(Regex("\\s+")).size < 4) {
            result.text = "Geçersiz FEN. Tam bir FEN pozisyonu gir."
            return
        }
        result.text = "Motor başlatılıyor..."
        thread {
            val answer = try { engine.bestMove(fen, 15_000) }
            catch (e: Exception) { "HATA: ${e.message}" }
            runOnUiThread {
                if (answer.startsWith("HATA:")) {
                    result.text = "$answer\n\nREADME dosyasındaki Stockfish kurulum adımını tamamla."
                    board.setMove(null)
                } else {
                    result.text = "En iyi hamle: $answer\n\nNot: Bu sürüm FEN ile analiz yapar. Ekran görüntüsünden otomatik taş tanıma henüz eklenmedi."
                    board.setMove(answer)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try { engine.close() } catch (_: Exception) {}
    }
}

class MoveBoard(context: android.content.Context) : View(context) {
    private val light = Color.rgb(238, 216, 181)
    private val dark = Color.rgb(156, 112, 78)
    private val green = Color.rgb(28, 220, 92)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var move: String? = null

    fun setMove(uci: String?) { move = uci; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height)
        val cell = size / 8f
        val left = (width - size) / 2f
        val top = (height - size) / 2f
        val pieces = "♜♞♝♛♚♝♞♜♟♟♟♟♟♟♟♟                                ♙♙♙♙♙♙♙♙♖♘♗♕♔♗♘♖"
        for (r in 0..7) for (c in 0..7) {
            paint.color = if ((r+c)%2==0) light else dark
            canvas.drawRect(left+c*cell, top+r*cell, left+(c+1)*cell, top+(r+1)*cell, paint)
        }
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = cell * .68f
        for (i in pieces.indices) {
            val ch = pieces[i]
            if (ch == ' ') continue
            val r = i / 8
            val c = i % 8
            paint.color = if (ch in '♙'..'♟') Color.WHITE else Color.BLACK
            canvas.drawText(ch.toString(), left+(c+.5f)*cell, top+(r+.76f)*cell, paint)
        }
        val uci = move
        if (uci != null && uci.length >= 4) {
            val from = square(uci.substring(0,2))
            val to = square(uci.substring(2,4))
            if (from != null && to != null) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = cell * .075f
                paint.color = green
                for (sq in listOf(from,to)) {
                    val x = left + sq.second*cell + cell/2
                    val y = top + sq.first*cell + cell/2
                    canvas.drawCircle(x,y,cell*.34f,paint)
                }
                paint.style = Paint.Style.FILL
                val x1=left+(from.second+.5f)*cell
                val y1=top+(from.first+.5f)*cell
                val x2=left+(to.second+.5f)*cell
                val y2=top+(to.first+.5f)*cell
                paint.strokeWidth=cell*.07f
                canvas.drawLine(x1,y1,x2,y2,paint)
                val angle=Math.atan2((y2-y1).toDouble(),(x2-x1).toDouble())
                val len=cell*.22f
                val path=android.graphics.Path()
                path.moveTo(x2,y2)
                path.lineTo((x2-len*Math.cos(angle-.55)).toFloat(),(y2-len*Math.sin(angle-.55)).toFloat())
                path.lineTo((x2-len*Math.cos(angle+.55)).toFloat(),(y2-len*Math.sin(angle+.55)).toFloat())
                path.close()
                canvas.drawPath(path,paint)
            }
        }
    }

    private fun square(s: String): Pair<Int,Int>? {
        if (s.length != 2 || s[0] !in 'a'..'h' || s[1] !in '1'..'8') return null
        return Pair(8-(s[1]-'0'), s[0]-'a')
    }
}

class StockfishUci(private val activity: Activity) {
    private var process: Process? = null
    private var input: java.io.BufferedWriter? = null
    private var output: java.io.BufferedReader? = null

    @Synchronized fun bestMove(fen: String, thinkMs: Int): String {
        val binary = File(activity.filesDir, "stockfish")
        if (!binary.exists()) throw IllegalStateException("Stockfish motor dosyası bulunamadı.")
        if (!binary.canExecute()) binary.setExecutable(true)
        process = ProcessBuilder(binary.absolutePath).redirectErrorStream(true).start()
        input = process!!.outputStream.bufferedWriter()
        output = process!!.inputStream.bufferedReader()
        send("uci")
        waitFor("uciok")
        send("isready")
        waitFor("readyok")
        send("position fen $fen")
        send("go movetime $thinkMs")
        val line = waitFor("bestmove")
        val parts = line.trim().split(Regex("\\s+"))
        if (parts.size < 2 || parts[1] == "(none)") throw IllegalStateException("Bu pozisyonda hamle bulunamadı.")
        return parts[1]
    }

    private fun send(s: String) { input?.write(s); input?.newLine(); input?.flush() }
    private fun waitFor(token: String): String {
        while (true) {
            val line = output?.readLine() ?: throw IllegalStateException("Stockfish bağlantısı kapandı.")
            if (line.startsWith(token)) return line
        }
    }
    fun close() { try { send("quit"); process?.destroy() } catch (_: Exception) {} }
}
