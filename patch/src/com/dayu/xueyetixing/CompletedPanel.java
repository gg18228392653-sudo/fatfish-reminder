package com.dayu.xueyetixing;

import android.content.Context;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

public final class CompletedPanel extends ScrollView {
    SoftUi ui;
    final LinearLayout body;
    StudyState data;
    SubjectColors colors;
    LocalDateTime now;
    Function1<String,Unit> open;
    Function2<String,String,Unit> restore;
    static final DateTimeFormatter STAMP=DateTimeFormatter.ofPattern("M月d日 HH:mm");

    public static void render(StudyState data,LocalDateTime now,Function1 open,Function2 restore,Composer composer,int flags){
        AndroidView_androidKt.AndroidView((Function1<Context,View>)c->new CompletedPanel(c),null,(Function1<View,Unit>)v->{((CompletedPanel)v).bind(data,now,open,restore);return Unit.INSTANCE;},composer,0,2);
    }
    CompletedPanel(Context c){
        super(c);ui=new SoftUi(c);setFillViewport(true);setClipToPadding(false);setVerticalScrollBarEnabled(false);
        body=new LinearLayout(c);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(ui.dp(16),ui.dp(18),ui.dp(16),ui.dp(100));body.setClipChildren(false);body.setClipToPadding(false);addView(body,new ScrollView.LayoutParams(-1,-2));
    }
    @Override protected void onMeasure(int width,int height){
        if(MeasureSpec.getMode(width)==MeasureSpec.AT_MOST)width=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(width),MeasureSpec.EXACTLY);
        if(MeasureSpec.getMode(height)==MeasureSpec.AT_MOST)height=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(height),MeasureSpec.EXACTLY);
        super.onMeasure(width,height);
    }
    void bind(StudyState next,LocalDateTime time,Function1 navigate,Function2 action){
        SoftUi palette=new SoftUi(getContext());boolean dirty=data!=next||palette.dark!=ui.dark||now==null||!now.withSecond(0).withNano(0).equals(time.withSecond(0).withNano(0));
        data=next;now=time;open=navigate;restore=action;ui=palette;if(dirty)build();
    }
    void add(View view,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=ui.dp(bottom);body.addView(view,p);}
    LocalDateTime stamp(Todo t){return t.getDeleted()!=null?t.getDeleted():t.completedAt(now);}
    void build(){
        setBackgroundColor(ui.bg);body.removeAllViews();colors=new SubjectColors(data);
        List<Todo> items=new ArrayList<>();for(Todo t:data.getTodos())if(t.getDeleted()!=null||t.completedAt(now)!=null)items.add(t);
        items.sort((a,b)->Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder()).compare(stamp(a),stamp(b)));
        TextView title=ui.text("已完成",28,ui.ink,true);add(title,24);
        if(items.isEmpty()){
            LinearLayout empty=new LinearLayout(getContext());empty.setOrientation(LinearLayout.VERTICAL);empty.setPadding(ui.dp(24),ui.dp(24),ui.dp(24),ui.dp(24));ui.surface(empty,28);empty.addView(ui.text("暂无已完成或已删除的待办",16,ui.muted,false));add(empty,12);
        }
        for(Todo t:items)add(item(t),12);
    }
    View item(Todo todo){
        boolean deleted=todo.getDeleted()!=null;LinearLayout card=new LinearLayout(getContext());card.setOrientation(LinearLayout.VERTICAL);card.setPadding(ui.dp(18),ui.dp(14),ui.dp(18),ui.dp(14));ui.raised(card,30);
        LinearLayout top=new LinearLayout(getContext());top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=ui.text(todo.getTitle()+(todo.getSample()?"（示例）":""),17,ui.ink,true);title.setPaintFlags(title.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setMinHeight(ui.dp(40));title.setGravity(Gravity.CENTER_VERTICAL);title.setContentDescription(todo.getTitle()+"，查看待办");title.setOnClickListener(v->{SoftUi.feedback(v);open.invoke("todo/"+todo.getId());});top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView action=ui.button("恢复",()->restore.invoke(todo.getId(),deleted?"undelete":"restore"),false);action.setTextSize(13);action.setPadding(ui.dp(14),ui.dp(8),ui.dp(14),ui.dp(8));action.setContentDescription("恢复："+todo.getTitle());LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-2,ui.dp(44));ap.leftMargin=ui.dp(12);top.addView(action,ap);card.addView(top,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout state=new LinearLayout(getContext());state.setGravity(Gravity.CENTER_VERTICAL);state.setPadding(0,ui.dp(8),0,0);
        if(todo.getSubject()!=null&&!todo.getSubject().isEmpty()){TextView subject=ui.text(todo.getSubject(),12,colors.ink(todo.getSubject(),ui.dark),true);subject.setPadding(ui.dp(10),ui.dp(5),ui.dp(10),ui.dp(5));subject.setBackground(ui.shape(colors.fill(todo.getSubject(),ui.dark),24));subject.setMaxLines(1);subject.setEllipsize(android.text.TextUtils.TruncateAt.END);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-2,-2);sp.rightMargin=ui.dp(8);sp.width=Math.min(ui.dp(120),(int)Math.ceil(subject.getPaint().measureText(todo.getSubject()))+ui.dp(20));state.addView(subject,sp);}
        TextView badge=ui.text(deleted?"已删除":"已完成",12,deleted?ui.roseInk:ui.primary,true);badge.setPadding(ui.dp(9),ui.dp(5),ui.dp(9),ui.dp(5));badge.setBackground(ui.shape(deleted?ui.rose:ui.tonal,24));state.addView(badge,new LinearLayout.LayoutParams(-2,-2));
        LocalDateTime time=stamp(todo);if(time!=null){TextView date=ui.text(STAMP.format(time),11,ui.muted,false);date.setGravity(Gravity.RIGHT);date.setMaxLines(2);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);tp.leftMargin=ui.dp(8);state.addView(date,tp);}card.addView(state,new LinearLayout.LayoutParams(-1,-2));return card;
    }
}
