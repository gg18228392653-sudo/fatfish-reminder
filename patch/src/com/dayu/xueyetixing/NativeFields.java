package com.dayu.xueyetixing;

import android.content.Context;
import android.text.*;
import android.view.*;
import android.widget.*;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import java.time.*;

public final class NativeFields extends LinearLayout {
    final SoftUi ui;
    final TextView title,value;
    final EditText input;
    Function1<String,Unit> change;
    boolean binding,picker;
    String raw="",label="";
    public static void render(String label,String value,boolean single,Function1 change,Composer composer,int changed,int defaults){
        final boolean one=(defaults&4)!=0||single;
        AndroidView_androidKt.AndroidView((Function1<Context,View>)c->new NativeFields(c),null,(Function1<View,Unit>)v->{((NativeFields)v).bind(label,value,one,change);return Unit.INSTANCE;},composer,0,2);
    }
    NativeFields(Context c){
        super(c);ui=new SoftUi(c);setOrientation(VERTICAL);setPadding(0,ui.dp(4),0,ui.dp(10));
        title=ui.text("",13,ui.muted,true);title.setPadding(ui.dp(4),ui.dp(4),0,ui.dp(8));addView(title);
        FrameLayout box=new FrameLayout(c);box.setMinimumHeight(ui.dp(56));ui.ripple(box,ui.bg,20);addView(box,new LayoutParams(-1,-2));
        input=new EditText(c);input.setTextSize(16);input.setTextColor(ui.ink);input.setHintTextColor(ui.muted);input.setPadding(ui.dp(16),ui.dp(14),ui.dp(16),ui.dp(14));input.setBackgroundColor(android.graphics.Color.TRANSPARENT);input.setMinHeight(ui.dp(56));box.addView(input,new FrameLayout.LayoutParams(-1,-2));
        value=ui.text("",16,ui.primary,true);value.setGravity(Gravity.CENTER_VERTICAL);value.setPadding(ui.dp(16),ui.dp(16),ui.dp(16),ui.dp(16));value.setMinHeight(ui.dp(56));box.addView(value,new FrameLayout.LayoutParams(-1,-2));
        input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){if(!binding&&change!=null){raw=s.toString();change.invoke(raw);}}public void afterTextChanged(Editable e){}});
        box.setOnClickListener(v->{if(picker)choose();else input.requestFocus();});value.setOnClickListener(v->choose());value.setFocusable(true);value.setClickable(true);
    }
    @Override protected void onMeasure(int width,int height){if(MeasureSpec.getMode(width)==MeasureSpec.AT_MOST)width=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(width),MeasureSpec.EXACTLY);super.onMeasure(width,height);}
    void bind(String name,String text,boolean single,Function1<String,Unit> callback){
        label=name;raw=text;change=callback;picker=name.contains("日期")||name.contains("时间")||name.contains("HH:mm");
        title.setText(name.replace("（YYYY-MM-DD）","").replace("（HH:mm）",""));title.setLabelFor(input.getId());
        input.setVisibility(picker?GONE:VISIBLE);value.setVisibility(picker?VISIBLE:GONE);
        if(picker){String display=text.isEmpty()?(name.contains("日期")?"选择日期":"选择时间"):text;try{if(name.contains("日期")&&!text.isEmpty()){LocalDate d=LocalDate.parse(text);display=d.getYear()+"年"+d.getMonthValue()+"月"+d.getDayOfMonth()+"日  周"+"一二三四五六日".charAt(d.getDayOfWeek().getValue()-1);}}catch(Exception ignored){}value.setText(display);value.setContentDescription(title.getText()+"，"+display);}
        else{binding=true;input.setSingleLine(single);input.setInputType(1|(single?android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES:android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE));if(!input.getText().toString().equals(text)){int pos=input.getSelectionStart();input.setText(text);input.setSelection(Math.min(Math.max(pos,0),text.length()));}binding=false;}
    }
    public static void timeChoice(String label,LocalTime time,Function1 save,Composer composer,int flags){
        AndroidView_androidKt.AndroidView((Function1<Context,View>)c->new TimeField(c),null,(Function1<View,Unit>)v->{((TimeField)v).bind(label,time,save);return Unit.INSTANCE;},composer,0,2);
    }
    static final class TimeField extends LinearLayout {
        final SoftUi ui;final TextView label,value;LocalTime time;Function1<LocalTime,Unit> save;
        TimeField(Context c){super(c);ui=new SoftUi(c);setGravity(Gravity.CENTER_VERTICAL);setPadding(ui.dp(16),ui.dp(8),ui.dp(16),ui.dp(8));setMinimumHeight(ui.dp(56));ui.ripple(this,ui.bg,20);label=ui.text("",15,ui.ink,false);value=ui.text("",16,ui.primary,true);addView(label,new LayoutParams(0,-2,1));addView(value);setOnClickListener(v->ui.time(time,false,t->save.invoke(t)));}
        void bind(String name,LocalTime t,Function1 callback){time=t;save=callback;label.setText(name);value.setText(t.toString());setContentDescription(name+"，"+t);}
        @Override protected void onMeasure(int w,int h){if(MeasureSpec.getMode(w)==MeasureSpec.AT_MOST)w=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(w),MeasureSpec.EXACTLY);super.onMeasure(w,h);}
    }
    void choose(){if(!picker)return;SoftUi.feedback(value);if(label.contains("日期")){LocalDate date=null;try{date=LocalDate.parse(raw);}catch(Exception ignored){}ui.date(date,true,d->change.invoke(d==null?"":d.toString()));}else{LocalTime time=null;try{time=LocalTime.parse(raw);}catch(Exception ignored){}ui.time(time,true,t->change.invoke(t==null?"":t.toString()));}}
}
