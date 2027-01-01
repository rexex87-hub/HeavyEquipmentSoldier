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
  float px=170, joyX,joyY; int hp=100, score=0, mobKills=0, midKills=0;
  boolean gameOver=false, victory=false, bossOut=false;
  long lastShot=0, lastDig=0; int ride=0, frame=0; ArrayList<Enemy> enemies=new ArrayList<>(); ArrayList<float[]> bullets=new ArrayList<>();
  String weapon="M16 3점사";
  // 탑승: 0 보병, 1 불도저, 2 지게차, 3~5 포크레인 소형/중형/대형
  final String[] RIDE_NAME={"보병","불도저","지게차","소형","중형","대형"};
  final int[] RIDE_HEIGHT={200,210,200,170,220,270};
  Bitmap[] rides={load(R.drawable.soldier),load(R.drawable.bulldozer),load(R.drawable.forklift_small),load(R.drawable.excavator_small),load(R.drawable.excavator_medium),load(R.drawable.excavator_large)};
  Bitmap[] mobs={load(R.drawable.mob1),load(R.drawable.mob2),load(R.drawable.mob3),load(R.drawable.mob4),load(R.drawable.mob5)};
  final int[] MOB_HEIGHT={110,85,70,70,110};
  Bitmap[] mids={load(R.drawable.midboss1),load(R.drawable.midboss2),load(R.drawable.midboss3)};
  Bitmap finalBoss=load(R.drawable.finalboss);
  Bitmap background=load(R.drawable.background_city);
  Bitmap load(int id){return BitmapFactory.decodeResource(getResources(),id);}
  float unit(){return getHeight()/720f;}
  float ground(){return getHeight()-105;}
  float playerHeight(){return RIDE_HEIGHT[ride]*unit();}
  float playerHalf(){Bitmap b=rides[ride];return playerHeight()*b.getWidth()/b.getHeight()/2;}
  boolean excavator(){return ride>=3;}
  void image(Canvas c,Bitmap b,float cx,float height){float hw=height*b.getWidth()/b.getHeight()/2;p.setColor(Color.WHITE);c.drawBitmap(b,null,new RectF(cx-hw,ground()-height,cx+hw,ground()),p);}
  class Enemy {int kind; Bitmap img; float x,height,size,hp,maxHp,speed; // kind: 0 잡몹, 1 중간보스, 2 최종보스
   Enemy(int kind,Bitmap img,float height,float hp,float speed){this.kind=kind;this.img=img;this.height=height;this.size=height*img.getWidth()/img.getHeight()*.35f;this.hp=hp;this.maxHp=hp;this.speed=speed;this.x=getWidth()+size+rng.nextInt(260);}}
  Runnable loop=new Runnable(){public void run(){updateGame();invalidate();handler.postDelayed(this,33);}};
  GameView(){super(MainActivity.this);handler.post(loop);}
  @Override protected void onSizeChanged(int w,int h,int ow,int oh){if(enemies.isEmpty()&&!bossOut)for(int i=0;i<4;i++)spawn(0);}
  void spawn(int kind){
   float u=unit(), scale=1f+midKills*0.1f;
   if(kind==0){int n=rng.nextInt(mobs.length);enemies.add(new Enemy(0,mobs[n],MOB_HEIGHT[n]*u,75*scale,(2.2f+midKills*0.15f)*u));}
   else if(kind==1){enemies.add(new Enemy(1,mids[midKills%mids.length],260*u,420*scale,0.9f*u));}
   else{enemies.add(new Enemy(2,finalBoss,380*u,3000,0.7f*u));}
  }
  void updateGame(){
   if(gameOver||victory||getWidth()==0)return;
   frame++;
   float front=ride==0?55:playerHalf()*.6f, back=ride==0?35:playerHalf()*.6f;
   for(Enemy e:enemies){
    e.x-=e.speed;
    if(e.x<-e.size*2)e.x=getWidth()+e.size+100;
    float reach=ride==0?0:e.size*.5f;
    if(e.x<px+front+reach&&e.x>px-back-reach){
     if(ride==1){e.x+=140*unit();e.hp-=15;hp-=1;}
     else if(!excavator()||frame%2==0)hp-=e.kind>0?0.7f:0.25f;
     if(hp<=0){hp=0;gameOver=true;}
    }
   }
   sweep();
   for(int i=bullets.size()-1;i>=0;i--){float[] b=bullets.get(i);b[0]+=19;boolean hit=false;
    for(Enemy e:enemies){if(Math.abs(b[0]-e.x)<e.size){e.hp-=e.kind>0?22:38;hit=true;break;}}
    if(hit||b[0]>getWidth()+30)bullets.remove(i);
   }
   sweep();
   if(!bossOut&&!victory&&enemies.size()<Math.min(6,3+midKills/2)&&rng.nextInt(100)<5)spawn(0);
  }
  // 체력이 다한 적 제거. 잡몹 25마리마다 중간보스, 중간보스 8마리 후 최종보스
  void sweep(){
   int next=0;
   for(int j=enemies.size()-1;j>=0;j--){Enemy e=enemies.get(j);if(e.hp>0)continue;
    enemies.remove(j);
    if(e.kind==0){score+=100;if(!bossOut&&++mobKills>=25){mobKills=0;bossOut=true;next=1;}}
    else if(e.kind==1){score+=1000;bossOut=false;if(++midKills>=8){bossOut=true;next=2;}}
    else{score+=10000;victory=true;}
   }
   if(next>0)spawn(next);
  }
  void paintText(Canvas c,String s,float x,float y,int size,int color){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));c.drawText(s,x,y,p);}
  protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();
   // 배경: 비율을 유지한 채 화면을 채움 (바닥 기준 정렬)
   float k=Math.max(w/background.getWidth(),h/background.getHeight()),bw=background.getWidth()*k,bh=background.getHeight()*k;
   p.setColor(Color.WHITE);c.drawBitmap(background,null,new RectF((w-bw)/2,h-bh,(w+bw)/2,h),p);
   image(c,rides[ride],px,playerHeight());
   for(Enemy e:enemies){image(c,e.img,e.x,e.height);if(e.kind>0){p.setColor(Color.RED);float top=ground()-e.height;c.drawRect(e.x-e.size,top-14,e.x-e.size+2*e.size*e.hp/e.maxHp,top-6,p);}}
   p.setColor(Color.YELLOW);for(float[] b:bullets)c.drawRoundRect(b[0],b[1],b[0]+24,b[1]+5,3,3,p);
   p.setColor(Color.argb(175,0,0,0));c.drawRoundRect(15,15,390,102,12,12,p);paintText(c,midKills>=8?"최종보스 출현!":"중간보스 "+midKills+"/8  |  "+(bossOut?"중간보스 출현!":"잡몹 "+mobKills+"/25"),30,48,22,Color.WHITE);paintText(c,"HP "+hp+"    "+weapon+"    SCORE "+score,30,80,17,Color.WHITE);
   p.setColor(Color.argb(90,255,255,255));c.drawCircle(95,h-95,58,p);c.drawCircle(95+joyX,h-95+joyY,24,p);
   button(c,w-95,h-95,"공격");button(c,w-220,h-95,"필살기1");button(c,w-345,h-95,"필살기2");button(c,w-95,85,RIDE_NAME[ride]);
   if(gameOver||victory){p.setColor(Color.argb(210,0,0,0));c.drawRect(0,0,w,h,p);paintText(c,victory?"MISSION COMPLETE!":"GAME OVER",w/2-150,h/2-25,38,Color.WHITE);if(victory){paintText(c,"최종 보스 격파! 작전 지역을 탈환했다.",w/2-190,h/2+18,19,Color.WHITE);paintText(c,"중장비 솔져 - 임무 완수",w/2-145,h/2+52,20,Color.YELLOW);}paintText(c,"터치하여 다시 시작",w/2-105,h/2+90,20,Color.YELLOW);}
  }
  void button(Canvas c,float x,float y,String t){p.setColor(Color.argb(150,180,65,35));c.drawCircle(x,y,48,p);paintText(c,t,x-32,y+7,17,Color.WHITE);}
  public boolean onTouchEvent(MotionEvent e){float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();if(e.getAction()==0||e.getAction()==2){if(gameOver||victory){if(e.getAction()==0)restart();return true;}if(x<190&&y>h-190){joyX=Math.max(-35,Math.min(35,x-95));joyY=Math.max(-35,Math.min(35,y-(h-95)));px=Math.max(60,Math.min(w-450,px+joyX*(ride==2?.12f:.04f)));}else if(x>w-150&&y>h-160){fire();}else if(x>w-280&&y>h-160){special(1);}else if(x>w-410&&y>h-160){special(2);}else if(x>w-150&&y<150&&e.getAction()==0){ride=(ride+1)%RIDE_NAME.length;bullets.clear();}invalidate();return true;}if(e.getAction()==1){joyX=joyY=0;invalidate();return true;}return true;}
  void fire(){long now=System.currentTimeMillis();if(now-lastShot<160)return;lastShot=now;   if(excavator()){int k=ride-3;if(now-lastDig<new int[]{450,600,800}[k])return;lastDig=now;float range=playerHalf()+new int[]{60,110,170}[k]*unit();
    for(Enemy e:enemies)if(e.x>px&&e.x-e.size<px+range)e.hp-=new int[]{50,70,110}[k];return;}
   bullets.add(new float[]{px+playerHalf(),ground()-playerHeight()*(ride==0?.62f:.55f)});}
  void special(int n){for(Enemy e:enemies)e.hp-=n==1?90:45;if(n==2)hp=Math.min(100,hp+15);}
  void restart(){hp=100;score=0;mobKills=0;midKills=0;bossOut=false;px=170;ride=0;gameOver=false;victory=false;enemies.clear();bullets.clear();for(int i=0;i<4;i++)spawn(0);}
  @Override protected void onDetachedFromWindow(){handler.removeCallbacks(loop);super.onDetachedFromWindow();}
 }
}