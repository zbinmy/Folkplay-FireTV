package com.zbinmy.tvcad

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.KeyEvent
import android.view.View
import kotlin.math.abs
import kotlin.random.Random

class GameActivity : Activity() {
    private lateinit var game: GameCanvas
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = 5894
        val index = intent.getIntExtra("game_index", 0).coerceIn(0, ArcadeCatalog.games.lastIndex)
        game = GameCanvas(this, index) { finish() }
        setContentView(game)
        game.isFocusable = true
        game.requestFocus()
    }
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) { finish(); return true }
        return game.handle(keyCode) || super.onKeyDown(keyCode, event)
    }
}

private class GameCanvas(context: android.content.Context, private val index: Int, private val exit: () -> Unit) : View(context) {
    private data class Actor(var x: Float, var y: Float, var vx: Float = 0f, var vy: Float = 0f, var active: Boolean = true)
    private val game = ArcadeCatalog.games[index]
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rng = Random(index * 37 + System.currentTimeMillis().toInt())
    private var score = 0
    private var lives = 3
    private var frame = 0
    private var started = false
    private var finished = false
    private var message = "PRESS OK TO PLAY"
    private var px = 0.5f
    private var py = 0.72f
    private var cursor = 0
    private var choice = 0
    private var storyStep = 0
    private var crossX = 0.5f
    private var crossY = 0.48f
    private var tankAngle = 0f
    private var facingX = 0f
    private var facingY = -1f
    private var raceCarX = 0.5f
    private var raceObstacles = mutableListOf<Actor>()
    private var targets = mutableListOf<Actor>()
    private var enemies = mutableListOf<Actor>()
    private var bullets = mutableListOf<Actor>()
    private var mazeX = 1
    private var mazeY = 1
    private val maze = arrayOf("########", "#......#", "#.####.#", "#....#.#", "###..#.#", "#......#", "#.####.#", "########")
    private val platforms = arrayOf(
        floatArrayOf(0.00f, 0.84f, 1.00f, 0.90f),
        floatArrayOf(0.10f, 0.68f, 0.34f, 0.72f),
        floatArrayOf(0.43f, 0.54f, 0.66f, 0.58f),
        floatArrayOf(0.68f, 0.39f, 0.90f, 0.43f),
        floatArrayOf(0.28f, 0.34f, 0.48f, 0.38f)
    )
    private var jumpV = 0f
    private var grounded = false
    private var coins = mutableListOf<Actor>()
    private var paddleX = 0.5f
    private var ballX = 0.5f
    private var ballY = 0.70f
    private var ballVx = 0.008f
    private var ballVy = -0.012f
    private var ballLaunched = false
    private val bricks = BooleanArray(24) { true }
    private val cards = IntArray(16) { it / 2 }.also { it.shuffle(rng) }
    private val revealed = BooleanArray(16)
    private val matched = BooleanArray(16)
    private var firstCard = -1
    private var mismatchTicks = 0
    private val tiles = IntArray(16) { if (it == 15) 0 else it + 1 }
    private var lastTick = 0L
    private val snake = mutableListOf<Pair<Int, Int>>()
    private var snakeDx = 1
    private var snakeDy = 0
    private var snakeFood = Pair(12, 6)
    private var snakeTick = 0
    private val dinoObstacles = mutableListOf<Actor>()
    private var dinoDistance = 0
    private val bubbleGrid = IntArray(48) { rng.nextInt(5) }
    private var bubbleAim = 3
    private val matchGrid = IntArray(42) { rng.nextInt(6) }
    private var matchCursor = 21
    private var stackWidth = 0.42f
    private var stackOffset = 0f
    private var stackDirection = 1f
    private var stackLayers = 0

    init { isFocusable = true; resetGame() }

    private fun resetGame() {
        score = 0; lives = 3; frame = 0; finished = false; started = false
        px = 0.5f; py = 0.72f; cursor = 0; choice = 0; storyStep = 0
        crossX = 0.5f; crossY = 0.48f; tankAngle = 0f; facingX = 0f; facingY = -1f; raceCarX = 0.5f
        raceObstacles.clear(); targets.clear(); enemies.clear(); bullets.clear(); coins.clear()
        mazeX = 1; mazeY = 1; jumpV = 0f; grounded = false
        paddleX = 0.5f; ballX = 0.5f; ballY = 0.70f; ballVx = 0.008f; ballVy = -0.012f; ballLaunched = false
        bricks.fill(true); revealed.fill(false); matched.fill(false); firstCard = -1; mismatchTicks = 0
        snake.clear(); snake.add(Pair(6, 6)); snake.add(Pair(5, 6)); snake.add(Pair(4, 6))
        snakeDx = 1; snakeDy = 0; snakeFood = Pair(12, 6); snakeTick = 0
        dinoObstacles.clear(); dinoDistance = 0; px = .22f; py = .76f; jumpV = 0f
        for (i in bubbleGrid.indices) bubbleGrid[i] = rng.nextInt(5)
        bubbleAim = 3
        for (i in matchGrid.indices) matchGrid[i] = rng.nextInt(6)
        matchCursor = 21; stackWidth = .42f; stackOffset = 0f; stackDirection = 1f; stackLayers = 0
        repeat(3) { dinoObstacles.add(Actor(1.05f + it * .62f, .76f)) }
        for (i in 0 until 4) raceObstacles.add(Actor(if (i % 2 == 0) 0.38f else 0.62f, -0.2f - i * 0.32f))
        for (i in 0 until 5) targets.add(Actor(0.12f + rng.nextFloat() * 0.76f, 0.20f + rng.nextFloat() * 0.42f, if (i % 2 == 0) 0.003f else -0.003f))
        for (i in 0 until 3) enemies.add(Actor(0.2f + i * 0.3f, 0.18f + rng.nextFloat() * 0.3f))
        for (i in 0 until 8) coins.add(Actor(0.12f + i * 0.105f, if (i % 2 == 0) 0.55f else 0.26f))
        for (i in 0 until 16) tiles[i] = if (i == 15) 0 else i + 1
        repeat(80) {
            val z = tiles.indexOf(0)
            val options = listOf(z - 4, z + 4, z - 1, z + 1).filter { it in 0..15 && (it / 4 == z / 4 || it % 4 == z % 4) }
            if (options.isNotEmpty()) { val n = options.random(rng); tiles[z] = tiles[n]; tiles[n] = 0 }
        }
        message = "PRESS OK TO PLAY"
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        canvas.drawColor(0xFF17203D.toInt())
        drawText(canvas, "TVCAD  •  " + game.title.uppercase(), 34f, 46f, Color.WHITE, 25f, true)
        drawText(canvas, "SCORE  " + score + "      LIVES  " + lives, 34f, 78f, 0xFFFFD166.toInt(), 17f, true)
        when (game.mode) {
            GameMode.RACE -> drawRace(canvas, w, h)
            GameMode.DUCK -> drawTargets(canvas, w, h)
            GameMode.TANK -> drawTank(canvas, w, h)
            GameMode.MAZE -> drawMaze(canvas, w, h)
            GameMode.PLATFORM -> drawPlatform(canvas, w, h)
            GameMode.BREAKOUT -> drawBreakout(canvas, w, h)
            GameMode.MEMORY -> drawMemory(canvas, w, h)
            GameMode.PUZZLE -> drawPuzzle(canvas, w, h)
            GameMode.ADVENTURE -> drawAdventure(canvas, w, h)
            GameMode.SHOOTER -> drawShooter(canvas, w, h)
            GameMode.SNAKE -> drawSnake(canvas, w, h)
            GameMode.DINO -> drawDino(canvas, w, h)
            GameMode.BUBBLE -> drawBubble(canvas, w, h)
            GameMode.MATCH3 -> drawMatch3(canvas, w, h)
            GameMode.STACK -> drawStack(canvas, w, h)
        }
        if (!started || finished) drawPanel(canvas, w, h, if (finished) message else game.subtitle + "  •  PRESS OK")
        drawText(canvas, "D-PAD MOVE   •   OK ACTION   •   BACK MENU", 34f, h - 22f, 0xFFD4DCF8.toInt(), 13f, true)
        if (started && !finished) { tick(w, h); postInvalidateDelayed(33) }
    }

    private fun drawText(c: Canvas, s: String, x: Float, y: Float, color: Int, size: Float, bold: Boolean = false) {
        p.color = color; p.textSize = size; p.typeface = if (bold) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT
        c.drawText(s, x, y, p)
    }
    private fun rect(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int, radius: Float = 9f) {
        p.color = color; c.drawRoundRect(RectF(l, t, r, b), radius, radius, p)
    }
    private fun circle(c: Canvas, x: Float, y: Float, radius: Float, color: Int) {
        p.color = color; c.drawCircle(x, y, radius, p)
    }
    private fun drawPanel(c: Canvas, w: Float, h: Float, text: String) {
        rect(c, w * 0.18f, h * 0.36f, w * 0.82f, h * 0.64f, 0xEE303C70.toInt(), 18f)
        drawText(c, text.take(48), w * 0.23f, h * 0.47f, Color.WHITE, 20f, true)
        drawText(c, "OK  •  START / REPLAY", w * 0.36f, h * 0.55f, 0xFFFFD166.toInt(), 17f, true)
    }

    private fun drawRace(c: Canvas, w: Float, h: Float) {
        rect(c, 0f, 105f, w, h, 0xFF183D2D.toInt(), 0f)
        // roadside scenery and a perspective asphalt circuit
        for (i in 0..9) {
            val y = 118f + ((i * 83f + frame * 3.2f) % (h - 130f))
            rect(c, w*.10f, y, w*.235f, y+7f, if(i%2==0) 0xFFB6D86B.toInt() else 0xFF6DAD55.toInt(), 3f)
            rect(c, w*.765f, y, w*.90f, y+7f, if(i%2==0) 0xFFB6D86B.toInt() else 0xFF6DAD55.toInt(), 3f)
        }
        val road = android.graphics.Path().apply { moveTo(w*.29f,108f); lineTo(w*.71f,108f); lineTo(w*.82f,h-45f); lineTo(w*.18f,h-45f); close() }
        p.color=0xFF303744.toInt(); c.drawPath(road,p)
        val edge = android.graphics.Path().apply { moveTo(w*.29f,108f); lineTo(w*.31f,108f); lineTo(w*.20f,h-45f); lineTo(w*.18f,h-45f); close() }
        p.color=0xFFE8E8E8.toInt(); c.drawPath(edge,p)
        val edge2 = android.graphics.Path().apply { moveTo(w*.69f,108f); lineTo(w*.71f,108f); lineTo(w*.82f,h-45f); lineTo(w*.80f,h-45f); close() }
        c.drawPath(edge2,p)
        for(i in 0..7){val y=125f+((i*72f+frame*4f)%(h-150f));val width=3f+(y/h)*3f;rect(c,w*.5f-width,y,w*.5f+width,y+18f+(y/h)*12f,0xFFE6E5D9.toInt(),2f)}
        raceObstacles.forEach { drawCar(c,w*it.x,120f+it.y*(h-200f),.72f,0xFFE94F45.toInt()) }
        drawCar(c,w*raceCarX,h*.76f,1.12f,0xFF20C6B4.toInt())
        drawText(c,"LEFT / RIGHT TO STEER",w*.37f,h-54f,Color.WHITE,14f,true)
    }
    private fun drawTargets(c: Canvas, w: Float, h: Float) {
        rect(c,0f,108f,w,h,0xFF76B7D8.toInt(),0f)
        circle(c,w*.16f,h*.20f,34f,0xFFFFE58A.toInt())
        // layered woodland range
        for(i in 0..7){val x=i*w/7f;circle(c,x,h*.66f,70f,if(i%2==0)0xFF347A48.toInt() else 0xFF28663D.toInt());rect(c,x-8f,h*.55f,x+8f,h*.83f,0xFF765036.toInt(),5f)}
        rect(c,0f,h*.80f,w,h,0xFF6E9B42.toInt(),0f)
        targets.forEachIndexed { i,t -> if(t.active) drawDuck(c,t.x*w,t.y*h,if(i%2==0)0xFF4B9FE8.toInt() else 0xFFB9A6E8.toInt(),frame) }
        // arcade light-gun reticle
        p.color=0xFFFFF5D6.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=3.5f
        c.drawCircle(crossX*w,crossY*h,25f,p);c.drawCircle(crossX*w,crossY*h,5f,p)
        c.drawLine(crossX*w-36f,crossY*h,crossX*w-12f,crossY*h,p);c.drawLine(crossX*w+12f,crossY*h,crossX*w+36f,crossY*h,p)
        c.drawLine(crossX*w,crossY*h-36f,crossX*w,crossY*h-12f,p);c.drawLine(crossX*w,crossY*h+12f,crossX*w,crossY*h+36f,p);p.style=Paint.Style.FILL
        drawText(c,"D-PAD AIM   •   OK SHOOT",w*.39f,h-54f,Color.WHITE,14f,true)
    }
    private fun drawCar(c:Canvas,x:Float,y:Float,scale:Float,color:Int){
        c.save();c.translate(x,y);c.scale(scale,scale)
        // tyres, chassis, windscreen, bonnet and lamps
        rect(c,-23f,-25f,-14f,24f,0xFF10151C.toInt(),4f);rect(c,14f,-25f,23f,24f,0xFF10151C.toInt(),4f)
        rect(c,-18f,-34f,18f,34f,color,10f);rect(c,-13f,-22f,13f,2f,0xFF9ED7E8.toInt(),5f)
        rect(c,-11f,8f,11f,24f,0xFF26394A.toInt(),4f)
        rect(c,-15f,-31f,-7f,-26f,0xFFFFF1B5.toInt(),2f);rect(c,7f,-31f,15f,-26f,0xFFFFF1B5.toInt(),2f)
        rect(c,-16f,28f,-7f,32f,0xFFFF4A43.toInt(),2f);rect(c,7f,28f,16f,32f,0xFFFF4A43.toInt(),2f)
        c.restore()
    }
    private fun drawDuck(c:Canvas,x:Float,y:Float,color:Int,phase:Int){
        c.save();c.translate(x,y);val flap=if(phase%18<9)-1f else 1f
        p.color=color
        val body=android.graphics.Path().apply{moveTo(-22f,4f);quadTo(-15f,-18f,8f,-12f);quadTo(25f,-7f,20f,9f);quadTo(4f,22f,-15f,13f);close()};c.drawPath(body,p)
        p.color=0xFF356D9B.toInt();val wing=android.graphics.Path().apply{moveTo(-8f,0f);quadTo(0f,-24f,17f,flap*15f);quadTo(10f,15f,-8f,0f);close()};c.drawPath(wing,p)
        circle(c,13f,-13f,10f,0xFFF0D9B0.toInt());circle(c,16f,-15f,2.2f,Color.BLACK)
        p.color=0xFFFFA52E.toInt();val beak=android.graphics.Path().apply{moveTo(21f,-12f);lineTo(34f,-8f);lineTo(21f,-5f);close()};c.drawPath(beak,p)
        rect(c,-18f,12f,-7f,17f,0xFFFFA52E.toInt(),2f);c.restore()
    }
    private fun drawCactus(c:Canvas,x:Float,ground:Float,scale:Float){
        c.save();c.translate(x,ground);c.scale(scale,scale)
        rect(c,-9f,-51f,9f,0f,0xFF267C45.toInt(),7f);rect(c,-25f,-35f,-9f,-25f,0xFF267C45.toInt(),5f);rect(c,-25f,-43f,-17f,-25f,0xFF267C45.toInt(),4f)
        rect(c,9f,-28f,25f,-18f,0xFF267C45.toInt(),5f);rect(c,17f,-36f,25f,-18f,0xFF267C45.toInt(),4f)
        c.restore()
    }
    private fun drawDinosaur(c:Canvas,x:Float,y:Float,scale:Float,phase:Int){
        c.save();c.translate(x,y);c.scale(scale,scale)
        val green=0xFF2E865E.toInt()
        p.color=green
        val tail=android.graphics.Path().apply{moveTo(-8f,3f);quadTo(-37f,-5f,-46f,-22f);quadTo(-24f,-18f,-5f,-8f);close()};c.drawPath(tail,p)
        rect(c,-13f,-30f,19f,7f,green,12f);rect(c,3f,-52f,25f,-22f,green,9f);rect(c,12f,-58f,35f,-39f,green,9f)
        p.color=0xFFB8E6CB.toInt();val belly=android.graphics.Path().apply{moveTo(-3f,-22f);quadTo(9f,-18f,16f,-25f);lineTo(14f,-10f);lineTo(-2f,-10f);close()};c.drawPath(belly,p)
        rect(c,-8f,2f,0f,16f,green,4f);rect(c,10f,2f,18f,16f,green,4f)
        circle(c,27f,-51f,2.5f,Color.WHITE);circle(c,28f,-51f,1.2f,Color.BLACK)
        p.color=0xFF1E6047.toInt();for(i in 0..3){val sx=-9f+i*8f;val spike=android.graphics.Path().apply{moveTo(sx,-28f);lineTo(sx+5f,-40f);lineTo(sx+10f,-27f);close()};c.drawPath(spike,p)}
        c.restore()
    }
    private fun drawZombie(c:Canvas,x:Float,y:Float,scale:Float){
        c.save();c.translate(x,y);c.scale(scale,scale)
        circle(c,0f,-12f,15f,0xFF7CA66B.toInt());rect(c,-14f,1f,14f,29f,0xFF526C52.toInt(),7f)
        rect(c,-19f,5f,-13f,25f,0xFF7CA66B.toInt(),4f);rect(c,13f,5f,19f,25f,0xFF7CA66B.toInt(),4f)
        circle(c,-5f,-15f,3f,0xFFFFE7A0.toInt());circle(c,5f,-15f,3f,0xFFFFE7A0.toInt())
        circle(c,-5f,-15f,1.5f,Color.BLACK);circle(c,5f,-15f,1.5f,Color.BLACK)
        rect(c,-5f,-3f,6f,1f,0xFF352B2B.toInt(),2f);rect(c,-11f,27f,-4f,35f,0xFF353A44.toInt(),3f);rect(c,4f,27f,11f,35f,0xFF353A44.toInt(),3f)
        c.restore()
    }
    private fun drawTank(c: Canvas, w: Float, h: Float) {
        rect(c,0f,108f,w,h,0xFF202E2B.toInt(),0f)
        for(i in 0..12){val x=(i*131f+frame*1.3f)%w;rect(c,x,130f+(i%4)*115f,x+48f,137f+(i%4)*115f,0xFF3D5140.toInt(),3f)}
        enemies.forEach { if(it.active) drawZombie(c,it.x*w,it.y*h,1.1f) }
        c.save();c.rotate(tankAngle,px*w,py*h)
        rect(c,px*w-28f,py*h-18f,px*w+28f,py*h+18f,0xFF202A35.toInt(),9f)
        rect(c,px*w-20f,py*h-14f,px*w+20f,py*h+14f,0xFF4D9C58.toInt(),8f)
        rect(c,px*w-5f,py*h-40f,px*w+5f,py*h+5f,0xFF202A35.toInt(),4f);c.restore()
        bullets.forEach { circle(c,it.x*w,it.y*h,6f,0xFFFFE06B.toInt()) }
        drawText(c,"D-PAD MOVE / AIM   •   OK FIRE",w*.34f,h-54f,Color.WHITE,14f,true)
    }
    private fun drawMaze(c: Canvas, w: Float, h: Float) {
        val cell = minOf((w - 180f) / 8f, (h - 205f) / 8f); val left = (w - cell * 8f) / 2f; val top = 118f
        for (r in 0..7) for (col in 0..7) rect(c, left + col * cell + 2, top + r * cell + 2, left + (col + 1) * cell - 2, top + (r + 1) * cell - 2, if (maze[r][col] == '#') 0xFF52618D.toInt() else 0xFF26385B.toInt(), 3f)
        rect(c, left + 6 * cell + 5, top + 6 * cell + 5, left + 7 * cell - 5, top + 7 * cell - 5, 0xFFFFD166.toInt(), 7f)
        circle(c, left + (mazeX + .5f) * cell, top + (mazeY + .5f) * cell, cell * .28f, 0xFF55D6BE.toInt())
        drawText(c, "FIND THE EXIT", w * .43f, h - 54f, Color.WHITE, 14f, true)
    }
    private fun drawPlatform(c: Canvas, w: Float, h: Float) {
        rect(c, 0f, h * .84f, w, h, 0xFF287B64.toInt(), 0f)
        platforms.forEach { rect(c, it[0] * w, it[1] * h, it[2] * w, it[3] * h, 0xFF8B6BD6.toInt(), 7f) }
        coins.forEach { if (it.active) circle(c, it.x * w, it.y * h, 10f, 0xFFFFD166.toInt()) }
        circle(c, px * w, py * h, 17f, 0xFF55D6BE.toInt())
        drawText(c, "UP JUMP   •   LEFT / RIGHT MOVE", w * .34f, h - 54f, Color.WHITE, 14f, true)
    }
    private fun drawBreakout(c: Canvas, w: Float, h: Float) {
        for (i in bricks.indices) if (bricks[i]) { val col = i % 8; val row = i / 8; val bw = (w - 150f) / 8f; rect(c, 75f + col * bw, 120f + row * 34f, 75f + (col + 1) * bw - 5f, 148f + row * 34f, palette(i % 6), 5f) }
        rect(c, paddleX * w - 48f, h * .82f, paddleX * w + 48f, h * .85f, 0xFF55D6BE.toInt(), 8f)
        circle(c, ballX * w, ballY * h, 10f, Color.WHITE)
        if (!ballLaunched) drawText(c, "OK TO LAUNCH", w * .43f, h * .76f, Color.WHITE, 15f, true)
    }
    private fun palette(i: Int): Int = intArrayOf(0xFF5B5FEF.toInt(), 0xFF00A896.toInt(), 0xFFFF8A3D.toInt(), 0xFFCE5C9F.toInt(), 0xFF3F86D9.toInt(), 0xFF8B6BD6.toInt())[i]
    private fun drawMemory(c: Canvas, w: Float, h: Float) {
        val cell = minOf((w - 180f) / 4f, (h - 205f) / 4f); val left = (w - cell * 4f) / 2f; val top = 118f
        for (i in 0..15) { val col = i % 4; val row = i / 4; val show = revealed[i] || matched[i]
            rect(c, left + col * cell + 4, top + row * cell + 4, left + (col + 1) * cell - 4, top + (row + 1) * cell - 4, if (i == cursor) 0xFFFF8A3D.toInt() else if (show) palette(cards[i] % 6) else 0xFF45527F.toInt(), 9f)
            if (show) drawText(c, (cards[i] + 1).toString(), left + col * cell + cell * .42f, top + row * cell + cell * .62f, Color.WHITE, 24f, true)
        }
    }
    private fun drawPuzzle(c: Canvas, w: Float, h: Float) {
        val cell = minOf((w - 180f) / 4f, (h - 205f) / 4f); val left = (w - cell * 4f) / 2f; val top = 118f
        for (i in 0..15) { val col = i % 4; val row = i / 4; rect(c, left + col * cell + 3, top + row * cell + 3, left + (col + 1) * cell - 3, top + (row + 1) * cell - 3, if (i == cursor) 0xFFFF8A3D.toInt() else 0xFF46558B.toInt(), 7f); if (tiles[i] != 0) drawText(c, tiles[i].toString(), left + col * cell + cell * .4f, top + row * cell + cell * .62f, Color.WHITE, 23f, true) }
    }
    private fun drawAdventure(c: Canvas, w: Float, h: Float) {
        val scenes = arrayOf("A map leads you to an ancient forest. Two paths lie ahead.", "A river blocks the trail. A small bridge looks unstable.", "A cave glows with blue crystals. Something moves inside.", "You reach a hidden chamber. A chest sits beneath a tree.")
        rect(c, w * .12f, 122f, w * .88f, h * .78f, 0xFF303C68.toInt(), 18f)
        drawText(c, scenes[storyStep % scenes.size], w * .17f, h * .34f, Color.WHITE, 19f)
        drawText(c, if (choice == 0) "> EXPLORE LEFT     LOOK RIGHT" else "  EXPLORE LEFT   > LOOK RIGHT", w * .23f, h * .52f, 0xFFFFD166.toInt(), 16f, true)
        drawText(c, "LEFT / RIGHT CHOOSE   •   OK CONFIRM", w * .28f, h * .60f, Color.WHITE, 14f, true)
    }
    private fun drawShooter(c: Canvas, w: Float, h: Float) {
        rect(c,0f,108f,w,h,0xFF192535.toInt(),0f)
        for(i in 0..14){val x=(i*113f)%w;rect(c,x,135f+(i%5)*94f,x+58f,142f+(i%5)*94f,0xFF34465A.toInt(),3f)}
        for(e in enemies)if(e.active)drawZombie(c,e.x*w,e.y*h,1f)
        // survivor character with a visible weapon
        circle(c,px*w,py*h-18f,12f,0xFFE5B78D.toInt());rect(c,px*w-11f,py*h-7f,px*w+11f,py*h+23f,0xFF3D83A8.toInt(),6f)
        rect(c,px*w+7f,py*h-2f,px*w+29f,py*h+4f,0xFF252A31.toInt(),3f)
        bullets.forEach{circle(c,it.x*w,it.y*h,5f,0xFFFFE06B.toInt())}
        drawText(c,"MOVE   •   OK FIRE",w*.40f,h-54f,Color.WHITE,14f,true)
    }

    private fun drawSnake(c: Canvas, w: Float, h: Float) {
        rect(c, w * .12f, 112f, w * .88f, h - 48f, 0xFF183B3B.toInt(), 12f)
        val cellW = w * .76f / 20f
        val cellH = (h - 175f) / 12f
        snake.forEachIndexed { i, part ->
            rect(c, w * .12f + part.first * cellW + 2f, 112f + part.second * cellH + 2f,
                w * .12f + (part.first + 1) * cellW - 2f, 112f + (part.second + 1) * cellH - 2f,
                if (i == 0) 0xFFFFD166.toInt() else 0xFF55D6BE.toInt(), 5f)
        }
        circle(c, w * .12f + (snakeFood.first + .5f) * cellW, 112f + (snakeFood.second + .5f) * cellH, minOf(cellW, cellH) * .32f, 0xFFFF6B6B.toInt())
        drawText(c, "D-PAD STEER  •  EAT THE FRUIT  •  DON'T HIT THE WALL", w * .22f, h - 54f, Color.WHITE, 14f, true)
    }

    private fun drawDino(c: Canvas, w: Float, h: Float) {
        rect(c,0f,108f,w,h,0xFFB8DCEB.toInt(),0f)
        circle(c,w*.78f,h*.22f,28f,0xFFFFE58A.toInt())
        for(i in 0..5){val x=i*w/5f;circle(c,x,h*.66f,68f,0xFF83B77C.toInt());circle(c,x+25f,h*.61f,43f,0xFF6A9F6B.toInt())}
        rect(c,0f,h*.78f,w,h,0xFFB68A53.toInt(),0f)
        rect(c,0f,h*.78f,w,h*.80f,0xFF5B914F.toInt(),0f)
        for(i in 0..18){val x=(i*97f+frame*2f)%(w);rect(c,x,h*.80f,x+28f,h*.81f,0xFFDFC18C.toInt(),2f)}
        dinoObstacles.forEach { drawCactus(c,w*it.x,h*.78f,1f) }
        drawDinosaur(c,w*px,h*py,1.05f,frame)
        drawText(c,"DISTANCE  $dinoDistance   •   UP / OK TO JUMP",w*.32f,h-54f,0xFF20344A.toInt(),14f,true)
    }

    private fun drawBubble(c: Canvas, w: Float, h: Float) {
        val colors = intArrayOf(0xFFFF6B6B.toInt(),0xFF55D6BE.toInt(),0xFF6C8CFF.toInt(),0xFFFFD166.toInt(),0xFFC77DFF.toInt())
        val cell = minOf(w / 9f, (h - 190f) / 7f); val left = (w - cell * 8f) / 2f
        for (r in 0 until 6) for (col in 0 until 8) { val v=bubbleGrid[r*8+col]; if(v>=0){val x=left+(col+.5f)*cell;val y=125f+r*cell;circle(c,x,y,cell*.40f,colors[v]);circle(c,x-cell*.12f,y-cell*.13f,cell*.10f,0x99FFFFFF.toInt())} }
        rect(c,left+bubbleAim*cell,h*.78f,left+(bubbleAim+1)*cell,h*.80f,Color.WHITE,5f)
        circle(c,w*.5f,h*.88f,cell*.38f,colors[2])
        drawText(c,"LEFT / RIGHT AIM   •   OK FIRE",w*.38f,h-54f,Color.WHITE,14f,true)
    }
    private fun drawMatch3(c: Canvas, w: Float, h: Float) {
        val colors=intArrayOf(0xFFFF6B6B.toInt(),0xFF55D6BE.toInt(),0xFF6C8CFF.toInt(),0xFFFFD166.toInt(),0xFFC77DFF.toInt(),0xFFFF9F43.toInt())
        val cell=minOf((w-220f)/7f,(h-210f)/6f);val left=(w-cell*7f)/2f;val top=126f
        for(i in matchGrid.indices){val col=i%7;val row=i/7;val x=left+(col+.5f)*cell;val y=top+(row+.5f)*cell;circle(c,x,y,cell*.39f,colors[matchGrid[i].coerceIn(0,5)]);circle(c,x-cell*.12f,y-cell*.13f,cell*.10f,0x99FFFFFF.toInt());if(i==matchCursor){p.color=Color.WHITE;p.style=Paint.Style.STROKE;p.strokeWidth=4f;c.drawCircle(x,y,cell*.46f,p);p.style=Paint.Style.FILL}}
        drawText(c,"D-PAD SELECT   •   OK SWAP RIGHT",w*.36f,h-54f,Color.WHITE,14f,true)
    }
    private fun drawStack(c: Canvas, w: Float, h: Float) {
        val base=w*.5f;val blockH=22f;val startY=h*.82f
        for(i in 0 until stackLayers){val width=stackWidth.coerceAtLeast(.035f);val x=base+(if(i%2==0)-1 else 1)*stackOffset*w*.5f;rect(c,x-width*w*.5f,startY-(i+1)*blockH,x+width*w*.5f,startY-i*blockH,palette(i%6),3f)}
        val x=base+stackOffset*w*.5f;rect(c,x-stackWidth*w*.5f,startY-(stackLayers+1)*blockH,x+stackWidth*w*.5f,startY-stackLayers*blockH,0xFF55D6BE.toInt(),3f)
        drawText(c,"OK DROP THE MOVING NEON BLOCK",w*.32f,h-54f,Color.WHITE,14f,true)
    }

    private fun tick(w: Float, h: Float) {
        frame++
        when (game.mode) {
            GameMode.RACE -> {
                raceObstacles.forEach { it.y += 0.008f + score * 0.00003f; if (it.y > 1.0f) { it.y = -0.1f; it.x = if (rng.nextBoolean()) 0.38f else 0.62f; score++ }
                    if (it.y > .68f && it.y < .86f && abs(it.x - raceCarX) < .055f) { it.y = -0.25f; lives--; if (lives <= 0) endGame("RACE OVER") }
                }
            }
            GameMode.DUCK -> targets.forEach { it.x += it.vx; if (it.x < .08f || it.x > .92f) it.vx = -it.vx }
            GameMode.TANK -> {
                enemies.forEach { if (it.active) { val dx = px - it.x; val dy = py - it.y; val d = kotlin.math.sqrt((dx * dx + dy * dy).toDouble()).toFloat().coerceAtLeast(.001f); it.x += dx / d * .0018f; it.y += dy / d * .0018f
                    if (d < .055f) { lives--; it.x = rng.nextFloat() * .8f + .1f; it.y = rng.nextFloat() * .45f + .1f; if (lives <= 0) endGame("TANK BASE LOST") }
                } }
                bullets.forEach { it.x += it.vx; it.y += it.vy; enemies.forEach { e -> if (e.active && abs(it.x - e.x) < .04f && abs(it.y - e.y) < .04f) { e.active = false; score += 10; it.active = false } } }
                bullets.removeAll { !it.active || it.y < .08f }
                if (enemies.none { it.active }) repeat(3) { enemies.add(Actor(.1f + rng.nextFloat() * .8f, .12f + rng.nextFloat() * .5f)) }
            }
            GameMode.PLATFORM -> {
                val previousFoot = py + .025f
                jumpV += .0028f
                py += jumpV
                val foot = py + .025f
                grounded = false
                platforms.forEach { if (px > it[0] && px < it[2] && jumpV >= 0f && previousFoot <= it[1] && foot >= it[1]) { py = it[1] - .025f; jumpV = 0f; grounded = true } }
                if (py > .84f) { lives--; px = .08f; py = .72f; jumpV = 0f; if (lives <= 0) endGame("FALLEN OFF THE TRAIL") }
                coins.forEach { if (it.active && abs(px - it.x) < .035f && abs(py - it.y) < .05f) { it.active = false; score += 5 } }
                if (px > .90f && py < .45f) endGame("LEVEL COMPLETE!")
            }
            GameMode.BREAKOUT -> if (ballLaunched) {
                ballX += ballVx; ballY += ballVy
                if (ballX < .08f || ballX > .92f) ballVx = -ballVx
                if (ballY < .12f) ballVy = abs(ballVy)
                if (ballY > .80f && abs(ballX - paddleX) < .12f) ballVy = -abs(ballVy)
                if (ballY > .90f) { lives--; ballLaunched = false; ballX = paddleX; ballY = .70f; if (lives <= 0) endGame("BRICK BREAKER OVER") }
                for (i in bricks.indices) if (bricks[i]) {
                    val col = i % 8; val row = i / 8
                    val brickWidth = (w - 150f) / 8f
                    val bx = (75f + col * brickWidth + (brickWidth - 5f) / 2f) / w
                    val by = (134f + row * 34f) / h
                    val hitX = (brickWidth / 2f + 10f) / w
                    val hitY = 24f / h
                    if (abs(ballX - bx) < hitX && abs(ballY - by) < hitY) { bricks[i] = false; ballVy = abs(ballVy); score += 5; break }
                }
                if (bricks.none { it }) endGame("ALL BRICKS CLEARED!")
            }
            GameMode.MEMORY -> if (mismatchTicks > 0) { mismatchTicks--; if (mismatchTicks == 0) { for (i in revealed.indices) if (!matched[i]) revealed[i] = false; firstCard = -1 } }
            GameMode.SNAKE -> {
                snakeTick++
                if (snakeTick >= 6) {
                    snakeTick = 0
                    val head = snake.first()
                    val next = Pair(head.first + snakeDx, head.second + snakeDy)
                    if (next.first !in 0..19 || next.second !in 0..11 || snake.dropLast(1).contains(next)) {
                        endGame("SNAKE GAME OVER")
                    } else {
                        snake.add(0, next)
                        if (next == snakeFood) {
                            score += 10
                            do { snakeFood = Pair(rng.nextInt(20), rng.nextInt(12)) } while (snake.contains(snakeFood))
                        } else snake.removeAt(snake.lastIndex)
                    }
                }
            }
            GameMode.DINO -> {
                dinoDistance++
                if (dinoDistance % 10 == 0) score++
                jumpV += .0032f
                py += jumpV
                if (py >= .76f) { py = .76f; jumpV = 0f; grounded = true }
                dinoObstacles.forEach {
                    it.x -= .012f + dinoDistance * .000005f
                    if (it.x < .12f) { it.x = 1.02f + rng.nextFloat() * .55f; score += 5 }
                    if (it.x in .17f.. .27f && py > .68f) endGame("DINO RUN OVER")
                }
            }
            GameMode.BUBBLE -> if (bubbleGrid.all { it < 0 }) endGame("BUBBLE FIELD CLEARED!")
            GameMode.MATCH3 -> Unit
            GameMode.STACK -> { stackOffset += .006f * stackDirection; if (stackOffset > .72f || stackOffset < -.72f) stackDirection = -stackDirection }
            GameMode.SHOOTER -> {
                enemies.forEach { if (it.active) { it.y += .0025f; if (it.y > .82f) { it.y = .12f; it.x = .1f + rng.nextFloat() * .8f; lives--; if (lives <= 0) endGame("SPACE DEFENCE FAILED") } } }
                bullets.forEach { b -> b.x += b.vx; b.y += b.vy; enemies.forEach { e -> if (e.active && abs(b.x - e.x) < .035f && abs(b.y - e.y) < .035f) { e.active = false; b.active = false; score += 10 } } }
                bullets.removeAll { !it.active || it.y < .08f }
                if (enemies.none { it.active }) repeat(7) { enemies.add(Actor(.1f + rng.nextFloat() * .8f, .12f + rng.nextFloat() * .35f)) }
            }
            else -> Unit
        }
    }

    fun handle(key: Int): Boolean {
        if (key == KeyEvent.KEYCODE_BACK) { exit(); return true }
        if (key == KeyEvent.KEYCODE_MENU || key == KeyEvent.KEYCODE_BUTTON_START) { resetGame(); return true }
        if (!started || finished) { if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER || key == KeyEvent.KEYCODE_BUTTON_A) { if (finished) resetGame(); started = true; message = ""; invalidate(); return true }; return true }
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> when (game.mode) {
                GameMode.MEMORY, GameMode.PUZZLE -> cursor = (cursor / 4) * 4 + (cursor % 4 - 1).coerceAtLeast(0)
                GameMode.ADVENTURE -> choice = 0
                GameMode.MAZE -> moveMaze(-1, 0)
                GameMode.BREAKOUT -> paddleX = (paddleX - .05f).coerceAtLeast(.12f)
                GameMode.DUCK -> crossX = (crossX - .045f).coerceAtLeast(.08f)
                GameMode.RACE -> raceCarX = (raceCarX - .045f).coerceAtLeast(.30f)
                GameMode.SNAKE -> if (snakeDx == 0) { snakeDx = -1; snakeDy = 0 }
                GameMode.BUBBLE -> bubbleAim = (bubbleAim - 1).coerceAtLeast(0)
                GameMode.MATCH3 -> matchCursor = if (matchCursor % 7 == 0) matchCursor else matchCursor - 1
                GameMode.TANK, GameMode.SHOOTER -> { px = (px - .045f).coerceAtLeast(.08f); facingX = -1f; facingY = 0f; tankAngle = 270f }
                else -> px = (px - .045f).coerceAtLeast(.08f)
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> when (game.mode) {
                GameMode.MEMORY, GameMode.PUZZLE -> cursor = (cursor / 4) * 4 + (cursor % 4 + 1).coerceAtMost(3)
                GameMode.ADVENTURE -> choice = 1
                GameMode.MAZE -> moveMaze(1, 0)
                GameMode.BREAKOUT -> paddleX = (paddleX + .05f).coerceAtMost(.88f)
                GameMode.DUCK -> crossX = (crossX + .045f).coerceAtMost(.92f)
                GameMode.RACE -> raceCarX = (raceCarX + .045f).coerceAtMost(.70f)
                GameMode.SNAKE -> if (snakeDx == 0) { snakeDx = 1; snakeDy = 0 }
                GameMode.BUBBLE -> bubbleAim = (bubbleAim + 1).coerceAtMost(7)
                GameMode.MATCH3 -> matchCursor = if (matchCursor % 7 == 6) matchCursor else matchCursor + 1
                GameMode.TANK, GameMode.SHOOTER -> { px = (px + .045f).coerceAtMost(.92f); facingX = 1f; facingY = 0f; tankAngle = 90f }
                else -> px = (px + .045f).coerceAtMost(.92f)
            }
            KeyEvent.KEYCODE_DPAD_UP -> when (game.mode) {
                GameMode.MEMORY, GameMode.PUZZLE -> cursor = (cursor - 4).coerceAtLeast(0)
                GameMode.DUCK -> crossY = (crossY - .045f).coerceAtLeast(.15f)
                GameMode.MAZE -> moveMaze(0, -1)
                GameMode.TANK -> { py = (py - .035f).coerceAtLeast(.18f); facingX = 0f; facingY = -1f; tankAngle = 0f }
                GameMode.PLATFORM -> if (grounded || jumpV == 0f) { jumpV = -.045f; grounded = false }
                GameMode.SNAKE -> if (snakeDy == 0) { snakeDx = 0; snakeDy = -1 }
                GameMode.MATCH3 -> matchCursor = (matchCursor - 7).coerceAtLeast(0)
                GameMode.DINO -> if (py >= .75f) { jumpV = -.055f; grounded = false }
                GameMode.SHOOTER -> { py = (py - .04f).coerceAtLeast(.18f); facingX = 0f; facingY = -1f }
                else -> py = (py - .04f).coerceAtLeast(.15f)
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> when (game.mode) {
                GameMode.MEMORY, GameMode.PUZZLE -> cursor = (cursor + 4).coerceAtMost(15)
                GameMode.DUCK -> crossY = (crossY + .045f).coerceAtMost(.78f)
                GameMode.MAZE -> moveMaze(0, 1)
                GameMode.TANK -> { py = (py + .035f).coerceAtMost(.78f); facingX = 0f; facingY = 1f; tankAngle = 180f }
                GameMode.SHOOTER -> { py = (py + .04f).coerceAtMost(.80f); facingX = 0f; facingY = 1f }
                GameMode.SNAKE -> if (snakeDy == 0) { snakeDx = 0; snakeDy = 1 }
                GameMode.MATCH3 -> matchCursor = (matchCursor + 7).coerceAtMost(41)
                else -> py = (py + .04f).coerceAtMost(.80f)
            }
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_BUTTON_A -> action()
            else -> return false
        }
        invalidate(); return true
    }

    private fun moveMaze(dx: Int, dy: Int) {
        val nx = mazeX + dx; val ny = mazeY + dy
        if (nx in 0..7 && ny in 0..7 && maze[ny][nx] != '#') { mazeX = nx; mazeY = ny; score++
            if (mazeX == 6 && mazeY == 6) endGame("MAZE ESCAPED!") }
    }
    private fun action() {
        when (game.mode) {
            GameMode.DINO -> { if (py >= .75f) { jumpV = -.055f; grounded = false } }
            GameMode.BUBBLE -> {
                val target=(0 until 48).filter{bubbleGrid[it]>=0&&it%8==bubbleAim}.minByOrNull{it/8} ?: -1
                if(target>=0){val color=bubbleGrid[target];val todo=mutableListOf(target);val seen=mutableSetOf<Int>()
                    while(todo.isNotEmpty()){val n=todo.removeAt(todo.lastIndex);if(!seen.add(n)||bubbleGrid[n]!=color)continue;val r=n/8;val col=n%8
                        listOf(if(r>0)n-8 else -1,if(r<5)n+8 else -1,if(col>0)n-1 else -1,if(col<7)n+1 else -1).filter{it>=0}.forEach{if(it !in seen&&bubbleGrid[it]==color)todo.add(it)}
                    }
                    if(seen.size>=2){seen.forEach{bubbleGrid[it]=-1};score+=seen.size*5}else lives--
                    if(lives<=0)endGame("BUBBLE GAME OVER")
                }
            }
            GameMode.MATCH3 -> {
                val other=if(matchCursor%7<6)matchCursor+1 else matchCursor-1
                val tmp=matchGrid[matchCursor];matchGrid[matchCursor]=matchGrid[other];matchGrid[other]=tmp
                val clear=mutableSetOf<Int>()
                for(r in 0 until 6)for(col in 0 until 7){val i=r*7+col;val v=matchGrid[i]
                    if(col<=4&&matchGrid[i+1]==v&&matchGrid[i+2]==v)clear.addAll(listOf(i,i+1,i+2))
                    if(r<=3&&matchGrid[i+7]==v&&matchGrid[i+14]==v)clear.addAll(listOf(i,i+7,i+14))
                }
                clear.forEach{matchGrid[it]=rng.nextInt(6)};score+=clear.size*2
            }
            GameMode.STACK -> {
                val overlap=(stackWidth-abs(stackOffset)*.5f).coerceAtLeast(0f)
                if(overlap<.045f){endGame("STACK COLLAPSED!");return}
                stackWidth=overlap;stackOffset=0f;stackLayers++;score+=10
                if(stackLayers>=18)endGame("NEON TOWER COMPLETE!")
            }
            GameMode.DUCK -> {
                val hit = targets.firstOrNull { it.active && abs(it.x - crossX) < .065f && abs(it.y - crossY) < .065f }
                if (hit != null) { hit.active = false; score += 10; hit.x = .1f + rng.nextFloat() * .8f; hit.y = .18f + rng.nextFloat() * .5f; hit.active = true }
                else { lives--; if (lives <= 0) endGame("TARGET PRACTICE OVER") }
            }
            GameMode.TANK, GameMode.SHOOTER -> bullets.add(Actor(px, py, facingX * .018f, facingY * .018f))
            GameMode.MEMORY -> flipCard()
            GameMode.PUZZLE -> {
                val blank = tiles.indexOf(0)
                if (abs(blank / 4 - cursor / 4) + abs(blank % 4 - cursor % 4) == 1) { tiles[blank] = tiles[cursor]; tiles[cursor] = 0; score++; if (tiles.take(15).withIndex().all { it.value == it.index + 1 }) endGame("PUZZLE SOLVED!") }
            }
            GameMode.ADVENTURE -> { storyStep++; score += if (choice == 0) 5 else 3; if (storyStep >= 4) endGame("ADVENTURE COMPLETE!") }
            GameMode.BREAKOUT -> if (!ballLaunched) { ballLaunched = true; ballX = paddleX; ballY = .78f }
            else -> score++
        }
        invalidate()
    }
    private fun flipCard() {
        if (mismatchTicks > 0) return
        if (matched[cursor] || revealed[cursor]) return
        revealed[cursor] = true
        if (firstCard == -1) firstCard = cursor
        else {
            if (cards[firstCard] == cards[cursor]) { matched[firstCard] = true; matched[cursor] = true; score += 20; firstCard = -1; if (matched.all { it }) endGame("ALL PAIRS FOUND!") }
            else mismatchTicks = 35
        }
    }
    private fun endGame(text: String) { finished = true; started = false; message = text + "  •  SCORE " + score; postInvalidateOnAnimation() }
}