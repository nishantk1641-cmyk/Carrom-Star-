package com.carromstar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlin.math.*

private enum class Kind { WHITE, BLACK, QUEEN, STRIKER }
private data class Coin(val kind:Kind,var x:Float,var y:Float,var vx:Float=0f,var vy:Float=0f,var alive:Boolean=true)
private class Carrom {
 val coins=mutableListOf<Coin>(); var turn=0; val score=intArrayOf(0,0); var shots=0; var moving=false; var over=false
 var message="Tap baseline to position striker. Drag to aim and release to shoot."
 private val holes=listOf(.075f to .075f,.925f to .075f,.075f to .925f,.925f to .925f)
 init { reset() }
 fun reset(){coins.clear();score[0]=0;score[1]=0;turn=0;shots=0;moving=false;over=false
  coins.add(Coin(Kind.QUEEN,.5f,.5f))
  for(i in 0..17){val a=Math.toRadians(i*20.0);val r=if(i<6) .045f else .085f
   coins.add(Coin(if(i%2==0)Kind.WHITE else Kind.BLACK,.5f+cos(a).toFloat()*r,.5f+sin(a).toFloat()*r))}
  coins.add(Coin(Kind.STRIKER,.5f,.84f));message="Player 1 starts. Aim and flick." }
 fun place(x:Float){if(moving||over)return;coins.last().x=x.coerceIn(.18f,.82f);coins.last().y=.84f}
 fun shoot(dx:Float,dy:Float){if(moving||over)return;val c=coins.last();val d=hypot(dx,dy).coerceAtLeast(.001f);val power=d.coerceIn(.02f,.34f)*2f
 c.vx=-dx/d*power;c.vy=-dy/d*power;moving=true;shots++;message="Shot $shots • Player ${turn+1}"}
 fun step(dt:Float){if(!moving)return
  repeat(4){val h=dt.coerceAtMost(.04f)/4
   coins.filter{it.alive}.forEach{c->c.x+=c.vx*h;c.y+=c.vy*h
    if(c.x<.105f){c.x=.105f;c.vx=abs(c.vx)*.88f};if(c.x>.895f){c.x=.895f;c.vx=-abs(c.vx)*.88f}
    if(c.y<.105f){c.y=.105f;c.vy=abs(c.vy)*.88f};if(c.y>.895f){c.y=.895f;c.vy=-abs(c.vy)*.88f}}
   val a=coins.filter{it.alive}
   for(i in a.indices)for(j in i+1 until a.size){val p=a[i];val q=a[j];val dx=q.x-p.x;val dy=q.y-p.y;val d=hypot(dx,dy);if(d in .0001f.. .038f){val nx=dx/d;val ny=dy/d;val rel=(q.vx-p.vx)*nx+(q.vy-p.vy)*ny;if(rel<0){val imp=-(1.88f)*rel/2;p.vx-=imp*nx;p.vy-=imp*ny;q.vx+=imp*nx;q.vy+=imp*ny};val overlap=.038f-d;p.x-=nx*overlap/2;p.y-=ny*overlap/2;q.x+=nx*overlap/2;q.y+=ny*overlap/2}}
   a.forEach{c->if(c.kind!=Kind.STRIKER&&holes.any{hypot(c.x-it.first,c.y-it.second)<.045f}){c.alive=false;if(c.kind==Kind.WHITE)score[0]++ else if(c.kind==Kind.BLACK)score[1]++ else message="Queen pocketed!"}
    c.vx*=.986f;c.vy*=.986f;if(abs(c.vx)<.0008f)c.vx=0f;if(abs(c.vy)<.0008f)c.vy=0f}
  }
  if(coins.none{it.alive&&hypot(it.vx,it.vy)>.004f}){moving=false;coins.last().apply{x=.5f;y=.84f;vx=0f;vy=0f};turn=1-turn
   if(coins.count{it.alive&&it.kind!=Kind.STRIKER}==0){over=true;message="Match complete! ${score[0]} - ${score[1]}"}else message="Player ${turn+1}: your turn."}
 }
}
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{GameScreen()}}}
@Composable private fun GameScreen(){
 val game= remember{Carrom()};var refresh by remember{mutableIntStateOf(0)};var drag by remember{mutableStateOf<Offset?>(null)}
 LaunchedEffect(Unit){var last=System.nanoTime();while(true){val now=System.nanoTime();game.step(((now-last)/1e9).toFloat());last=now;refresh++;delay(16)}}
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFE5B56E),background=Color(0xFF101612),surface=Color(0xFF202A23))){
 Column(Modifier.fillMaxSize().background(Color(0xFF101612)).padding(16.dp)){
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   Column{Text("CARROM STAR",fontSize=25.sp,fontWeight=FontWeight.Black,color=Color(0xFFE5B56E));Text("Offline Carrom",color=Color.LightGray,fontSize=12.sp)}
   TextButton(onClick={game.reset();refresh++}){Text("NEW GAME")}
  }
  Row(Modifier.fillMaxWidth().padding(vertical=12.dp),horizontalArrangement=Arrangement.SpaceBetween){
   Text("PLAYER 1  ${game.score[0]}",color=if(game.turn==0)Color(0xFFE5B56E) else Color.White,fontWeight=FontWeight.Bold)
   Text("PLAYER 2  ${game.score[1]}",color=if(game.turn==1)Color(0xFFE5B56E) else Color.White,fontWeight=FontWeight.Bold)
  }
  Text(game.message,color=Color.White,fontSize=13.sp,modifier=Modifier.padding(bottom=10.dp))
  Canvas(Modifier.fillMaxWidth().weight(1f).aspectRatio(1f)
   .pointerInput(Unit){detectDragGestures(onDragStart={drag=Offset(it.x/size.width,it.y/size.height)},onDrag={c,_->drag=Offset(c.position.x/size.width,c.position.y/size.height)},onDragEnd={drag?.let{game.place(it.x);game.shoot((it.x-.5f)*.8f,(it.y-.84f)*.8f)};drag=null})}
   .pointerInput(Unit){detectTapGestures{game.place(it.x/size.width);refresh++}}){
   val w=size.width;val h=size.height
   drawRoundRect(Color(0xFF57341F),size=size,cornerRadius=androidx.compose.ui.geometry.CornerRadius(20f))
   drawRoundRect(Color(0xFFE0B982),topLeft=Offset(w*.055f,h*.055f),size=androidx.compose.ui.geometry.Size(w*.89f,h*.89f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(10f))
   drawRoundRect(Color(0xFFF0DDBA),topLeft=Offset(w*.105f,h*.105f),size=androidx.compose.ui.geometry.Size(w*.79f,h*.79f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(8f))
   drawCircle(Color(0xFFB77D46),w*.1f,Offset(w*.5f,h*.5f),style=Stroke(w*.004f))
   listOf(.075f to .075f,.925f to .075f,.075f to .925f,.925f to .925f).forEach{drawCircle(Color(0xFF21170F),w*.043f,Offset(w*it.first,h*it.second))}
   game.coins.filter{it.alive}.forEach{c->val col=when(c.kind){Kind.WHITE->Color(0xFFFFF3DD);Kind.BLACK->Color(0xFF242A27);Kind.QUEEN->Color(0xFFB92735);Kind.STRIKER->Color(0xFFE5B56E)}
    val r=if(c.kind==Kind.STRIKER).027f else .019f
    drawCircle(Color(0x55000000),w*r,Offset(w*c.x+w*.003f,h*c.y+w*.003f));drawCircle(col,w*r,Offset(w*c.x,h*c.y))}
   drag?.let{drawLine(Color.Red,Offset(w*.5f,h*.84f),Offset(w*it.x,h*it.y),w*.006f)}
  }
  Spacer(Modifier.height(12.dp));Text("HOW TO PLAY",color=Color(0xFFE5B56E),fontWeight=FontWeight.Bold)
  Text("Tap near the bottom line to place the striker. Drag from the board and release to shoot. Pocket coins to score. Players alternate turns.",fontSize=12.sp,color=Color.LightGray)
  Spacer(Modifier.height(12.dp));Button(onClick={game.reset()},modifier=Modifier.fillMaxWidth()){Text("RESET MATCH")}
 }
 }
}
