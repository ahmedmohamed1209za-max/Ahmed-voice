package com.ahmed.voice;
import android.app.Activity;
import android.content.*;
import android.hardware.camera2.*;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    TextToSpeech tts; boolean torch=false;
    protected void onCreate(Bundle b){
        super.onCreate(b);
        Button btn=new Button(this);
        btn.setText(⁨"اتكلم"⁩);
        btn.setTextSize(40);
        btn.setContentDescription(⁨"اتكلم"⁩);
        setContentView(btn);
        tts=new TextToSpeech(this,s->{
            tts.setLanguage(new Locale("ar","EG"));
            speak(⁨"أنا أحمد، دوس واتكلم"⁩);
        });
        btn.setOnClickListener(v->listen());
    }
    void speak(String s){ tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"a"); }
    void listen(){
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ar-EG");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT,⁨"قول أمرك"⁩);
        try{ startActivityForResult(i,1); }
        catch(Exception e){ speak(⁨"ما فيش خدمة صوت على الموبايل ده"⁩); }
    }
    protected void onActivityResult(int r,int c,Intent d){
        super.onActivityResult(r,c,d);
        if(r==1&&c==RESULT_OK&&d!=null){
            String s=d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).get(0);
            handle(s);
        }
    }
    void handle(String s){
        if(s.contains(⁨"كشاف"⁩)&&(s.contains(⁨"افتح"⁩)||s.contains(⁨"شغل"⁩)||s.contains(⁨"ولع"⁩))) flash(true);
        else if(s.contains(⁨"كشاف"⁩)) flash(false);
        else if(s.contains(⁨"منبه"⁩)) alarm(s);
        else speak(⁨"سمعتك بتقول "⁩+s+⁨"، ولسه ما بعرفش أنفذ ده"⁩);
    }
    void flash(boolean on){
        try{
            CameraManager cm=(CameraManager)getSystemService(CAMERA_SERVICE);
            cm.setTorchMode(cm.getCameraIdList()[0],on);
            torch=on;
            speak(on?⁨"فتحت الكشاف"⁩:⁨"قفلت الكشاف"⁩);
        }catch(Exception e){ speak(⁨"ما عرفتش أشغل الكشاف"⁩); }
    }
    void alarm(String s){
        int mins=5;
        for(String w:s.split(" ")){
            try{ mins=Integer.parseInt(w); }catch(Exception e){}
        }
        Calendar cal=Calendar.getInstance();
        cal.add(Calendar.MINUTE,mins);
        Intent i=new Intent(AlarmClock.ACTION_SET_ALARM);
        i.putExtra(AlarmClock.EXTRA_HOUR,cal.get(Calendar.HOUR_OF_DAY));
        i.putExtra(AlarmClock.EXTRA_MINUTES,cal.get(Calendar.MINUTE));
        i.putExtra(AlarmClock.EXTRA_MESSAGE,⁨"منبه أحمد"⁩);
        i.putExtra(AlarmClock.EXTRA_SKIP_UI,true);
        startActivity(i);
        speak(⁨"ظبطت منبه بعد "⁩+mins+⁨" دقيقة"⁩);
    }
}
