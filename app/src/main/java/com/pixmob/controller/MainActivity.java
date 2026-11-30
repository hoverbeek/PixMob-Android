package com.pixmob.controller;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import android.hardware.ConsumerIrManager;
import android.widget.*;
import android.graphics.Color;
import android.util.Log;
import android.view.WindowManager;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

public class MainActivity extends Activity {
    private ConsumerIrManager ir;
    private TextView log, stats;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicInteger generation = new AtomicInteger();
    private boolean repeat = true, photoMode = false;
    private int delayMs = 500, durationSec = 10;
    private boolean destroyed;
    // Community Pronto timing data: danielweidman/pixmob-ir-reverse-engineering issue #10.
    private static final String[] DATA = {
 "35 35 1B 1B 1B 35 1B 6A 1B 6A 1B 1B 1B 1B 1B 35 35 6A 35 6A 1B 76C",
 "35 35 1B 1B 1B 1B 35 6A 1B 35 1B 35 1B 35 1B 35 35 6A 35 6A 1B 76C",
 "1B 1B 1B 50 35 1B 1B 6A 1B 35 1B 1B 1B 35 35 1B 1B 35 1B 1B 1B 1B 1B 1B 1B 50 1B 76C",
 "1B 1B 1B 50 35 1B 1B 6A 1B 35 1B 1B 1B 6A 35 35 1B 50 1B 35 1B 35 1B 76C"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ir = (ConsumerIrManager)getSystemService(CONSUMER_IR_SERVICE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24,24,24,24);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
        TextView title = new TextView(this);
        title.setText("PixMob Controller v0.3");
        title.setTextSize(26);
        root.addView(title);
        boolean ready = ir != null && ir.hasIrEmitter();
        String status = "IR emitter: "+ready+"\nTarget: 38 kHz\n";
        if (ready) {
            try {
                ConsumerIrManager.CarrierFrequencyRange[] ranges = ir.getCarrierFrequencies();
                if (ranges != null) for (ConsumerIrManager.CarrierFrequencyRange range : ranges)
                    status += range.getMinFrequency()+"–"+range.getMaxFrequency()+" Hz\n";
            } catch (Exception e) { status += e.toString(); }
        }
        TextView info = new TextView(this);
        info.setText(status);
        root.addView(info);
        CheckBox twice = new CheckBox(this);
        twice.setText("Send twice (wake sleeping wristband)");
        twice.setChecked(true);
        twice.setOnCheckedChangeListener((b,c)->repeat=c);
        root.addView(twice);
        CheckBox photo = new CheckBox(this);
        photo.setText("Photo / timed test mode");
        photo.setOnCheckedChangeListener((b,c)->{photoMode=c; if(!c)stop();});
        root.addView(photo);
        addSlider(root,"Delay after each transmission",100,2000,50,500," ms",v->delayMs=v);
        addSlider(root,"Test duration",1,60,1,10," s",v->durationSec=v);
        String[] names={"Red","Green","Blue","White"};
        int[] colors={0xffbb2233,0xff168044,0xff234fbb,0xffeeeeee};
        for(int i=0;i<names.length;i++){
            final int index=i;
            Button b=new Button(this);
            b.setText(names[i]+" / Start");
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(colors[i]));
            b.setTextColor(i==3?Color.BLACK:Color.WHITE);
            b.setEnabled(ready);
            b.setOnClickListener(v->send(names[index],DATA[index]));
            root.addView(b);
        }
        Button stop=new Button(this);
        stop.setText("Stop repeating");
        stop.setOnClickListener(v->stop());
        root.addView(stop);
        stats=new TextView(this);
        stats.setText("No test started");
        root.addView(stats);
        Button clear=new Button(this);
        clear.setText("Clear diagnostics");
        clear.setOnClickListener(v->{stop();log.setText("");stats.setText("No test started");});
        root.addView(clear);
        TextView note=new TextView(this);
        note.setText("API success does not confirm IR emission or wristband reception. Settings apply to the next test. Stop does not send an OFF command.");
        root.addView(note);
        log=new TextView(this);
        log.setTextIsSelectable(true);
        root.addView(log);
    }

    private interface IntSetting { void set(int value); }
    private void addSlider(LinearLayout root,String name,int min,int max,int step,int initial,String unit,IntSetting setter){
        TextView label=new TextView(this);
        label.setText(name+": "+initial+unit);
        root.addView(label);
        SeekBar bar=new SeekBar(this);
        bar.setMax((max-min)/step);
        bar.setProgress((initial-min)/step);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int progress,boolean fromUser){
                int value=min+progress*step;
                setter.set(value);
                label.setText(name+": "+value+unit);
            }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        root.addView(bar);
    }

    private void stop(){
        generation.incrementAndGet();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        stats.setText("Stopped; an in-flight transmission may finish.");
        Log.i("PixMob","Stop requested");
    }

    private void report(int token,String message){
        String line=new java.text.SimpleDateFormat("HH:mm:ss.SSS",Locale.US).format(new java.util.Date())+" "+message;
        Log.i("PixMob",line);
        runOnUiThread(()->{
            if(destroyed || token!=generation.get())return;
            log.append(line+"\n");
            if(log.length()>24000)log.setText(log.getText().subSequence(log.length()-18000,log.length()).toString());
        });
    }

    private void send(String name,String data){
        final boolean twice=repeat, hold=photoMode;
        final int delay=delayMs, seconds=durationSec, token=generation.incrementAndGet();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        stats.setText("Starting "+name);
        worker.execute(()->{
            if(token!=generation.get())return;
            int attempted=0, returned=0, errors=0;
            long totalNs=0, maxNs=0;
            long start=SystemClock.elapsedRealtime();
            try {
                String[] words=data.split(" ");
                int[] pulses=new int[words.length];
                int packetUs=0;
                for(int i=0;i<words.length;i++){
                    pulses[i]=(int)Math.round(Integer.parseInt(words[i],16)*109*0.241246);
                    packetUs+=pulses[i];
                }
                report(token,"Test "+token+" START "+name+" carrier=38000 packet_us="+packetUs+" timed="+hold+" delay_ms="+delay+" duration_s="+seconds+" wake_twice="+twice);
                long deadline=start+seconds*1000L;
                while(token==generation.get() && !Thread.currentThread().isInterrupted()){
                    if(attempted>0 && hold && SystemClock.elapsedRealtime()>=deadline)break;
                    if(!hold && attempted>=(twice?2:1))break;
                    attempted++;
                    long t=SystemClock.elapsedRealtimeNanos();
                    try {
                        ir.transmit(38000,pulses);
                        long ns=SystemClock.elapsedRealtimeNanos()-t;
                        returned++;
                        totalNs+=ns;
                        maxNs=Math.max(maxNs,ns);
                        report(token,String.format(Locale.US,"Test %d TX %d API returned in %.3f ms",token,attempted,ns/1e6));
                    } catch(Exception e){
                        errors++;
                        report(token,"Test "+token+" TX "+attempted+" ERROR "+e);
                        break;
                    }
                    final String summary=String.format(Locale.US,"Attempted: %d | Returned: %d | Errors: %d\nMean API: %.2f ms | Max: %.2f ms",attempted,returned,errors,returned==0?0:totalNs/1e6/returned,maxNs/1e6);
                    runOnUiThread(()->{if(!destroyed && token==generation.get())stats.setText(summary);});
                    if(hold && !(twice && attempted==1)){
                        long remaining=deadline-SystemClock.elapsedRealtime();
                        if(remaining<=0)break;
                        Thread.sleep(Math.min(delay,remaining));
                    }
                }
            } catch(InterruptedException e){Thread.currentThread().interrupt();}
            catch(Exception e){errors++;report(token,"Test "+token+" ERROR "+e);}
            finally {
                final String summary=String.format(Locale.US,"%s: %s\nAttempted: %d | Returned: %d | Errors: %d\nMean API: %.2f ms | Max: %.2f ms",name,token!=generation.get()?"cancelled":"finished",attempted,returned,errors,returned==0?0:totalNs/1e6/returned,maxNs/1e6);
                report(token,"Test "+token+" END "+summary.replace('\n',' '));
                runOnUiThread(()->{if(!destroyed && token==generation.get()){stats.setText(summary);getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}});
            }
        });
    }

    @Override protected void onDestroy(){
        destroyed=true;
        generation.incrementAndGet();
        worker.shutdownNow();
        super.onDestroy();
    }
}
