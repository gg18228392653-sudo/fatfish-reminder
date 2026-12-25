package com.dayu.xueyetixing;

import android.app.AlertDialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.Modifier;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

public final class WizardFooter extends LinearLayout {
    private final SoftUi ui;
    private Object step;
    private boolean revisit,busy;
    private Function1<Boolean,Unit> finish;
    private Function0<Unit> close;
    public static void render(StudyState state,Object step,boolean revisit,Function1 finish,Function0 close,Composer composer,int flags){
        Modifier modifier=SizeKt.fillMaxWidth$default(Modifier.Companion,0.0f,1,null);
        AndroidView_androidKt.AndroidView((Function1<Context,View>)context->new WizardFooter(context),modifier,(Function1<View,Unit>)view->{((WizardFooter)view).bind(step,revisit,finish,close);return Unit.INSTANCE;},composer,0,2);
    }
    public WizardFooter(Context context){super(context);ui=new SoftUi(context);setOrientation(VERTICAL);setGravity(Gravity.CENTER);setPadding(0,ui.dp(4),0,ui.dp(4));setMinimumWidth(Math.max(ui.dp(280),getResources().getDisplayMetrics().widthPixels-ui.dp(40)));ImeVisibility.hideWhileTyping(this,()->true);}
    private int index(){try{return (Integer)Class.forName("androidx.compose.runtime.IntState").getMethod("getIntValue").invoke(step);}catch(ReflectiveOperationException error){throw new IllegalStateException("步骤读取失败",error);}}
    private void index(int value){try{Class.forName("androidx.compose.runtime.MutableIntState").getMethod("setIntValue",int.class).invoke(step,value);}catch(ReflectiveOperationException error){throw new IllegalStateException("步骤切换失败",error);}}
    void bind(Object selected,boolean back,Function1 finished,Function0 closed){step=selected;revisit=back;finish=finished;close=closed;removeAllViews();int current=index();LinearLayout primary=new LinearLayout(getContext());primary.setOrientation(HORIZONTAL);primary.setGravity(Gravity.CENTER_VERTICAL);if(current>0)addAction(primary,"上一步",false,()->index(current-1));else if(revisit)addAction(primary,"返回设置",false,()->close.invoke());if(current<3)addAction(primary,"跳过",false,()->advance(current));addAction(primary,current<3?"下一步":"完成设置",true,()->advance(current));addView(primary,new LinearLayout.LayoutParams(-1,ui.dp(56)));}
    private void addAction(LinearLayout row,String title,boolean primary,Runnable action){TextView button=ui.button(title,action,primary);button.setTextSize(16);button.setSingleLine(true);button.setMinWidth(ui.dp(86));button.setPadding(ui.dp(10),ui.dp(10),ui.dp(10),ui.dp(10));button.setContentDescription(title);LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,ui.dp(52),1f);if(row.getChildCount()>0)params.leftMargin=ui.dp(8);row.addView(button,params);}
    private void advance(int current){if(busy)return;busy=true;setEnabled(false);for(int i=0;i<getChildCount();i++)getChildAt(i).setEnabled(false);SemesterSelection.persist(getContext(),error->{if(error!=null){done(error);return;}if(current<3){done(null);index(current+1);}else StoreBridge.save(getContext(),state->{StudyState next=SemesterSelection.withDate(state,SemesterSelection.explicit(getContext()));return new StudyState(next.getTodos(),next.getCourses(),next.getExams(),next.getConfig(),true,next.getSent(),next.getArmedKeys(),next.getAlarmTimes());},failure->{done(failure);if(failure==null)finish.invoke(false);});});}
    private void done(Throwable error){busy=false;setEnabled(true);for(int i=0;i<getChildCount();i++)getChildAt(i).setEnabled(true);if(error!=null)new AlertDialog.Builder(ui.themed()).setMessage("设置保存失败，请重试").setPositiveButton("确定",null).show();}
}
