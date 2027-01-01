package com.heavyequipment.soldier;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import java.util.*;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility(5894|1024|512); setContentView(new GameView());}
 class GameView extends View {
  Paint p=new Paint(3); Random rng=new Random(); float px=170, py=420, joyX,joyY; int hp=100, ammo=60, score=0, wave=1; boolean firing=false, riding=false; long last=System.currentTimeMillis(); ArrayList<float[]> enemies=new ArrayList<>(), bullets=new ArrayList<>(); String weapon="M16 3점사";
  GameView(){super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE,null); for(int i=0;i<5;i++) spawn();}
  void spawn(){enemies.add(new float[]{900+rng.nextInt(500),430+rng.nextInt(60),35+rng.nextInt(25)});}
  void paintText(Canvas c,String s,float x,float y,int size,int color){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));c.drawText(s,x,y,p);}
  protected void onDraw(Canvas c){super.onDraw(c); float w=getWidth(),h=getHeight();
   p.setShader(new LinearGradient(0,0,0,h,Color.rgb(50,67,76),Color.rgb(18,24,29),Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
   // industrial skyline
   p.setColor(Color.rgb(37,44,47)); for(int i=0;i<9;i++){float x=i*150-(score%150);c.drawRect(x,180+(i%3)*35,x+95,h-115,p);p.setColor(Color.rgb(65,72,72));c.drawRect(x+15,210+(i%3)*35,x+30,225+(i%3)*35,p);p.setColor(Color.rgb(37,44,47));}
   p.setColor(Color.rgb(76,72,58));c.drawRect(0,h-105,w,h,p);p.setColor(Color.rgb(150,130,83));for(int i=0;i<12;i++)c.drawRect(i*130-(score%130),h-55,i*130+55-(score%130),h-48,p);
   // soldier
   float sy=h-170; p.setColor(Color.rgb(32,54,42));c.drawRoundRect(px-20,sy-55,px+20,sy+8,12,12,p);p.setColor(Color.rgb(48,68,48));c.drawCircle(px,sy-68,19,p);p.setColor(Color.rgb(20,27,22));c.drawRect(px+12,sy-58,px+66,sy-51,p);
   if(riding){p.setColor(Color.rgb(173,113,35));c.drawRoundRect(px-80,sy-65,px+100,sy+10,12,12,p);p.setColor(Color.DKGRAY);c.drawCircle(px-45,sy+10,20,p);c.drawCircle(px+65,sy+10,20,p);p.setColor(Color.BLACK);c.drawRect(px+10,sy-58,px+80,sy-51,p);}
   for(float[] e:enemies){p.setColor(Color.rgb(104,54,49));c.drawRoundRect(e[0]-e[2],e[1]-e[2],e[0]+e[2],e[1]+e[2],20,20,p);p.setColor(Color.rgb(235,180,80));c.drawCircle(e[0]+12,e[1]-8,5,p);}
   p.setColor(Color.YELLOW);for(float[] b:bullets)c.drawRoundRect(b[0],b[1],b[0]+24,b[1]+5,3,3,p);
   p.setColor(Color.argb(170,0,0,0));c.drawRoundRect(15,15,350,95,12,12,p);paintText(c,"중장비 솔져  |  WAVE "+wave,30,48,22,Color.WHITE);paintText(c,"HP "+hp+"    "+weapon+"    SCORE "+score,30,78,17,Color.WHITE);
   // controls
   p.setColor(Color.argb(90,255,255,255));c.drawCircle(95,h-95,58,p);c.drawCircle(95+joyX,h-95+joyY,24,p);
   button(c,w-95,h-95,"공격");button(c,w-220,h-95,"필살기1");button(c,w-345,h-95,"필살기2");
   paintText(c,riding?"중장비 탑승 중":"근처 중장비에 접근해 탑승",w-420,38,16,Color.WHITE);
  }
  void button(Canvas c,float x,float y,String t){p.setColor(Color.argb(150,180,65,35));c.drawCircle(x,y,48,p);paintText(c,t,x-32,y+7,17,Color.WHITE);}
  public boolean onTouchEvent(android.view.MotionEvent e){float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight(); if(e.getAction()==0||e.getAction()==2){if(x<190&&y>h-190){joyX=Math.max(-35,Math.min(35,x-95));joyY=Math.max(-35,Math.min(35,y-(h-95)));}else if(x>w-150&&y>h-160){fire();}else if(x>w-280&&y>h-160){special(1);}else if(x>w-410&&y>h-160){special(2);}invalidate();return true;}if(e.getAction()==1){joyX=joyY=0;invalidate();return true;}return true;}
  void fire(){if(ammo<=0)return;ammo--; bullets.add(new float[]{px+55,getHeight()-225});}
  void special(int n){for(float[] e:enemies)e[2]-=n==1?25:12; if(n==2)hp=Math.min(100,hp+15);}
  public void computeScroll(){}
 }
}
