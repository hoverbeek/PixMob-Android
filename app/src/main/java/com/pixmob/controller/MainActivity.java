package com.pixmob.controller;
import android.app.Activity;
import android.os.Bundle;
import android.hardware.ConsumerIrManager;
import android.widget.*;
import android.graphics.Color;
import android.util.Log;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class MainActivity extends Activity {
 private ConsumerIrManager ir;
 private TextView log;
 private final ExecutorService worker = Executors.newSingleThreadExecutor();
 private volatile boolean repeat = true;
 private volatile boolean photoMode = false;
 private final java.util.concurrent.atomic.AtomicInteger generation = new java.util.concurrent.atomic.AtomicInteger();
 // Community Pronto timing data: danielweidman/pixmob-ir-reverse-engineering issue #10.
 private static final String[] DATA = {
 "35 35 1B 1B 1B 35 1B 6A 1B 6A 1B 1B 1B 1B 1B 35 35 6A 35 6A 1B 76C",
 "35 35 1B 1B 1B 1B 35 6A 1B 35 1B 35 1B 35 1B 35 35 6A 35 6A 1B 76C",
 "1B 1B 1B 50 35 1B 1B 6A 1B 35 1B 1B 1B 35 35 1B 1B 35 1B 1B 1B 1B 1B 1B 1B 50 1B 76C",
 "1B 1B 1B 50 35 1B 1B 6A 1B 35 1B 1B 1B 6A 35 35 1B 50 1B 35 1B 35 1B 76C"};
 @Override public void onCreate(Bundle state) {
 super.onCreate(state); ir=(ConsumerIrManager)getSystemService(CONSUMER_IR_SERVICE);
 LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,24,24,24);
 ScrollView scroll=new ScrollView(this); scroll.addView(root); setContentView(scroll);
 TextView title=new TextView(this); title.setText("PixMob Controller v0.2"); title.setTextSize(26); root.addView(title);
 TextView info=new TextView(this); root.addView(info);
 boolean ready=ir!=null && ir.hasIrEmitter(); String status="IR emitter: "+ready+"\nTarget: 38 kHz\n";
 if(ready) { try { ConsumerIrManager.CarrierFrequencyRange[] ranges=ir.getCarrierFrequencies(); if(ranges!=null) for(ConsumerIrManager.CarrierFrequencyRange r:ranges) status+=r.getMinFrequency()+"–"+r.getMaxFrequency()+" Hz\n"; } catch(Exception e){status+=e.toString();} }
 info.setText(status);
 CheckBox twice=new CheckBox(this); twice.setText("Send twice (wake sleeping wristband)"); twice.setChecked(true); twice.setOnCheckedChangeListener((b,c)->repeat=c); root.addView(twice);
 CheckBox photo=new CheckBox(this); photo.setText("Photo mode (30 seconds)"); photo.setOnCheckedChangeListener((b,c)->{photoMode=c; if(!c)generation.incrementAndGet();}); root.addView(photo);
 Button stop=new Button(this); stop.setText("Stop repeating"); stop.setOnClickListener(v->{generation.incrementAndGet(); report("Repeating stopped; current effect expires naturally.");}); root.addView(stop);
 String[] names={"Red","Green","Blue","White"}; int[] colors={0xffbb2233,0xff168044,0xff234fbb,0xffeeeeee};
 for(int i=0;i<names.length;i++){ final int index=i; Button b=new Button(this); b.setText(names[i]+" flash"); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(colors[i])); b.setTextColor(i==3?Color.BLACK:Color.WHITE); b.setEnabled(ready); b.setOnClickListener(v->send(names[index],DATA[index])); root.addView(b); }
 TextView note=new TextView(this); note.setText("Effects expire automatically. No explicit OFF packet in this build. Aim the top of the phone at the wristband."); root.addView(note);
 log=new TextView(this); root.addView(log);
 }
 private void report(String s){Log.i("PixMob",s);runOnUiThread(()->log.append(s+"\n"));}
 private void send(String name,String data){ final boolean twice=repeat; final boolean hold=photoMode; final int token=generation.incrementAndGet(); worker.execute(()->{try{String[] words=data.split(" "); int[] pulses=new int[words.length]; for(int i=0;i<words.length;i++) pulses[i]=(int)Math.round(Integer.parseInt(words[i],16)*109*0.241246); if(token!=generation.get())return; ir.transmit(38000,pulses); if(twice)ir.transmit(38000,pulses);
 if(hold){report(name+": photo mode started (30 seconds)"); long end=android.os.SystemClock.elapsedRealtime()+30000; while(token==generation.get() && android.os.SystemClock.elapsedRealtime()<end && !Thread.currentThread().isInterrupted()){Thread.sleep(250); if(token!=generation.get() || android.os.SystemClock.elapsedRealtime()>=end)break; ir.transmit(38000,pulses);} report(name+": photo mode ended"); return;} report(name+": Android transmit returned; "+pulses.length+" durations, repeats="+(twice?2:1));}catch(InterruptedException e){Thread.currentThread().interrupt();}catch(Exception e){report(name+": "+e);}});}
 @Override protected void onDestroy(){generation.incrementAndGet();worker.shutdownNow();super.onDestroy();}
}
