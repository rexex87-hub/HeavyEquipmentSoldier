package com.heavyequipment.soldier;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.os.Handler;
import java.util.*;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility(5894|1024|512); setContentView(new GameView());}
 class GameView extends View {
  Paint p=new Paint(3); Random rng=new Random(); Handler handler=new Handler();
  float px=170, joyX,joyY; int hp=100, ammo=90, score=0, stage=1, kills=0;
  boolean riding=false, gameOver=false, victory=false, finalBossDefeated=false;
  long lastShot=0; ArrayList<Enemy> enemies=new ArrayList<>(); ArrayList<float[]> bullets=new ArrayList<>();
  String weapon="M16 3점사";
  class Enemy {float x,y,size,hp,maxHp,speed; boolean boss; Enemy(float x,float y,float size,float hp,float speed,boolean boss){this.x=x;this.y=y;this.size=size;this.hp=hp;this.maxHp=hp;this.speed=speed;this.boss=boss;}}
  Runnable loop=new Runnable(){public void run(){updateGame();invalidate();handler.postDelayed(this,33);}};
  GameView(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);for(int i=0;i<4;i++)spawn(false);handler.post(loop);}
  void spawn(boolean boss){
   float scale=1f+(stage-1)*0.035f;
   float size=(boss?105:38+rng.nextInt(17))*scale;
   float ehp=(boss?420:75)*scale*(boss?1:1);
   enemies.add(new Enemy(getWidth()+260+rng.nextInt(260),getHeight()>0?getHeight()-170-rng.nextInt(85):430,size,ehp,(boss?0.65f:1.0f+stage*0.035f),boss));
  }
  void updateGame(){
   if(gameOver||victory)return;
   for(Enemy e:enemies){e.x-=e.speed; if(e.x<px+55&&e.x>px-35){hp-=e.boss?0.7f:0.25f;if(hp<=0){hp=0;gameOver=true;}}}
   for(int i=bullets.size()-1;i>=0;i--){float[] b=bullets.get(i);b[0]+=19;boolean hit=false;
    for(int j=enemies.size()-1;j>=0;j--){Enemy e=enemies.get(j);if(Math.abs(b[0]-e.x)<e.size&&Math.abs(b[1]-e.y)<e.size){e.hp-=e.boss?22:38;hit=true;if(e.hp<=0){enemies.remove(j);score+=e.boss?1000:100;kills++;if(e.boss){if(stage==30){finalBossDefeated=true;victory=true;}else advanceStage();}}break;}}
    if(hit||b[0]>getWidth()+30)bullets.remove(i);
   }
   if(enemies.isEmpty()&&!gameOver&&!victory){if(stage>=30){victory=true;}else{advanceStage();}}
   if(enemies.size()<Math.min(5,2+stage/5)&&rng.nextInt(100)<3)spawn(false);
  }
  void advanceStage(){stage++;if(stage>30){stage=30;victory=true;return;}kills=0;enemies.clear();bullets.clear();if(stage%5==0)spawn(true);else for(int i=0;i<Math.min(3+stage/4,7);i++)spawn(false);}
  void paintText(Canvas c,String s,float x,float y,int size,int color){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));c.drawText(s,x,y,p);}
  protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();
   p.setShader(new LinearGradient(0,0,0,h,Color.rgb(50,67,76),Color.rgb(18,24,29),Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
   p.setColor(Color.rgb(37,44,47));for(int i=0;i<9;i++){float x=i*150-(score%150);c.drawRect(x,180+(i%3)*35,x+95,h-115,p);}
   p.setColor(Color.rgb(76,72,58));c.drawRect(0,h-105,w,h,p);p.setColor(Color.rgb(150,130,83));for(int i=0;i<12;i++)c.drawRect(i*130-(score%130),h-55,i*130+55-(score%130),h-48,p);
   float sy=h-170;p.setColor(Color.rgb(32,54,42));c.drawRoundRect(px-20,sy-55,px+20,sy+8,12,12,p);p.setColor(Color.rgb(48,68,48));c.drawCircle(px,sy-68,19,p);p.setColor(Color.BLACK);c.drawRect(px+12,sy-58,px+66,sy-51,p);
   for(Enemy e:enemies){p.setColor(e.boss?Color.rgb(75,35,35):Color.rgb(104,54,49));c.drawRoundRect(e.x-e.size,e.y-e.size,e.x+e.size,e.y+e.size,24,24,p);p.setColor(Color.rgb(245,170,55));c.drawCircle(e.x+e.size*.35f,e.y-e.size*.2f,Math.max(5,e.size*.12f),p);if(e.boss){p.setColor(Color.RED);c.drawRect(e.x-e.size,e.y-e.size-18,e.x-e.size+2*e.size*e.hp/e.maxHp,e.y-e.size-10,p);}}
   p.setColor(Color.YELLOW);for(float[] b:bullets)c.drawRoundRect(b[0],b[1],b[0]+24,b[1]+5,3,3,p);
   p.setColor(Color.argb(175,0,0,0));c.drawRoundRect(15,15,390,102,12,12,p);paintText(c,"중장비 솔져  |  STAGE "+stage+"/30",30,48,22,Color.WHITE);paintText(c,"HP "+hp+"    "+weapon+"    SCORE "+score,30,80,17,Color.WHITE);
   p.setColor(Color.argb(90,255,255,255));c.drawCircle(95,h-95,58,p);c.drawCircle(95+joyX,h-95+joyY,24,p);
   button(c,w-95,h-95,"공격");button(c,w-220,h-95,"필살기1");button(c,w-345,h-95,"필살기2");
   if(gameOver||victory){p.setColor(Color.argb(210,0,0,0));c.drawRect(0,0,w,h,p);paintText(c,victory?"MISSION COMPLETE!":"GAME OVER",w/2-150,h/2-25,38,Color.WHITE);if(victory){paintText(c,"최종 보스 격파! 작전 지역을 탈환했다.",w/2-190,h/2+18,19,Color.WHITE);paintText(c,"중장비 솔져 - 임무 완수",w/2-145,h/2+52,20,Color.YELLOW);}paintText(c,"터치하여 다시 시작",w/2-105,h/2+90,20,Color.YELLOW);}
  }
  void button(Canvas c,float x,float y,String t){p.setColor(Color.argb(150,180,65,35));c.drawCircle(x,y,48,p);paintText(c,t,x-32,y+7,17,Color.WHITE);}
  public boolean onTouchEvent(MotionEvent e){float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();if(e.getAction()==0||e.getAction()==2){if(gameOver||victory){if(e.getAction()==0)restart();return true;}if(x<190&&y>h-190){joyX=Math.max(-35,Math.min(35,x-95));joyY=Math.max(-35,Math.min(35,y-(h-95)));px=Math.max(60,Math.min(w-450,px+joyX*.04f));}else if(x>w-150&&y>h-160){fire();}else if(x>w-280&&y>h-160){special(1);}else if(x>w-410&&y>h-160){special(2);}invalidate();return true;}if(e.getAction()==1){joyX=joyY=0;invalidate();return true;}return true;}
  void fire(){long now=System.currentTimeMillis();if(now-lastShot<160)return;lastShot=now;bullets.add(new float[]{px+55,getHeight()-225});}
  void special(int n){for(Enemy e:enemies)e.hp-=n==1?90:45;if(n==2)hp=Math.min(100,hp+15);}
  void restart(){hp=100;score=0;stage=1;gameOver=false;victory=false;finalBossDefeated=false;enemies.clear();bullets.clear();for(int i=0;i<4;i++)spawn(false);}
  @Override protected void onDetachedFromWindow(){handler.removeCallbacks(loop);super.onDetachedFromWindow();}
 }
}