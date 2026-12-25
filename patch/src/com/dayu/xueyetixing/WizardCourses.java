package com.dayu.xueyetixing;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public final class WizardCourses extends LinearLayout {
    final SettingsPanel host;
    StudyState current;
    public static int consumeStep(Context context){
        android.app.Activity host=PageSwipe.owner(context);if(host==null)return -1;Intent intent=host.getIntent();if(intent==null||!intent.hasExtra("wizard_step"))return -1;
        int next=intent.getIntExtra("wizard_step",-1);intent.removeExtra("wizard_step");return next>=0&&next<=3?next:-1;
    }
    public WizardCourses(Context context){super(context);setOrientation(VERTICAL);host=new SettingsPanel(context);}
    public static void render(final StudyState state,final Function1 change,Composer composer,int changed){
        AndroidView_androidKt.AndroidView(new Function1<Context,View>(){public View invoke(Context context){return new WizardCourses(context);}},null,new Function1<View,Unit>(){public Unit invoke(View view){((WizardCourses)view).bind(state,change);return Unit.INSTANCE;}},composer,0,2);
    }
    void bind(StudyState state,Function1 change){
        host.data=state;host.change=change;host.theme=ThemeMode.valueOf(getContext().getSharedPreferences("setup",0).getString("theme","SYSTEM"));host.palette();
        if(current==state)return;current=state;removeAllViews();
        addView(host.button("导入课表",()->SemesterSelection.persist(getContext(),error->{if(error!=null){host.error("日期保存失败，请重试");return;}getContext().startActivity(new Intent(getContext(),CourseImportActivity.class).putExtra("onboarding",true));})));
        addView(host.button("手动添加课程",()->host.editCourse(null)));
        addView(host.text("已添加 "+state.getCourses().size()+" 条课程",14,host.muted,false));
        int count=0;for(Course course:state.getCourses()){if(++count>3)break;android.widget.TextView t=host.text(course.getName()+" · "+host.day(course.getDay()),14,host.ink,false);t.setPadding(0,host.dp(10),0,host.dp(3));addView(t);}
    }
    @Override protected void onDetachedFromWindow(){host.closePages();super.onDetachedFromWindow();}
}
