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
    private int delayMs = 100, durationSec = 10;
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
        title.setText("PixMob Controller v0.5");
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
        addSlider(root,"Delay after each transmission",0,2000,5,100," ms",v->delayMs=v);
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
        addPalette(root,ready);
        addExplorer(root,ready,names);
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



    // Approximate display swatches, not measured LED intensities.
    // Additional packets from Dani Weidman, PixMob_main.ir (MIT; see THIRD_PARTY_LICENSES.md).
    private static class PaletteColor {
        final String name; final int rgb; final int[] pulses;
        PaletteColor(String name,int rgb,int[] pulses){this.name=name;this.rgb=rgb;this.pulses=pulses;}
    }
    private void addPalette(LinearLayout root,boolean ready){
        PaletteColor[] palette={
        new PaletteColor("Red",Color.RED,decode(DATA[0],false)),
        new PaletteColor("Green",Color.GREEN,decode(DATA[1],false)),
        new PaletteColor("Blue",Color.BLUE,decode(DATA[2],false)),
        new PaletteColor("White",Color.WHITE,decode(DATA[3],false)),
        new PaletteColor("Light green",0xff80ff80,new int[]{700,700,700,700,1400,1400,1400,2800,700,1400,700,1400,700,1400,700,700,700,1400,700,2100,700,1400,700,1400,700,50000}),
        new PaletteColor("Yellow green",0xffaaff00,new int[]{700,700,700,700,1400,1400,1400,2800,700,2100,700,700,700,1400,700,1400,700,700,700,2100,1400,2800,700,50000}),
        new PaletteColor("Light blue",0xff80bfff,new int[]{700,700,700,2100,1400,700,700,2800,700,1400,700,700,700,1400,700,700,700,700,700,700,700,700,1400,1400,700,2100,700,50000}),
        new PaletteColor("Magenta",0xffff00ff,new int[]{700,700,700,700,1400,1400,1400,2800,700,2100,1400,2100,700,700,700,700,1400,2100,700,700,700,2100,700,50000}),
        new PaletteColor("Yellow",0xffffff00,new int[]{1400,1400,700,700,700,700,1400,2800,700,2100,700,700,700,1400,700,1400,1400,2800,1400,2800,700,50000}),
        new PaletteColor("Pink",0xffff69b4,new int[]{700,700,700,2100,1400,700,700,2800,700,1400,700,700,700,2800,1400,1400,700,2100,700,700,700,2100,700,50000}),
        new PaletteColor("Orange",0xffff8000,new int[]{700,700,700,700,1400,1400,1400,2800,700,2100,700,700,700,1400,700,700,700,1400,700,2100,1400,2800,700,50000}),
        new PaletteColor("Whitish",0xffffeeee,new int[]{700,700,700,2100,1400,700,700,2800,700,1400,700,700,700,2800,1400,1400,700,2100,700,1400,700,1400,700,50000}),
        new PaletteColor("Turquoise",0xff00ffcc,new int[]{700,700,700,700,1400,1400,1400,2800,700,1400,700,700,1400,1400,700,1400,1400,2800,700,700,700,2100,700,50000})
        };
        TextView heading=new TextView(this);heading.setText("RGB color selector (experimental)");heading.setTextSize(22);root.addView(heading);
        TextView note=new TextView(this);note.setText("Select requested RGB; the nearest known palette command is transmitted only when you press Send. Swatches are approximate, not calibrated. Black/OFF is not supported.");root.addView(note);
        int[] rgb={255,0,0};
        TextView preview=new TextView(this);preview.setPadding(16,24,16,24);root.addView(preview);
        TextView match=new TextView(this);root.addView(match);
        PaletteColor[] selected={palette[0]};
        Runnable refresh=()->{
            int target=Color.rgb(rgb[0],rgb[1],rgb[2]);
            preview.setBackgroundColor(target);
            preview.setTextColor(rgb[0]*299+rgb[1]*587+rgb[2]*114>128000?Color.BLACK:Color.WHITE);
            preview.setText(String.format(Locale.US,"Requested #%02X%02X%02X",rgb[0],rgb[1],rgb[2]));
            long best=Long.MAX_VALUE;
            for(PaletteColor p:palette){
                long dr=rgb[0]-Color.red(p.rgb),dg=rgb[1]-Color.green(p.rgb),db=rgb[2]-Color.blue(p.rgb);
                long distance=dr*dr+dg*dg+db*db;
                if(distance<best){best=distance;selected[0]=p;}
            }
            match.setText(rgb[0]+rgb[1]+rgb[2]==0?"Black/OFF not supported":"Nearest known command: "+selected[0].name);
        };
        String[] channels={"Red","Green","Blue"};
        for(int i=0;i<3;i++){final int index=i;addSlider(root,channels[i],0,255,1,rgb[i],"",v->{rgb[index]=v;refresh.run();});}
        refresh.run();
        Button send=new Button(this);send.setText("Send nearest color");send.setEnabled(ready);root.addView(send);
        send.setOnClickListener(v->{if(rgb[0]+rgb[1]+rgb[2]==0){Toast.makeText(this,"OFF not supported",Toast.LENGTH_SHORT).show();return;}PaletteColor p=selected[0];sendPulses(p.name,p.pulses,38000);});
        Spinner choices=new Spinner(this);String[] names=new String[palette.length];for(int i=0;i<names.length;i++)names[i]=palette[i].name;
        choices.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));root.addView(choices);
        Button direct=new Button(this);direct.setText("Send selected palette color");direct.setEnabled(ready);root.addView(direct);
        direct.setOnClickListener(v->{PaletteColor p=palette[choices.getSelectedItemPosition()];sendPulses(p.name,p.pulses,38000);});
    }

    private int[] decode(String data,boolean raw){
        String[] words=data.trim().split("[\\s,]+");
        if(words.length<2 || words.length%2!=0 || words.length>4096)
            throw new IllegalArgumentException("Expected an even number of 2–4096 mark/space values");
        int[] pulses=new int[words.length];
        long total=0;
        for(int i=0;i<words.length;i++){
            int n=Integer.parseInt(words[i],raw?10:16);
            long us=raw?n:Math.round(n*109*0.241246);
            if(us<=0 || us>2000000)throw new IllegalArgumentException("Invalid pulse duration");
            total+=us;
            if(total>2000000)throw new IllegalArgumentException("Packet exceeds 2 seconds");
            pulses[i]=(int)us;
        }
        return pulses;
    }
    private String encodeRaw(int[] pulses){
        StringBuilder s=new StringBuilder();
        for(int p:pulses){if(s.length()>0)s.append(' ');s.append(p);}
        return s.toString();
    }
    private EditText field(LinearLayout root,String hint,String value){
        EditText e=new EditText(this);e.setHint(hint);e.setText(value);root.addView(e);return e;
    }
    private void addExplorer(LinearLayout root,boolean ready,String[] names){
        TextView heading=new TextView(this);heading.setText("Protocol explorer");heading.setTextSize(22);root.addView(heading);
        TextView note=new TextView(this);note.setText("HEX = timing words (Pronto divisor 006D), not a full Pronto header. Raw = alternating mark/space microseconds. Custom commands use the test settings above.");root.addView(note);
        Spinner preset=new Spinner(this);
        preset.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));root.addView(preset);
        EditText name=field(root,"Command name","Red");
        EditText carrier=field(root,"Carrier Hz","38000");carrier.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        CheckBox raw=new CheckBox(this);raw.setText("Raw microseconds (unchecked = HEX timing words)");root.addView(raw);
        EditText data=field(root,"Timing words",DATA[0]);data.setMinLines(3);
        Button load=new Button(this);load.setText("Load preset");root.addView(load);
        load.setOnClickListener(v->{int i=preset.getSelectedItemPosition();name.setText(names[i]);carrier.setText("38000");data.setText(raw.isChecked()?encodeRaw(decode(DATA[i],false)):DATA[i]);});
        Button convert=new Button(this);convert.setText("Convert HEX to raw");root.addView(convert);
        convert.setOnClickListener(v->{try{if(!raw.isChecked()){data.setText(encodeRaw(decode(data.getText().toString(),false)));raw.setChecked(true);}}catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}});
        Button tx=new Button(this);tx.setText("Transmit custom command");tx.setEnabled(ready);root.addView(tx);
        tx.setOnClickListener(v->{try{
            int hz=Integer.parseInt(carrier.getText().toString().trim());
            if(hz<=0)throw new IllegalArgumentException("Invalid carrier");
            ConsumerIrManager.CarrierFrequencyRange[] ranges=ir.getCarrierFrequencies();
            if(ranges!=null && ranges.length>0){boolean supported=false;for(ConsumerIrManager.CarrierFrequencyRange range:ranges)if(hz>=range.getMinFrequency() && hz<=range.getMaxFrequency())supported=true;if(!supported)throw new IllegalArgumentException("Unsupported carrier");}
            sendPulses(name.getText().toString(),decode(data.getText().toString(),raw.isChecked()),hz);
        }catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}});
        android.content.SharedPreferences prefs=getSharedPreferences("commands",MODE_PRIVATE);
        Button save=new Button(this);save.setText("Save command");root.addView(save);
        EditText json=field(root,"JSON import/export","");json.setMinLines(3);
        save.setOnClickListener(v->{try{
            String key=name.getText().toString().trim();if(key.isEmpty())throw new IllegalArgumentException("Name required");
            decode(data.getText().toString(),raw.isChecked());
            int hz=Integer.parseInt(carrier.getText().toString());if(hz<=0)throw new IllegalArgumentException("Invalid carrier");
            org.json.JSONObject o=new org.json.JSONObject();o.put("name",key);o.put("carrier",hz);o.put("raw",raw.isChecked());o.put("data",data.getText().toString());
            prefs.edit().putString(key,o.toString()).apply();json.setText(o.toString(2));
        }catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}});
        Button saved=new Button(this);saved.setText("Load saved command");root.addView(saved);
        saved.setOnClickListener(v->{String[] keys=prefs.getAll().keySet().toArray(new String[0]);java.util.Arrays.sort(keys);new android.app.AlertDialog.Builder(this).setTitle("Saved commands").setItems(keys,(d,i)->{json.setText(prefs.getString(keys[i],""));}).show();});
        Button imp=new Button(this);imp.setText("Load JSON into editor");root.addView(imp);
        imp.setOnClickListener(v->{try{
            org.json.JSONObject o=new org.json.JSONObject(json.getText().toString());String n=o.getString("name"),d=o.getString("data");int hz=o.getInt("carrier");boolean isRaw=o.getBoolean("raw");
            decode(d,isRaw);if(hz<=0)throw new IllegalArgumentException("Invalid carrier");
            name.setText(n);carrier.setText(Integer.toString(hz));raw.setChecked(isRaw);data.setText(d);
        }catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}});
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
        sendPulses(name,decode(data,false),38000);
    }

    private void sendPulses(String name,int[] pulses,int carrier){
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
                int packetUs=0;
                for(int pulse:pulses)packetUs+=pulse;
                report(token,"Test "+token+" START "+name+" carrier="+carrier+" packet_us="+packetUs+" timed="+hold+" delay_ms="+delay+" duration_s="+seconds+" wake_twice="+twice);
                long deadline=start+seconds*1000L;
                while(token==generation.get() && !Thread.currentThread().isInterrupted()){
                    if(attempted>0 && hold && SystemClock.elapsedRealtime()>=deadline)break;
                    if(!hold && attempted>=(twice?2:1))break;
                    attempted++;
                    long t=SystemClock.elapsedRealtimeNanos();
                    try {
                        ir.transmit(carrier,pulses);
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
