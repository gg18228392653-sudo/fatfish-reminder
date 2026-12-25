package com.dayu.xueyetixing;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import java.time.LocalDate;
import java.util.function.Consumer;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public final class SemesterSelection {
    private static final String PREFS="semester-selection",KEY="explicit_date";
    private SemesterSelection(){}
    public static LocalDate explicit(Context context){try{String value=context.getSharedPreferences(PREFS,0).getString(KEY,"");return value.isEmpty()?null:LocalDate.parse(value);}catch(RuntimeException invalid){return null;}}
    public static LocalDate preferred(Context context,LocalDate fallback){LocalDate selected=explicit(context);return selected==null?fallback:selected;}
    public static void remember(Context context,LocalDate selected){if(selected==null)throw new IllegalArgumentException("请选择学期开始日期");if(!context.getSharedPreferences(PREFS,0).edit().putString(KEY,selected.toString()).commit())throw new IllegalStateException("日期保存失败，请重试");}
    static Config dated(Config old,LocalDate date){return new Config(date,old.getPeriods(),old.getMorning(),old.getNoon(),old.getClassNoon(),old.getEvening(),old.getAfterClass(),old.getClosing());}
    static StudyState withDate(StudyState state,LocalDate date){if(date==null||date.equals(state.getConfig().getSemester()))return state;return new StudyState(state.getTodos(),state.getCourses(),state.getExams(),dated(state.getConfig(),date),state.getReady(),state.getSent(),state.getArmedKeys(),state.getAlarmTimes());}
    public static Function1<StudyState,StudyState> guard(Context context,Function1<StudyState,StudyState> update){Context app=context.getApplicationContext();return state->withDate(update.invoke(state),explicit(app));}
    public static void persist(Context context,Consumer<Throwable> complete){LocalDate date=explicit(context);if(date==null){complete.accept(null);return;}StoreBridge.save(context,state->withDate(state,explicit(context)),complete);}
    public static void render(StudyState state,Function1 change,Composer composer,int flags){
        AndroidView_androidKt.AndroidView((Function1<Context,View>)context->new DateRow(context),null,(Function1<View,Unit>)view->{((DateRow)view).bind(state);return Unit.INSTANCE;},composer,0,2);
    }
    static final class DateRow extends LinearLayout {
        final SoftUi ui;final TextView value;StudyState data;
        DateRow(Context context){super(context);ui=new SoftUi(context);setOrientation(VERTICAL);setPadding(ui.dp(16),ui.dp(14),ui.dp(16),ui.dp(14));ui.surface(this,28);value=ui.text("",16,ui.primary,true);value.setGravity(Gravity.CENTER_VERTICAL);value.setMinHeight(ui.dp(52));addView(value,new LinearLayout.LayoutParams(-1,-2));value.setOnClickListener(view->ui.date(preferred(context,data.getConfig().getSemester()),false,selected->{try{remember(context,selected);value.setText("学期开始  "+selected);persist(context,error->{if(error!=null)new AlertDialog.Builder(ui.themed()).setMessage("日期保存失败，请重试").setPositiveButton("确定",null).show();});}catch(RuntimeException failure){new AlertDialog.Builder(ui.themed()).setMessage(failure.getMessage()).setPositiveButton("确定",null).show();}}));}
        void bind(StudyState state){data=state;LocalDate selected=preferred(getContext(),state.getConfig().getSemester());value.setText("学期开始  "+selected);value.setContentDescription("学期开始，"+selected);}
    }
}
