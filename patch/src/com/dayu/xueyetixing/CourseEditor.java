package com.dayu.xueyetixing;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

final class CourseEditor {
    private static final String[] DAYS={"周一","周二","周三","周四","周五","周六","周日"};
    private static final DateTimeFormatter CLOCK=DateTimeFormatter.ofPattern("HH:mm");
    private final Context context;
    private final SoftUi ui;
    private final Course selected;
    private final Consumer<StudyState> onSave;
    private final LinearLayout content;
    private final EditText name,teacher,room,from,to;
    private final int[] day,slot;
    private final LocalTime[] times;
    private AlertDialog dialog;
    private boolean committed;

    static void show(Context context,SoftUi ui,StudyState data,Course selected,Consumer<StudyState> onSave){
        new CourseEditor(context,ui,data,selected,onSave).open();
    }
    private CourseEditor(Context context,SoftUi ui,StudyState data,Course selected,Consumer<StudyState> onSave){
        this.context=context;this.ui=ui;this.selected=selected;this.onSave=onSave;
        content=new LinearLayout(context);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(ui.dp(20),ui.dp(4),ui.dp(20),ui.dp(20));
        if(selected!=null){TextView segment=ui.text("当前段：第 "+selected.getFromWeek()+(selected.getFromWeek()==selected.getToWeek()?"":"–"+selected.getToWeek())+" 周",13,ui.primary,true);segment.setPadding(0,ui.dp(8),0,ui.dp(4));content.addView(segment);}
        name=field("课程名称",selected==null?"":selected.getName(),false);
        teacher=field("教师",selected==null?"":selected.getTeacher(),false);
        room=field("教室",selected==null?"":selected.getRoom(),false);
        day=new int[]{selected==null?LocalDate.now().getDayOfWeek().getValue():selected.getDay().getValue()};
        slot=new int[]{selected==null?0:selected.getSlot()};
        TextView dayChoice=choice("星期："+DAYS[day[0]-1]);content.addView(dayChoice);
        dayChoice.setOnClickListener(v->ui.finishDialog(new AlertDialog.Builder(ui.themed()).setTitle("星期").setSingleChoiceItems(DAYS,day[0]-1,(d,i)->{day[0]=i+1;dayChoice.setText("星期："+DAYS[i]);d.dismiss();}).setNegativeButton("取消",null).create()));
        Hours initial=selected==null?null:selected.getCustom();List<Hours> periods=data.getConfig().getPeriods();
        if(initial==null&&periods!=null&&slot[0]>=0&&slot[0]<periods.size())initial=periods.get(slot[0]);
        times=new LocalTime[]{initial==null||initial.getStart()==null?LocalTime.of(9,0):initial.getStart(),initial==null||initial.getEnd()==null?LocalTime.of(10,0):initial.getEnd()};
        TextView start=choice("开始时间："+clock(times[0])),end=choice("结束时间："+clock(times[1]));
        content.addView(start);content.addView(end);
        start.setOnClickListener(v->ui.time(times[0],false,value->{times[0]=value;start.setText("开始时间："+clock(value));}));
        end.setOnClickListener(v->ui.time(times[1],false,value->{times[1]=value;end.setText("结束时间："+clock(value));}));
        if(periods!=null&&!periods.isEmpty()){
            TextView periodChoice=choice("选择节次时间");content.addView(periodChoice);
            List<String> labels=new ArrayList<String>();List<Integer> indices=new ArrayList<Integer>();
            for(int i=0;i<periods.size();i++){Hours hours=periods.get(i);if(hours==null||hours.getStart()==null||hours.getEnd()==null||!hours.getEnd().isAfter(hours.getStart()))continue;indices.add(i);labels.add((i*2+1)+"–"+(i*2+2)+" 节  "+clock(hours.getStart())+"–"+clock(hours.getEnd()));}
            periodChoice.setEnabled(!labels.isEmpty());
            periodChoice.setOnClickListener(v->ui.finishDialog(new AlertDialog.Builder(ui.themed()).setTitle("上课时段").setItems(labels.toArray(new String[0]),(d,i)->{slot[0]=indices.get(i);Hours hours=periods.get(slot[0]);times[0]=hours.getStart();times[1]=hours.getEnd();start.setText("开始时间："+clock(times[0]));end.setText("结束时间："+clock(times[1]));}).setNegativeButton("取消",null).create()));
        }
        from=field("开始周",String.valueOf(selected==null?1:selected.getFromWeek()),true);
        to=field("结束周",String.valueOf(selected==null?18:selected.getToWeek()),true);
    }
    private static String clock(LocalTime value){return value.format(CLOCK);}
    private EditText field(String label,String value,boolean number){
        TextView heading=ui.text(label,13,ui.muted,false);heading.setPadding(0,ui.dp(12),0,ui.dp(6));content.addView(heading);
        EditText edit=new EditText(context);edit.setTextSize(16);edit.setTextColor(ui.ink);edit.setHintTextColor(ui.muted);edit.setIncludeFontPadding(false);RoundedFonts.apply(edit,false);edit.setInputType(number?InputType.TYPE_CLASS_NUMBER:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);edit.setSingleLine(number);edit.setText(value==null?"":value);edit.setPadding(ui.dp(12),ui.dp(12),ui.dp(12),ui.dp(12));edit.setMinHeight(ui.dp(48));edit.setBackground(ui.shape(ui.bg,16));edit.setContentDescription(label);content.addView(edit,new LinearLayout.LayoutParams(-1,-2));return edit;
    }
    private TextView choice(String label){
        TextView value=ui.button(label,()->{},false);value.setGravity(Gravity.CENTER_VERTICAL);value.setPadding(ui.dp(14),ui.dp(12),ui.dp(14),ui.dp(12));LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.topMargin=ui.dp(10);value.setLayoutParams(params);return value;
    }
    private void open(){
        ScrollView scroll=new ScrollView(context);scroll.setClipToPadding(false);scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        dialog=new AlertDialog.Builder(ui.themed()).setTitle(selected==null?"添加课程":"编辑课程").setView(scroll).setNegativeButton("取消",null).setPositiveButton("保存",null).create();
        ui.finishDialog(dialog);Window window=dialog.getWindow();if(window!=null)window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->save());
    }
    private void busy(boolean value){dialog.setCancelable(!value);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!value);dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!value);}
    private void error(String message){ui.finishDialog(new AlertDialog.Builder(ui.themed()).setTitle("课程未保存").setMessage(message).setPositiveButton("确定",null).create());}
    private void save(){
        if(committed){busy(true);reload();return;}
        final Course replacement;
        try{
            String title=name.getText().toString().trim();if(title.isEmpty()){name.setError("请输入课程名称");name.requestFocus();return;}
            int first=Integer.parseInt(from.getText().toString().trim()),last=Integer.parseInt(to.getText().toString().trim());
            if(first<1||last<first||last>60)throw new IllegalArgumentException("周次须为 1–60，结束周不早于开始周");
            if(!times[1].isAfter(times[0]))throw new IllegalArgumentException("结束时间须晚于开始时间");
            replacement=new Course("manual-"+UUID.randomUUID().toString(),title,teacher.getText().toString().trim(),room.getText().toString().trim(),DayOfWeek.of(day[0]),slot[0],first,last,new Hours(times[0],times[1]),false);
        }catch(NumberFormatException failure){error("请输入有效的开始周和结束周");return;}catch(IllegalArgumentException failure){error(failure.getMessage());return;}
        busy(true);
        StoreBridge.save(context,state->{
            List<Course> courses=new ArrayList<Course>(state.getCourses());
            if(selected==null)courses.add(replacement);else{
                String selectedId=selected.getId();int match=-1;
                if(selectedId!=null)for(int i=0;i<courses.size();i++)if(selectedId.equals(courses.get(i).getId())){match=i;break;}
                if(match<0)throw new IllegalStateException("该课程已变化，请关闭后重新打开");
                courses.set(match,replacement);
            }
            return new StudyState(state.getTodos(),courses,state.getExams(),state.getConfig(),state.getReady(),state.getSent(),state.getArmedKeys(),state.getAlarmTimes());
        },failure->{if(failure!=null){busy(false);error("保存失败，请重试");return;}committed=true;reload();});
    }
    private void reload(){
        StoreBridge.load(context,(saved,failure)->{
            if(failure!=null||saved==null){busy(false);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setText("重新读取");ui.finishDialog(new AlertDialog.Builder(ui.themed()).setTitle("课程已保存").setMessage("课表读取失败，请重新读取").setPositiveButton("确定",null).create());return;}
            dialog.dismiss();if(onSave!=null)onSave.accept(saved);
        });
    }
}
