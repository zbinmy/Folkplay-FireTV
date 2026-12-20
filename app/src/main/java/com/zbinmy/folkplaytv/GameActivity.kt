package com.zbinmy.folkplaytv

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.KeyEvent
import android.view.View
import kotlin.random.Random

class GameActivity : Activity() {
 private lateinit var game:GameCanvas
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.decorView.systemUiVisibility=5894
 val index=intent.getIntExtra("game_index",0).coerceIn(0,ArcadeCatalog.games.lastIndex)
 game=GameCanvas(this,index){finish()};setContentView(game);game.isFocusable=true;game.requestFocus()}
 override fun onKeyDown(keyCode:Int,event:KeyEvent?):Boolean { if(keyCode==KeyEvent.KEYCODE_BACK){finish();return true};return game.handle(keyCode)||super.onKeyDown(keyCode,event)}
}

private class GameCanvas(context:android.content.Context, private val index:Int, private val exit:()->Unit):View(context) {
 private val game=ArcadeCatalog.games[index]
 private val p=Paint(Paint.ANTI_ALIAS_FLAG)
 private val rng=Random(index+System.currentTimeMillis().toInt())
 private var score=0
 private var lives=3
 private var x=0.5f
 private var y=0.72f
 private var cursor=4
 private var frame=0
 private var direction=0
 private var paused=false
 private var message="READY?  PRESS OK TO START"
 private var started=false
 private var targets=MutableList(5){Pair(rng.nextFloat(),0.2f+rng.nextFloat()*0.55f)}
 private var obstacles=MutableList(4){Pair(rng.nextFloat(),rng.nextFloat())}
 private var cards=IntArray(16){it/2}.also{it.shuffle(rng)}
 private var revealed=mutableSetOf<Int>()
 private var matched=mutableSetOf<Int>()
 private var ballX=0.5f
 private var ballY=0.5f
 private var ballDx=0.009f
 private var ballDy=0.012f
 private var tiles=IntArray(16){if(it==15)0 else it+1}.also{it.shuffle(rng)}
 private var storyStep=0
 private var tankAngle=0f
 private var jumpVelocity=0f
 private var playerY=0.72f
 private var bullets= mutableListOf<Pair<Float,Float>>()
 private val bg=0xFF17203D.toInt()
 private fun color(c:Long)=c.toInt()
 override fun onDraw(c:Canvas){super.onDraw(c);val w=width.toFloat();val h=height.toFloat();c.drawColor(bg)
 text(c,"TVCAD  •  ${game.title.uppercase()}",34f,48f,0xFFFFFFFF.toInt(),26f,true)
 text(c,"SCORE  $score     LIVES  $lives",34f,82f,0xFFFFD166.toInt(),18f,true)
 when(game.mode){
 GameMode.DUCK->drawDuck(c,w,h)
 GameMode.RACE->drawRace(c,w,h)
 GameMode.TANK->drawTank(c,w,h)
 GameMode.MAZE->drawMaze(c,w,h)
 GameMode.PLATFORM->drawPlatform(c,w,h)
 GameMode.BREAKOUT->drawBreakout(c,w,h)
 GameMode.MEMORY->drawMemory(c,w,h)
 GameMode.PUZZLE->drawPuzzle(c,w,h)
 GameMode.ADVENTURE->drawAdventure(c,w,h)
 GameMode.SHOOTER->drawShooter(c,w,h)
 }
 if(!started){panel(c,w,h,message)}
 text(c,"D-PAD MOVE   •   OK ACTION   •   BACK MENU",34f,h-24,0xFFD4DCF8.toInt(),14f,true)
 if(started&&!paused){frame++;if(game.mode==GameMode.RACE||game.mode==GameMode.SHOOTER)tick();postInvalidateDelayed(35)}
 }
 private fun text(c:Canvas,s:String,x:Float,y:Float,col:Int,size:Float,bold:Boolean=false){p.color=col;p.textSize=size;p.typeface=if(bold)android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT;c.drawText(s,x,y,p)}
 private fun box(c:Canvas,l:Float,t:Float,r:Float,b:Float,col:Int,rad:Float=12f){p.color=col;c.drawRoundRect(RectF(l,t,r,b),rad,rad,p)}
 private fun circle(c:Canvas,x:Float,y:Float,r:Float,col:Int){p.color=col;c.drawCircle(x,y,r,p)}
 private fun panel(c:Canvas,w:Float,h:Float,s:String){box(c,w*.2f,h*.37f,w*.8f,h*.61f,0xEE303C70.toInt(),20f);text(c,s,w*.25f,h*.48f,Color.WHITE,22f,true);text(c,"PRESS OK TO BEGIN",w*.34f,h*.55f,0xFFFFD166.toInt(),18f,true)}
 private fun drawDuck(c:Canvas,w:Float,h:Float){box(c,40f,115f,w-40,h-65,0xFF397D59.toInt(),20f);circle(c,w*.18f,h*.25f,34f,0xFF69C6FF.toInt());circle(c,w*.78f,h*.19f,25f,0xFFFFD166.toInt());targets.forEachIndexed{i,t->val tx=t.first*w;val ty=t.second*h;circle(c,tx,ty,22f,if(i%2==0)0xFFFFD166.toInt() else 0xFFFF8A3D.toInt());circle(c,tx,ty,9f,Color.WHITE)};circle(c,x*w,y*h,17f,Color.WHITE);p.color=Color.RED;p.style=Paint.Style.STROKE;p.strokeWidth=3f;c.drawCircle(x*w,y*h,25f,p);p.style=Paint.Style.FILL;text(c,"AIM WITH D-PAD  •  OK TO SHOOT",w*.34f,h-62,Color.WHITE,15f,true)}
 private fun drawRace(c:Canvas,w:Float,h:Float){box(c,w*.25f,112f,w*.75f,h-55,0xFF343B50.toInt(),8f);for(i in 0..5){val yy=130f+i*((h-200f)/6);box(c,w*.495f,yy,w*.505f,yy+30,Color.WHITE,3f)};obstacles.forEach{box(c,w*(.27f+it.first*.42f),125f+it.second*(h-230),w*(.34f+it.first*.42f),165f+it.second*(h-230),0xFFFF8A3D.toInt(),8f)};box(c,w*x-20,h*.73f,w*x+20,h*.83f,0xFF55D6BE.toInt(),9f);text(c,"LEFT / RIGHT TO STEER",w*.36f,h-62,Color.WHITE,15f,true)}
 private fun drawTank(c:Canvas,w:Float,h:Float){box(c,45f,120f,w-45,h-55,0xFF355D48.toInt(),18f);obstacles.forEach{box(c,80+it.first*(w-180),140+it.second*(h-230),110+it.first*(w-180),170+it.second*(h-230),0xFF8B9B78.toInt(),6f)};c.save();c.rotate(tankAngle,x*w,y*h);box(c,x*w-26,y*h-18,x*w+26,y*h+18,0xFFFFD166.toInt(),7f);box(c,x*w-5,y*h-37,x*w+5,y*h+5,0xFF202A35.toInt(),4f);c.restore();bullets.forEach{circle(c,it.first*w,it.second*h,6f,Color.YELLOW)};text(c,"D-PAD DRIVE / AIM   OK FIRE",w*.34f,h-62,Color.WHITE,15f,true)}
 private fun drawMaze(c:Canvas,w:Float,h:Float){val size=8;val cell=minOf((w-180)/size,(h-210)/size);val left=(w-cell*size)/2;val top=130f;for(r in 0 until size)for(col in 0 until size){val wall=(r==0||col==0||r==size-1||col==size-1||((r*7+col*3+index)%11==0&&!(r==1&&col==1)));box(c,left+col*cell+2,top+r*cell+2,left+(col+1)*cell-2,top+(r+1)*cell-2,if(wall)0xFF52618D.toInt() else 0xFF26385B.toInt(),4f)};box(c,left+cell+5,top+cell+5,left+2*cell-5,top+2*cell-5,0xFF55D6BE.toInt(),7f);box(c,left+6*cell+5,top+6*cell+5,left+7*cell-5,top+7*cell-5,0xFFFFD166.toInt(),7f);text(c,"FIND THE EXIT",w*.43f,h-62,Color.WHITE,15f,true)}
 private fun drawPlatform(c:Canvas,w:Float,h:Float){box(c,0f,h*.82f,w,h,0xFF287B64.toInt(),0f);for(i in 0..5){val px=70f+i*(w-150)/5;box(c,px,h*.72f-(i%3)*55,px+110,h*.75f-(i%3)*55,0xFF8B6BD6.toInt(),8f)};circle(c,x*w,playerY*h,19f,0xFFFFD166.toInt());circle(c,w*.83f,h*.25f,13f,0xFF55D6BE.toInt());text(c,"JUMP WITH UP   •   MOVE LEFT / RIGHT",w*.32f,h-62,Color.WHITE,15f,true)}
 private fun drawBreakout(c:Canvas,w:Float,h:Float){for(r in 0..2)for(col in 0..7)if((r*8+col+frame/400)%5!=0)box(c,80f+col*(w-160f)/8f,130f+r*35f,80f+(col+1)*(w-160f)/8f-5f,158f+r*35f,colors((r+col)%6),5f);box(c,w*x-48,h*.82f,w*x+48,h*.85f,0xFF55D6BE.toInt(),8f);circle(c,ballX*w,ballY*h,10f,Color.WHITE)}
 private fun colors(i:Int)=longArrayOf(0xFF5B5FEF,0xFF00A896,0xFFFF8A3D,0xFFCE5C9F,0xFF3F86D9,0xFF8B6BD6)[i].toInt()
 private fun drawMemory(c:Canvas,w:Float,h:Float){val size=4;val cell=minOf((w-180)/4,(h-210)/4);val left=(w-cell*4)/2;val top=125f;for(i in 0..15){val col=i%4;val row=i/4;val shown=i in revealed||i in matched;box(c,left+col*cell+4,top+row*cell+4,left+(col+1)*cell-4,top+(row+1)*cell-4,if(i==cursor)0xFFFF8A3D.toInt() else if(shown)colors(cards[i]%6) else 0xFF45527F.toInt(),10f);if(shown)text(c,(cards[i]+1).toString(),left+col*cell+cell*.4f,top+row*cell+cell*.62f,Color.WHITE,26f,true)}}
 private fun drawPuzzle(c:Canvas,w:Float,h:Float){val cell=minOf((w-180)/4,(h-210)/4);val left=(w-cell*4)/2;val top=125f;for(i in 0..15){val col=i%4;val row=i/4;box(c,left+col*cell+3,top+row*cell+3,left+(col+1)*cell-3,top+(row+1)*cell-3,if(i==cursor)0xFFFF8A3D.toInt() else 0xFF46558B.toInt(),8f);if(tiles[i]!=0)text(c,tiles[i].toString(),left+col*cell+cell*.4f,top+row*cell+cell*.62f,Color.WHITE,24f,true)}}
 private fun drawAdventure(c:Canvas,w:Float,h:Float){box(c,w*.12f,130f,w*.88f,h*.78f,0xFF303C68.toInt(),20f);val lines=listOf("You discover an old map beside a forest path.","A narrow bridge crosses a sparkling river.","A friendly guide offers two possible routes.","You find a hidden chest beneath an ancient tree.");text(c,lines[storyStep%lines.size],w*.17f,h*.37f,Color.WHITE,22f);text(c,"LEFT: EXPLORE   RIGHT: LOOK CLOSER   OK: CONTINUE",w*.23f,h*.57f,0xFFFFD166.toInt(),16f,true)}
 private fun drawShooter(c:Canvas,w:Float,h:Float){for(i in 0..6){val sx=(i*137+frame*2)%w;circle(c,sx,130f+(i*53)%((h-220).toInt().coerceAtLeast(1)),10f,0xFFFF8A3D.toInt())};box(c,x*w-18,h*.78f,x*w+18,h*.84f,0xFF55D6BE.toInt(),8f);bullets.forEach{circle(c,it.first*w,it.second*h,6f,Color.YELLOW)}}
 private fun tick(){if(game.mode==GameMode.RACE){obstacles=obstacles.map{val ny=it.second+.012f;if(ny>1.0f){score+=1;Pair(rng.nextFloat(),0f)}else Pair(it.first,ny)}.toMutableList();if(obstacles.any{it.second>.72f&&kotlin.math.abs(it.first-(x-.5f))<.10f}){lives--;obstacles=obstacles.map{Pair(it.first,0f)}.toMutableList();if(lives<=0){started=false;message="RACE OVER  •  SCORE $score"}}};if(game.mode==GameMode.SHOOTER){bullets=bullets.map{Pair(it.first,it.second-.02f)}.filter{it.second>0}.toMutableList()}}
 fun handle(k:Int):Boolean{if(k==KeyEvent.KEYCODE_BACK){exit();return true};if(!started){if(k==KeyEvent.KEYCODE_DPAD_CENTER||k==KeyEvent.KEYCODE_ENTER){started=true;invalidate();return true};return true}
 when(k){KeyEvent.KEYCODE_DPAD_LEFT->when(game.mode){GameMode.MEMORY,GameMode.PUZZLE->cursor=(cursor/4)*4+(cursor%4-1).coerceAtLeast(0);else->x=(x-.06f).coerceAtLeast(.08f)}
 KeyEvent.KEYCODE_DPAD_RIGHT->when(game.mode){GameMode.MEMORY,GameMode.PUZZLE->cursor=(cursor/4)*4+(cursor%4+1).coerceAtMost(3);else->x=(x+.06f).coerceAtMost(.92f)}
 KeyEvent.KEYCODE_DPAD_UP->when(game.mode){GameMode.MEMORY,GameMode.PUZZLE->cursor=(cursor-4).coerceAtLeast(0);GameMode.TANK->tankAngle-=15f;GameMode.PLATFORM->{jumpVelocity=-.12f;playerY=(playerY-.15f).coerceAtLeast(.35f)};else->y=(y-.06f).coerceAtLeast(.15f)}
 KeyEvent.KEYCODE_DPAD_DOWN->when(game.mode){GameMode.MEMORY,GameMode.PUZZLE->cursor=(cursor+4).coerceAtMost(15);GameMode.TANK->tankAngle+=15f;else->y=(y+.06f).coerceAtMost(.78f)}
 KeyEvent.KEYCODE_DPAD_CENTER,KeyEvent.KEYCODE_ENTER,KeyEvent.KEYCODE_BUTTON_A->action()
 else->return false};invalidate();return true}
 private fun action(){when(game.mode){GameMode.DUCK->{val hit=targets.indexOfFirst{kotlin.math.abs(it.first-x)<.07f&&kotlin.math.abs(it.second-y)<.07f};if(hit>=0){score+=10;targets[hit]=Pair(rng.nextFloat(),.2f+rng.nextFloat()*.5f)}else lives--}
 GameMode.TANK,GameMode.SHOOTER->{bullets.add(Pair(x,y));score+=1}
 GameMode.MEMORY->{if(revealed.size>=2)revealed.clear();if(cursor !in revealed&&!matched.contains(cursor)){revealed.add(cursor);if(revealed.size==2){val a=revealed.toList();if(cards[a[0]]==cards[a[1]]){matched.addAll(a);score+=20;revealed.clear()}}}}
 GameMode.PUZZLE->{val blank=tiles.indexOf(0);if(kotlin.math.abs(blank/4-cursor/4)+kotlin.math.abs(blank%4-cursor%4)==1){tiles[blank]=tiles[cursor];tiles[cursor]=0;score+=1}}
 GameMode.ADVENTURE->{storyStep++;score+=5}
 GameMode.BREAKOUT->{ballDx=if(ballDx>0)-.009f else .009f;score+=1}
 else->{score+=1}}
 if(lives<=0){started=false;message="GAME OVER  •  SCORE $score"}
 if(game.mode==GameMode.MEMORY&&matched.size==16){started=false;message="YOU DID IT!  •  SCORE $score"}
 }
}