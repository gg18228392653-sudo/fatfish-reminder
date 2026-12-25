package com.dayu.xueyetixing;

import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public final class RemindersPanel extends ScrollView {
    private static final DateTimeFormatter CLOCK=DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter STAMP=DateTimeFormatter.ofPattern("M月d日 HH:mm");
    private final LinearLayout body;
    private SoftUi ui;
    private StudyState data,lastInput;
    private SubjectColors colors;
    private Function1<String,Unit> open;
    private boolean saving,historyOpen;
    private long generation;
    private AlertDialog editor;
    private String loadError;
    private final Map<String,LocalDateTime> upcoming=new LinkedHashMap<>();

    public static void render(StudyState data,Composer composer,int flags){render(data,null,composer,flags);}
    public static void render(StudyState data,Function1 open,Composer composer,int flags){
        AndroidView_androidKt.AndroidView((Function1<Context,View>)c->new RemindersPanel(c),null,(Function1<View,Unit>)v->{((RemindersPanel)v).bind(data,open);return Unit.INSTANCE;},composer,0,2);
    }
    public RemindersPanel(Context context){
        super(context);ui=new SoftUi(context);setFillViewport(true);setVerticalScrollBarEnabled(false);setClipToPadding(false);
        body=new LinearLayout(context);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(ui.dp(16),ui.dp(18),ui.dp(16),ui.dp(100));body.setClipChildren(false);body.setClipToPadding(false);addView(body,new ScrollView.LayoutParams(-1,-2));
    }
    @Override protected void onMeasure(int width,int height){
        if(MeasureSpec.getMode(width)==MeasureSpec.AT_MOST)width=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(width),MeasureSpec.EXACTLY);
        if(MeasureSpec.getMode(height)==MeasureSpec.AT_MOST)height=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(height),MeasureSpec.EXACTLY);
        super.onMeasure(width,height);
    }
    public void bind(StudyState next,Function1 navigate){
        SoftUi palette=new SoftUi(getContext());boolean dirty=next!=lastInput||palette.dark!=ui.dark;
        open=navigate;ui=palette;if(next!=lastInput){lastInput=next;data=next;loadError=null;}if(dirty||body.getChildCount()==0)build();
    }
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();reload(null);}
    @Override protected void onDetachedFromWindow(){generation++;if(editor!=null){editor.dismiss();editor=null;}super.onDetachedFromWindow();}
    private void reload(Runnable complete){
        long request=++generation;
        StoreBridge.load(getContext(),(saved,error)->{if(request!=generation)return;if(error!=null){loadError="提醒读取失败";build();return;}data=saved;loadError=null;build();if(complete!=null)complete.run();});
    }
    private void build(){
        int scroll=getScrollY();ui=new SoftUi(getContext());setBackgroundColor(ui.bg);body.removeAllViews();
        add(ui.text("提醒",28,ui.ink,true),12);
        if(data==null){TextView status=ui.text(loadError==null?"正在读取提醒…":loadError,15,ui.muted,false);status.setPadding(0,ui.dp(16),0,ui.dp(16));add(status,12);if(loadError!=null)add(ui.button("重试",()->reload(null),false),12);return;}
        if(loadError!=null)add(ui.button("提醒读取失败 · 重试",()->reload(null),false),12);
        colors=new SubjectColors(data);nextTimes();
        section("每日提醒");
        add(timingCard("早间提醒",0,data.getConfig().getMorning()),12);
        add(timingCard("午间提醒",1,data.getConfig().getNoon()),12);
        add(timingCard("晚间复盘",2,data.getConfig().getEvening()),12);
        section("待办与日程");
        List<Todo> todos=new ArrayList<>();LocalDateTime now=LocalDateTime.now();
        for(Todo todo:data.getTodos())if(todo.getDeleted()==null&&todo.completedAt(now)==null&&(todo.getDue()!=null||todo.getStart()!=null||todo.getRepeatDay()!=null))todos.add(todo);
        todos.sort(Comparator.comparing((Todo t)->t.getStart()!=null?t.getStart():t.getDue()!=null?t.getDue().atTime(23,59):LocalDateTime.MAX));
        if(todos.isEmpty()){TextView empty=ui.text("暂无待办与日程提醒",15,ui.muted,false);empty.setPadding(ui.dp(18),ui.dp(20),ui.dp(18),ui.dp(20));ui.surface(empty,28);add(empty,12);}
        for(Todo todo:todos)add(todoCard(todo),12);
        history();
        post(()->scrollTo(0,scroll));
    }
    private void nextTimes(){
        upcoming.clear();LocalDateTime now=LocalDateTime.now();
        for(int i=0;i<8;i++)for(Reminder reminder:ReminderRulesKt.reminders(now.toLocalDate().plusDays(i),data)){
            if(reminder.getAt().isBefore(now))continue;String key=reminder.getKey();int divider=key.indexOf('|');String type=divider<0?key:key.substring(0,divider);if(!upcoming.containsKey(type))upcoming.put(type,reminder.getAt());
        }
    }
    private View timingCard(String title,int index,Timing timing){
        LinearLayout card=card();header(card,title+" · "+CLOCK.format(timing.getTime()),()->editTiming(title,index));
        String summary=(timing.getEnabled()?"已开启":"已关闭")+" · "+days(timing.getDays());
        if(index==1)summary+=" · 有课日 "+CLOCK.format(data.getConfig().getClassNoon());
        if(index==2&&data.getConfig().getAfterClass())summary+=" · 课后45分钟";
        detail(card,summary);
        if(timing.getEnabled()){LocalDateTime next=upcoming.get(new String[]{"MORNING","NOON","EVENING"}[index]);if(next!=null)detail(card,"下次 · "+STAMP.format(next));}
        if(index==2){String closing=data.getConfig().getClosing();if(closing!=null&&!closing.trim().isEmpty())detail(card,closing);}
        return card;
    }
    private View todoCard(Todo todo){
        LinearLayout card=card();header(card,todo.getTitle()+(todo.getSample()?"（示例）":""),()->navigate("edit/"+todo.getId()));
        if(todo.getSubject()!=null&&!todo.getSubject().trim().isEmpty()){TextView tag=ui.text(todo.getSubject(),12,colors.ink(todo.getSubject(),ui.dark),true);tag.setPadding(ui.dp(10),ui.dp(5),ui.dp(10),ui.dp(5));tag.setBackground(ui.shape(colors.fill(todo.getSubject(),ui.dark),24));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-2,-2);sp.topMargin=ui.dp(5);card.addView(tag,sp);}
        if(todo.getKind()==Kind.EVENT&&todo.getStart()!=null){
            LocalDateTime at=todo.getStart().minusHours(1);detail(card,"开始 · "+STAMP.format(todo.getStart()));detail(card,"提醒 · "+STAMP.format(at)+"（提前 1 小时）");
            if(at.isBefore(LocalDateTime.now()))detail(card,"提醒时间已过");
        }else{
            if(todo.getDue()!=null)detail(card,"截止 · "+todo.getDue().getYear()+"年"+todo.getDue().getMonthValue()+"月"+todo.getDue().getDayOfMonth()+"日");
            if(todo.getRepeatDay()!=null)detail(card,"重复 · 每周"+day(todo.getRepeatDay())+(todo.getRepeatTime()==null?"":" "+CLOCK.format(todo.getRepeatTime())));
            if(todo.getStart()!=null)detail(card,"开始 · "+STAMP.format(todo.getStart()));
            detail(card,"早间、午间与晚间汇总");
        }
        return card;
    }
    private void editTiming(String title,int index){
        if(saving)return;Config config=data.getConfig();Timing timing=index==0?config.getMorning():index==1?config.getNoon():config.getEvening();
        LinearLayout form=new LinearLayout(getContext());form.setOrientation(LinearLayout.VERTICAL);form.setPadding(ui.dp(20),ui.dp(8),ui.dp(20),ui.dp(20));
        Switch enabled=toggle(form,"开启提醒",timing.getEnabled());LocalTime[] time={timing.getTime()},classNoon={config.getClassNoon()};
        timeRow(form,index==1?"无课日时间":"提醒时间",time);
        if(index==1)timeRow(form,"有课日时间",classNoon);
        label(form,"重复日期");CheckBox[] checks=new CheckBox[7];
        for(int row=0;row<3;row++){
            LinearLayout weekdays=new LinearLayout(getContext());for(int col=0;col<3;col++){
                int i=row*3+col;if(i>=7){weekdays.addView(new View(getContext()),new LinearLayout.LayoutParams(0,1,1));continue;}
                DayOfWeek weekday=DayOfWeek.of(i+1);CheckBox check=new CheckBox(ui.themed());checks[i]=check;check.setText("周"+day(weekday));check.setTextColor(ui.ink);check.setTextSize(14);check.setMinHeight(ui.dp(48));check.setPadding(0,0,0,0);check.setChecked(timing.getDays().contains(weekday));check.setButtonTintList(ColorStateList.valueOf(ui.primary));RoundedFonts.apply(check,false);weekdays.addView(check,new LinearLayout.LayoutParams(0,-2,1));
            }form.addView(weekdays,new LinearLayout.LayoutParams(-1,-2));
        }
        Switch after=index==2?toggle(form,"课后提醒",config.getAfterClass()):null;
        if(index==2){TextView rule=ui.text("有课日：最后一节课结束后 45 分钟",13,ui.muted,false);rule.setPadding(0,ui.dp(4),0,ui.dp(8));form.addView(rule);}
        EditText closing=null;if(index==2){label(form,"复盘内容");closing=new EditText(ui.themed());closing.setText(config.getClosing());closing.setTextColor(ui.ink);closing.setHintTextColor(ui.muted);closing.setTextSize(16);closing.setMinLines(2);closing.setMaxLines(5);closing.setGravity(Gravity.TOP);closing.setPadding(ui.dp(14),ui.dp(12),ui.dp(14),ui.dp(12));closing.setBackground(ui.shape(ui.bg,18));RoundedFonts.apply(closing,false);form.addView(closing,new LinearLayout.LayoutParams(-1,-2));}
        ScrollView scroll=new ScrollView(getContext());scroll.setClipToPadding(false);scroll.addView(form,new ScrollView.LayoutParams(-1,-2));
        TextView error=ui.text("",13,ui.roseInk,false);error.setPadding(0,ui.dp(10),0,0);error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);form.addView(error);
        AlertDialog dialog=new AlertDialog.Builder(ui.themed()).setTitle(title).setView(scroll).setNegativeButton("取消",null).setPositiveButton("保存",null).create();editor=dialog;final EditText closingField=closing;
        ui.finishDialog(dialog);dialog.getButton(-1).setOnClickListener(v->{
            Set<DayOfWeek> selected=EnumSet.noneOf(DayOfWeek.class);for(int i=0;i<7;i++)if(checks[i].isChecked())selected.add(DayOfWeek.of(i+1));
            if(enabled.isChecked()&&selected.isEmpty()){error.setText("请选择提醒日期");return;}
            Timing next=new Timing(time[0],selected,enabled.isChecked());boolean afterValue=after!=null&&after.isChecked();String closingValue=closingField==null?null:closingField.getText().toString();
            saving=true;dialog.getButton(-1).setEnabled(false);dialog.getButton(-2).setEnabled(false);dialog.setCancelable(false);error.setText("");
            StoreBridge.save(getContext(),state->{Config old=state.getConfig();Config updated=new Config(old.getSemester(),old.getPeriods(),index==0?next:old.getMorning(),index==1?next:old.getNoon(),index==1?classNoon[0]:old.getClassNoon(),index==2?next:old.getEvening(),index==2?afterValue:old.getAfterClass(),index==2?closingValue:old.getClosing());return new StudyState(state.getTodos(),state.getCourses(),state.getExams(),updated,state.getReady(),state.getSent(),state.getArmedKeys(),state.getAlarmTimes());},failure->{
                saving=false;if(failure!=null){dialog.getButton(-1).setEnabled(true);dialog.getButton(-2).setEnabled(true);dialog.setCancelable(true);error.setText("保存失败，请重试");return;}
                dialog.dismiss();if(editor==dialog)editor=null;if(isAttachedToWindow())reload(null);
            });
        });
        dialog.setOnDismissListener(v->{if(editor==dialog)editor=null;});
    }
    private Switch toggle(LinearLayout parent,String title,boolean checked){Switch value=new Switch(ui.themed());value.setText(title);value.setTextColor(ui.ink);value.setTextSize(15);value.setMinimumHeight(ui.dp(56));value.setChecked(checked);RoundedFonts.apply(value,false);parent.addView(value,new LinearLayout.LayoutParams(-1,-2));return value;}
    private void timeRow(LinearLayout parent,String title,LocalTime[] selected){
        LinearLayout row=new LinearLayout(getContext());row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,ui.dp(4),0,ui.dp(4));TextView text=ui.text(title,15,ui.ink,false);row.addView(text,new LinearLayout.LayoutParams(0,-2,1));
        TextView action=ui.button(CLOCK.format(selected[0]),()->{},false);action.setOnClickListener(v->{SoftUi.feedback(v);ui.time(selected[0],false,chosen->{selected[0]=chosen;action.setText(CLOCK.format(chosen));});});action.setContentDescription(title+"，"+CLOCK.format(selected[0]));row.addView(action);parent.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }
    private void history(){
        List<Object> sent=new ArrayList<>(data.getSent());sent.sort((a,b)->{LocalDateTime x=sentTime(a),y=sentTime(b);return Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder()).compare(x,y);});
        TextView toggle=ui.button("发送历史 · "+sent.size()+" 条"+(historyOpen?"（收起）":"（展开）"),()->{historyOpen=!historyOpen;build();},false);LinearLayout.LayoutParams spacing=new LinearLayout.LayoutParams(-1,-2);spacing.topMargin=ui.dp(18);body.addView(toggle,spacing);
        if(!historyOpen)return;
        if(sent.isEmpty()){TextView empty=ui.text("暂无发送记录",14,ui.muted,false);empty.setPadding(ui.dp(4),ui.dp(14),0,0);add(empty,12);}
        for(Object record:sent){LinearLayout card=card();TextView title=ui.text(sentText(record,"getTitle"),16,ui.ink,true);card.addView(title);LocalDateTime at=sentTime(record);if(at!=null)detail(card,STAMP.format(at));String text=sentText(record,"getBody");if(!text.isEmpty())detail(card,text);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=ui.dp(12);body.addView(card,lp);}
    }
    private static String sentText(Object record,String name){try{Object value=record.getClass().getMethod(name).invoke(record);return value==null?"":value.toString();}catch(Exception failure){return "";}}
    private static LocalDateTime sentTime(Object record){try{return (LocalDateTime)record.getClass().getMethod("getTime").invoke(record);}catch(Exception failure){return null;}}
    private void navigate(String route){
        if(open!=null){open.invoke(route);return;}Context context=getContext();while(context instanceof ContextWrapper&&!(context instanceof MainActivity))context=((ContextWrapper)context).getBaseContext();if(context instanceof MainActivity){MainActivity.access$setRoute((MainActivity)context,route);return;}toast("暂时无法打开编辑");
    }
    private void toast(String text){android.widget.Toast.makeText(getContext(),text,android.widget.Toast.LENGTH_SHORT).show();}
    private void section(String text){TextView title=ui.text(text,15,ui.muted,true);title.setPadding(ui.dp(4),ui.dp(18),0,ui.dp(10));add(title,0);}
    private void label(LinearLayout parent,String text){TextView title=ui.text(text,13,ui.muted,false);title.setPadding(0,ui.dp(14),0,ui.dp(8));parent.addView(title);}
    private LinearLayout card(){LinearLayout card=new LinearLayout(getContext());card.setOrientation(LinearLayout.VERTICAL);card.setPadding(ui.dp(18),ui.dp(12),ui.dp(18),ui.dp(14));ui.raised(card,30);return card;}
    private void header(LinearLayout card,String text,Runnable edit){LinearLayout row=new LinearLayout(getContext());row.setGravity(Gravity.CENTER_VERTICAL);TextView title=ui.text(text,16,ui.ink,true);LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(0,-2,1);titleParams.rightMargin=ui.dp(12);row.addView(title,titleParams);TextView button=ui.button("编辑",edit,false);button.setTextSize(13);button.setPadding(ui.dp(14),ui.dp(8),ui.dp(14),ui.dp(8));button.setContentDescription("编辑"+text);row.addView(button,new LinearLayout.LayoutParams(-2,ui.dp(44)));card.addView(row,new LinearLayout.LayoutParams(-1,-2));}
    private void detail(LinearLayout card,String text){TextView value=ui.text(text,13,ui.muted,false);value.setLineSpacing(ui.dp(2),1);value.setPadding(0,ui.dp(5),0,0);card.addView(value,new LinearLayout.LayoutParams(-1,-2));}
    private void add(View view,int bottom){LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.bottomMargin=ui.dp(bottom);body.addView(view,params);}
    private static String day(DayOfWeek weekday){return String.valueOf("一二三四五六日".charAt(weekday.getValue()-1));}
    private static String days(Set<DayOfWeek> values){if(values.isEmpty())return "未选择日期";if(values.size()==7)return "每天";if(values.size()==5&&!values.contains(DayOfWeek.SATURDAY)&&!values.contains(DayOfWeek.SUNDAY))return "周一至周五";StringBuilder result=new StringBuilder();for(DayOfWeek value:DayOfWeek.values())if(values.contains(value)){if(result.length()>0)result.append("、");result.append("周").append(day(value));}return result.toString();}
}
