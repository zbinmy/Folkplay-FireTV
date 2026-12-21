package com.zbinmy.tvcad
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
 private val colors=intArrayOf(0xFF5B5FEF.toInt(),0xFF00A896.toInt(),0xFFFF8A3D.toInt(),0xFFCE5C9F.toInt(),0xFF3F86D9.toInt(),0xFF8B6BD6.toInt())
 private var category="ALL"
 private lateinit var list:LinearLayout
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.decorView.systemUiVisibility=5894
 val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(36,22,36,18);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xFF151936.toInt(),0xFF252D5A.toInt()))}
 val header=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
 header.addView(TextView(this).apply{text="TV";textSize=24f;typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setTextColor(Color.WHITE);background=GradientDrawable().apply{setColor(0xFFFF8A3D.toInt());cornerRadius=16f}},LinearLayout.LayoutParams(58,50))
 val titles=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(14,0,0,0)}
 titles.addView(TextView(this).apply{text="TVCAD ARCADE";textSize=28f;typeface=Typeface.DEFAULT_BOLD;setTextColor(Color.WHITE)})
 titles.addView(TextView(this).apply{text="PLAY • EXPLORE • HAVE FUN";textSize=12f;setTextColor(0xFFBFC7EE.toInt())})
 header.addView(titles);root.addView(header)
 val count=TextView(this).apply{text="${ArcadeCatalog.games.size} ARCADE GAMES • USE YOUR TV REMOTE";textSize=14f;setTextColor(0xFFFFD166.toInt());setPadding(2,12,0,10)};root.addView(count)
 val catScroll=HorizontalScrollView(this).apply{isHorizontalScrollBarEnabled=false};val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
 listOf("ALL","ARCADE","ACTION","RACING","PUZZLE").forEach{c->val chip=TextView(this).apply{text=c;textSize=12f;typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setTextColor(Color.WHITE);setPadding(15,9,15,9);isFocusable=true;isFocusableInTouchMode=true;background=chipBg(c==category);setOnClickListener{category=c;render(count)}};val p=LinearLayout.LayoutParams(-2,42);p.rightMargin=7;row.addView(chip,p)}
 catScroll.addView(row);root.addView(catScroll,LinearLayout.LayoutParams(-1,48))
 list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};val scroll=ScrollView(this).apply{isVerticalScrollBarEnabled=false;addView(list)};root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 root.addView(TextView(this).apply{text="REMOTE: D-PAD BROWSE     OK PLAY     BACK MENU";textSize=12f;setTextColor(0xFFBFC7EE.toInt());gravity=Gravity.CENTER;setPadding(0,8,0,0)})
 setContentView(root);render(count)}
 private fun chipBg(active:Boolean)=GradientDrawable().apply{setColor(if(active)0xFFFF8A3D.toInt() else 0xFF343C70.toInt());cornerRadius=22f}
 private fun render(count:TextView){list.removeAllViews();val games=ArcadeCatalog.games.filter{category=="ALL"||it.category==category};count.text="${games.size} FREE GAMES • PICK ONE TO PLAY"
 games.forEachIndexed{i,g->val card=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(12,7,12,7);background=GradientDrawable().apply{setColor(0xFF30385F.toInt());cornerRadius=15f};isFocusable=true;isFocusableInTouchMode=true;setOnFocusChangeListener{v,f->v.background=GradientDrawable().apply{setColor(if(f)0xFF4A568C.toInt() else 0xFF30385F.toInt());cornerRadius=15f;if(f)setStroke(3,0xFFFFD166.toInt())}};setOnClickListener{startActivity(Intent(this@MainActivity,GameActivity::class.java).putExtra("game_index",ArcadeCatalog.games.indexOf(g)))}}
 val emoji=when(g.mode){GameMode.RACE->"🏎";GameMode.TANK->"🛡";GameMode.DUCK->"🎯";GameMode.PLATFORM->"🦘";GameMode.MAZE->"🧭";GameMode.BREAKOUT->"🧱";GameMode.MEMORY->"🧠";GameMode.PUZZLE->"🧩";GameMode.ADVENTURE->"🗺";GameMode.SHOOTER->"🚀";GameMode.SNAKE->"🐍";GameMode.DINO->"🦖";GameMode.BUBBLE->"🫧";GameMode.MATCH3->"🍓";GameMode.STACK->"🟪"}
 card.addView(TextView(this).apply{text=emoji;textSize=26f;gravity=Gravity.CENTER;background=GradientDrawable().apply{setColor(this@MainActivity.colors[i%this@MainActivity.colors.size]);cornerRadius=13f}},LinearLayout.LayoutParams(58,54))
 val info=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(13,0,0,0)}
 info.addView(TextView(this).apply{text=g.title;textSize=17f;typeface=Typeface.DEFAULT_BOLD;setTextColor(Color.WHITE)})
 info.addView(TextView(this).apply{text=g.subtitle;textSize=12f;setTextColor(0xFFD0D6F3.toInt())})
 card.addView(info,LinearLayout.LayoutParams(0,-2,1f));card.addView(TextView(this).apply{text="PLAY ›";textSize=13f;typeface=Typeface.DEFAULT_BOLD;setTextColor(0xFFFFD166.toInt())})
 val p=LinearLayout.LayoutParams(-1,70);p.bottomMargin=8;list.addView(card,p)}
 list.getChildAt(0)?.post{list.getChildAt(0).requestFocus()}}
}