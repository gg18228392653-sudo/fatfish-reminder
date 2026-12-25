package com.dayu.xueyetixing;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import java.time.DayOfWeek;
import java.time.LocalDate;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public final class WeekPanel extends ScrollView {
    SoftUi ui;
    final LinearLayout body;
    StudyState data;
    LocalDate today;
    int offset;
    public static void render(StudyState data,LocalDate today,Composer composer,int flags){
        AndroidView_androidKt.AndroidView((Function1<Context,View>)c->new WeekPanel(c),null,(Function1<View,Unit>)v->{((WeekPanel)v).bind(data,today);return Unit.INSTANCE;},composer,0,2);
    }
    WeekPanel(Context c){
        super(c);ui=new SoftUi(c);offset=PageSwipe.weekOffset(c);setId(0x00da7101);setSaveEnabled(true);setFillViewport(true);setVerticalScrollBarEnabled(false);setClipToPadding(false);
        body=column();body.setPadding(ui.dp(8),ui.dp(4),ui.dp(8),ui.dp(16));body.setClipChildren(false);body.setClipToPadding(false);addView(body,new ScrollView.LayoutParams(-1,-2));
    }
    @Override protected void onMeasure(int width,int height){
        if(MeasureSpec.getMode(width)==MeasureSpec.AT_MOST)width=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(width),MeasureSpec.EXACTLY);
        if(MeasureSpec.getMode(height)==MeasureSpec.AT_MOST)height=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(height),MeasureSpec.EXACTLY);
        int available=MeasureSpec.getSize(height)-getPaddingTop()-getPaddingBottom()-body.getPaddingTop()-body.getPaddingBottom();
        int horizontal=getPaddingLeft()+getPaddingRight()+body.getPaddingLeft()+body.getPaddingRight();
        WeekGrid grid=null;
        for(int i=0;i<body.getChildCount();i++){
            View child=body.getChildAt(i);
            if(child.getVisibility()==GONE)continue;
            LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)child.getLayoutParams();
            available-=lp.topMargin+lp.bottomMargin;
            if(child instanceof WeekGrid){grid=(WeekGrid)child;continue;}
            child.measure(getChildMeasureSpec(width,horizontal+lp.leftMargin+lp.rightMargin,lp.width),
                    getChildMeasureSpec(MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED),0,lp.height));
            available-=child.getMeasuredHeight();
        }
        if(grid!=null&&grid.setViewportHeight(Math.max(1,available)))body.forceLayout();
        super.onMeasure(width,height);
    }
    void bind(StudyState next,LocalDate day){
        SoftUi palette=new SoftUi(getContext());boolean dirty=data!=next||today==null||!today.equals(day)||palette.dark!=ui.dark;
        data=next;today=day;ui=palette;
        Context host=getContext();while(host instanceof ContextWrapper&&!(host instanceof Activity)){Context base=((ContextWrapper)host).getBaseContext();if(base==host)break;host=base;}
        if(host instanceof Activity&&data!=null&&day!=null){Intent intent=((Activity)host).getIntent();if(intent!=null&&intent.hasExtra("import_week")){int imported=intent.getIntExtra("import_week",0);intent.removeExtra("import_week");if(imported>0){offset=imported-(int)data.getConfig().week(day);dirty=true;}}}
        if(dirty)build();
        PageSwipe.rememberWeek(this);
    }
    LinearLayout column(){LinearLayout v=new LinearLayout(getContext());v.setOrientation(LinearLayout.VERTICAL);return v;}
    void add(LinearLayout target,View v,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=ui.dp(bottom);if(!(v instanceof WeekGrid)){p.leftMargin=ui.dp(12);p.rightMargin=ui.dp(12);}target.addView(v,p);}
    void build(){
        if(data==null||today==null)return;
        setBackgroundColor(ui.bg);
        LocalDate monday=today.with(DayOfWeek.MONDAY).plusWeeks(offset);
        LinearLayout nextContent=column();
        long week=data.getConfig().week(today.plusWeeks(offset));
        TitleLine title=new TitleLine(getContext(),week>0?"第 "+week+" 周":"学期未开始");
        add(nextContent,title,4);
        LinearLayout controls=new LinearLayout(getContext());controls.setGravity(Gravity.CENTER_VERTICAL);
        TextView previous=weekButton("上一周",()->move(-1)),next=weekButton("下一周",()->move(1));
        controls.addView(previous,new LinearLayout.LayoutParams(ui.dp(64),ui.dp(48)));
        TextView range=ui.text(ScheduleKt.md(monday)+" — "+ScheduleKt.md(monday.plusDays(6)),13,ui.muted,false);range.setGravity(Gravity.CENTER);range.setPadding(ui.dp(4),0,ui.dp(4),0);controls.addView(range,new LinearLayout.LayoutParams(0,-2,1));
        controls.addView(next,new LinearLayout.LayoutParams(ui.dp(64),ui.dp(48)));add(nextContent,controls,8);
        add(nextContent,new WeekGrid(getContext(),ui,data,monday,today,saved->{data=saved;build();}),0);
        // Build the complete replacement off-screen, then swap all children in one UI turn.
        // The existing grid remains visible until the next week's grid is ready.
        body.removeAllViews();
        while(nextContent.getChildCount()>0){
            View child=nextContent.getChildAt(0);
            nextContent.removeViewAt(0);
            body.addView(child,child.getLayoutParams());
        }
        body.requestLayout();
    }
    TextView weekButton(String label,Runnable click){TextView view=ui.button(label,click,false);view.setTextSize(12);view.setPadding(ui.dp(8),ui.dp(8),ui.dp(8),ui.dp(8));return view;}
    void move(int amount) {
        offset += amount;
        PageSwipe.rememberWeek(this);
        SoftUi.feedback(this);
        build();
        scrollTo(0, 0);
    }
    final class TitleLine extends ViewGroup {
        final TextView title,pill,create;
        TitleLine(Context c,String week){
            super(c);setClipChildren(false);setClipToPadding(false);title=new InkLabel(c);title.setText("课表");title.setTextSize(28);title.setTextColor(ui.ink);RoundedFonts.apply(title,true);title.setSingleLine(true);title.setTag("week-title");
            pill=new InkLabel(c);pill.setText(week);pill.setTextSize(14);pill.setTextColor(ui.primary);RoundedFonts.apply(pill,true);pill.setTag("week-pill");pill.setSingleLine(true);pill.setGravity(Gravity.CENTER);pill.setPadding(ui.dp(12),0,ui.dp(12),0);pill.setBackground(ui.shape(ui.tonal,99));addView(title);addView(pill);
            create=ui.button("添加课程",()->CourseEditor.show(getContext(),ui,data,null,saved->{data=saved;build();}),false);create.setTextSize(13);create.setPadding(ui.dp(12),ui.dp(8),ui.dp(12),ui.dp(8));create.setSingleLine(true);addView(create);
        }
        @Override protected void onMeasure(int widthSpec,int heightSpec){
            int available=MeasureSpec.getSize(widthSpec),free=MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED),gap=ui.dp(12);
            title.measure(free,free);pill.measure(free,free);create.measure(free,free);
            int height=Math.max(title.getMeasuredHeight(),pill.getMeasuredHeight());
            title.measure(MeasureSpec.makeMeasureSpec(title.getMeasuredWidth(),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));
            pill.measure(MeasureSpec.makeMeasureSpec(pill.getMeasuredWidth(),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));
            create.measure(MeasureSpec.makeMeasureSpec(Math.min(create.getMeasuredWidth(),Math.max(ui.dp(48),available-title.getMeasuredWidth()-gap)),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(ui.dp(48),MeasureSpec.EXACTLY));
            boolean stacked=title.getMeasuredWidth()+gap+pill.getMeasuredWidth()+gap+create.getMeasuredWidth()>available;
            setMeasuredDimension(resolveSize(available,widthSpec),resolveSize(Math.max(ui.dp(48),height)+(stacked?height+ui.dp(4):0),heightSpec));
        }
        @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
            int width=r-l,gap=ui.dp(12),height=title.getMeasuredHeight(),rowHeight=Math.max(ui.dp(48),height);boolean stacked=title.getMeasuredWidth()+gap+pill.getMeasuredWidth()+gap+create.getMeasuredWidth()>width;
            int titleTop=(rowHeight-height)/2;title.layout(0,titleTop,title.getMeasuredWidth(),titleTop+height);int left=stacked?0:title.getMeasuredWidth()+gap,top=stacked?rowHeight+ui.dp(4):titleTop;pill.layout(left,top,left+pill.getMeasuredWidth(),top+height);
            int createTop=(rowHeight-create.getMeasuredHeight())/2;create.layout(width-create.getMeasuredWidth(),createTop,width,createTop+create.getMeasuredHeight());
        }
    }
    @Override protected Parcelable onSaveInstanceState(){Saved saved=new Saved(super.onSaveInstanceState());saved.offset=offset;return saved;}
    @Override protected void onRestoreInstanceState(Parcelable value){if(value instanceof Saved){Saved saved=(Saved)value;offset=saved.offset;super.onRestoreInstanceState(saved.getSuperState());build();}else super.onRestoreInstanceState(value);}
    static final class Saved extends View.BaseSavedState {
        int offset;Saved(Parcelable state){super(state);}Saved(Parcel source){super(source);offset=source.readInt();}
        @Override public void writeToParcel(Parcel target,int flags){super.writeToParcel(target,flags);target.writeInt(offset);}
        public static final Parcelable.Creator<Saved> CREATOR=new Parcelable.Creator<Saved>(){public Saved createFromParcel(Parcel source){return new Saved(source);}public Saved[] newArray(int n){return new Saved[n];}};
    }
}
