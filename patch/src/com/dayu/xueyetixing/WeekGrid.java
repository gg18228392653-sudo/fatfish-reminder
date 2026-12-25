package com.dayu.xueyetixing;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

final class WeekGrid extends ViewGroup {
    private final SoftUi ui;
    private final LocalDate monday,today;
    private final StudyState data;
    private final SubjectColors colors;
    private final java.util.function.Consumer<StudyState> onSave;
    private final List<Entry> entries=new ArrayList<Entry>();
    private final List<Group> groups=new ArrayList<Group>();
    private final List<Period> periods=new ArrayList<Period>();
    private final List<AxisLabel> axis=new ArrayList<AxisLabel>();
    private final List<View> headings=new ArrayList<View>();
    private final List<Integer> boundaries=new ArrayList<Integer>();
    private final List<Slot> slots=new ArrayList<Slot>();
    private final Paint lines=new Paint(Paint.ANTI_ALIAS_FLAG);
    private float[] positions,basePositions;
    private int gutter,header,gridHeight,visibleDays=7,viewportHeight;
    private float rowHeight;
    private int lastSection;
    private float columnWidth;
    private TextView empty;

    WeekGrid(Context context,SoftUi palette,StudyState data,LocalDate start,LocalDate current){
        this(context,palette,data,start,current,null);
    }
    WeekGrid(Context context,SoftUi palette,StudyState data,LocalDate start,LocalDate current,java.util.function.Consumer<StudyState> onSave){
        super(context);ui=palette;this.data=data;colors=new SubjectColors(data);this.onSave=onSave;monday=start;today=current;setWillNotDraw(false);setClipChildren(false);
        setBackground(ui.shape(ui.surface,18));setTag("week-grid");
        collect(data);buildAxis();buildHeadings();buildTiles();
        if(entries.isEmpty()){empty=ui.text("本周无课",14,ui.muted,true);empty.setGravity(Gravity.CENTER);addView(empty);}
    }

    private void collect(StudyState data){
        Config config=data.getConfig();List<Hours> configured=config.getPeriods();boolean hasReal=false;for(Course c:data.getCourses())if(!c.getSample()){hasReal=true;break;}
        List<Hours> sections = SchoolTimetable.sectionNodes(getContext(), data);
        if (sections != null) {
            lastSection = sections.size();
            for (int i = 0; i < sections.size(); i++) addPeriod(sections.get(i), String.valueOf(i + 1));
        } else {
            lastSection = configured.size() * 2;
            for (int i = 0; i < configured.size(); i++) {
                Hours pair = configured.get(i);
                if (!valid(pair)) continue;
                int first = i * 2 + 1;
                List<Hours> split = SchoolTimetable.splitPeriod(pair);
                if (split.size() == 2) {
                    addPeriod(split.get(0), String.valueOf(first));
                    addPeriod(split.get(1), String.valueOf(first + 1));
                } else {
                    addPeriod(pair, first + "–" + (first + 1));
                }
            }
        }
        List<Course> visible=new ArrayList<>();
        for(Course course:data.getCourses()){
            if(course==null||course.getDay()==null||(hasReal&&course.getSample()))continue;
            long week=config.week(monday.plusDays(course.getDay().getValue()-1));
            if(week>=course.getFromWeek()&&week<=course.getToWeek())visible.add(course);
        }
        for(Course course:CourseConflicts.resolve(CourseDeduplicator.normalize(visible,config),config)){
            int day=course.getDay().getValue()-1;
            long week = config.week(monday.plusDays(day));
            if (week < course.getFromWeek() || week > course.getToWeek()) continue;
            Hours hours=course.getCustom();
            if(hours==null&&configured!=null&&course.getSlot()>=0&&course.getSlot()<configured.size())hours=configured.get(course.getSlot());
            if(!valid(hours))continue;
            int from=minute(hours.getStart()),to=minute(hours.getEnd());
            entries.add(new Entry(course,day,from,to));
        }
        boolean weekend=false;for(Entry e:entries)if(e.day>=5)weekend=true;visibleDays=weekend?7:5;
        Collections.sort(entries,(a,b)->{int result=Integer.compare(a.day,b.day);if(result==0)result=Integer.compare(a.start,b.start);if(result==0)result=Integer.compare(a.end,b.end);return result==0?clean(a.course.getName()).compareTo(clean(b.course.getName())):result;});
        for(Entry entry:entries){
            Group last=groups.isEmpty()?null:groups.get(groups.size()-1);
            if(last!=null&&last.day==entry.day&&last.start==entry.start&&last.end==entry.end)last.entries.add(entry);else groups.add(new Group(entry));
        }
        for(int first=0;first<groups.size();){
            int last=first+1,end=groups.get(first).end,day=groups.get(first).day;
            while(last<groups.size()&&groups.get(last).day==day&&groups.get(last).start<end){end=Math.max(end,groups.get(last).end);last++;}
            List<Integer> lanes=new ArrayList<Integer>();
            for(int i=first;i<last;i++){Group group=groups.get(i);int lane=0;while(lane<lanes.size()&&lanes.get(lane)>group.start)lane++;if(lane==lanes.size())lanes.add(group.end);else lanes.set(lane,group.end);group.lane=lane;}
            for(int i=first;i<last;i++)groups.get(i).laneCount=lanes.size();first=last;
        }
    }
    private void addPeriod(Hours hours, String label) {
        if (valid(hours)) periods.add(new Period(minute(hours.getStart()), minute(hours.getEnd()), label));
    }
    private static boolean valid(Hours hours){return hours!=null&&hours.getStart()!=null&&hours.getEnd()!=null&&hours.getEnd().isAfter(hours.getStart());}
    private static int minute(LocalTime time){return time.getHour()*60+time.getMinute();}
    private static String safe(String text){return text==null?"":text;}
    private static String clean(String text){return Normalizer.normalize(safe(text),Normalizer.Form.NFKC).replaceAll("[\\s\\p{Cf}]+","");}
    private static String clock(int minute){return String.format(java.util.Locale.ROOT,"%02d:%02d",minute/60,minute%60);}

    boolean setViewportHeight(int height){
        if(viewportHeight==height)return false;
        viewportHeight=height;forceLayout();return true;
    }
    private void buildAxis(){
        if(!periods.isEmpty()){
            Period first=periods.get(0),last=periods.get(periods.size()-1);
            int early=first.start,extendedEnd=last.end,lateStart=Integer.MAX_VALUE,lateEnd=last.end;
            for(Entry e:entries){
                early=Math.min(early,e.start);
                String[] source=e.course.getId().split(":",6);
                boolean extra=source.length==6&&"import-v2".equals(source[0])&&source[3].matches("\\d{1,3}")
                        &&Integer.parseInt(source[3])>lastSection;
                if(e.end>last.end&&(extra||e.start>=last.end)){
                    lateStart=Math.min(lateStart,Math.max(e.start,last.end));lateEnd=Math.max(lateEnd,e.end);
                }else extendedEnd=Math.max(extendedEnd,e.end);
            }
            periods.set(0,new Period(early,first.end,first.label));
            last=periods.get(periods.size()-1);
            if(lateStart<Integer.MAX_VALUE){
                periods.set(periods.size()-1,new Period(last.start,Math.min(extendedEnd,lateStart),last.label));
                periods.add(new Period(lateStart,Math.max(lateEnd,extendedEnd),String.valueOf(lastSection+1)));
            }else periods.set(periods.size()-1,new Period(last.start,extendedEnd,last.label));
        }
        addMiddayRows();
        for(Period period:periods){TextView label=ui.text(period.label+"\n"+clock(period.start)+"\n"+clock(period.end),9,ui.muted,false);label.setGravity(Gravity.CENTER);label.setLineSpacing(0,.95f);addView(label);axis.add(new AxisLabel(label,period.start,period.end));}
    }
    private void addMiddayRows() {
        List<Period> midday = new ArrayList<>();
        for (Entry entry : entries) {
            String[] source = entry.course.getId().split(":", 6);
            if (source.length != 6 || !"import-v2".equals(source[0]) || !source[2].matches("1[2-5]")) continue;
            for (int i = 1; i < periods.size(); i++) {
                if (entry.start >= periods.get(i - 1).end && entry.end <= periods.get(i).start) {
                    midday.add(new Period(entry.start, entry.end, "午"));
                    break;
                }
            }
        }
        midday.sort((a, b) -> Integer.compare(a.start, b.start));
        Period previous = null;
        for (Period row : midday) {
            if (previous == null || row.start >= previous.end) {
                previous = row;
                periods.add(row);
            } else if (row.end > previous.end) {
                periods.remove(previous);
                previous = new Period(previous.start, row.end, "午");
                periods.add(previous);
            }
        }
        if (!midday.isEmpty()) periods.sort((a, b) -> Integer.compare(a.start, b.start));
    }
    private String periodLabel(Course course){
        String id=safe(course.getId());String[] stamp=id.split(":",6);
        if(stamp.length==6&&"import-v2".equals(stamp[0])&&stamp[2].matches("\\d{1,3}")&&stamp[3].matches("\\d{1,3}")&&!"0".equals(stamp[2]))return stamp[2]+"–"+stamp[3]+"节";
        if(course.getCustom()==null)return (course.getSlot()*2+1)+"–"+(course.getSlot()*2+2)+"节";
        return "自定";
    }
    private void buildHeadings(){
        TextView month=ui.text(monday.getMonthValue()+"月",12,ui.muted,true);month.setGravity(Gravity.CENTER);addView(month);headings.add(month);
        for(int i=0;i<visibleDays;i++){
            LocalDate day=monday.plusDays(i);boolean current=day.equals(today);
            TextView label=ui.text("周"+"一二三四五六日".charAt(i)+"\n"+day.getDayOfMonth(),12,current?ui.primary:ui.ink,current);
            label.setGravity(Gravity.CENTER);label.setLineSpacing(ui.dp(5),1);label.setContentDescription(day+" "+ScheduleKt.weekday(day)+(current?" 今天":""));
            if(current)label.setBackground(ui.shape(ui.tonal,10));addView(label);headings.add(label);
        }
    }
    private void buildTiles(){
        for(Group group:groups){
            Entry first=group.entries.get(0);
            int ink=colors.ink(first.course.getName(),ui.dark),fill=colors.fill(first.course.getName(),ui.dark);
            LinearLayout tile=new LinearLayout(getContext());tile.setOrientation(LinearLayout.VERTICAL);tile.setPadding(ui.dp(3),ui.dp(4),ui.dp(3),ui.dp(3));ui.ripple(tile,fill,10);tile.setTag("week-course");
            TextView name=ui.text(safe(first.course.getName())+(first.course.getSample()?"（示例）":""),12,ink,true);name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);name.setLineSpacing(ui.dp(1),1);tile.addView(name,new LinearLayout.LayoutParams(-1,-2));
            String info=safe(first.course.getTeacher())+(safe(first.course.getRoom()).isEmpty()?"":"\n"+first.course.getRoom());
            TextView room=ui.text(info,10,ink,false);room.setLineSpacing(0,1);room.setMaxLines(3);room.setEllipsize(TextUtils.TruncateAt.END);room.setPadding(0,ui.dp(3),0,0);tile.addView(room,new LinearLayout.LayoutParams(-1,-2));
            TextView more=null;if(group.entries.size()>1){more=ui.text("+"+(group.entries.size()-1),12,ink,true);more.setPadding(0,ui.dp(4),0,0);tile.addView(more,new LinearLayout.LayoutParams(-1,-2));}
            StringBuilder description=new StringBuilder();for(Entry entry:group.entries){if(description.length()>0)description.append("；");description.append(safe(entry.course.getName())).append(" ").append(clock(entry.start)).append("–").append(clock(entry.end)).append(" 教师：").append(safe(entry.course.getTeacher())).append(" 教室：").append(safe(entry.course.getRoom())).append(" 第 ").append(entry.course.getFromWeek()).append("–").append(entry.course.getToWeek()).append(" 周");}
            tile.setContentDescription(description.toString());tile.setOnClickListener(v->{SoftUi.feedback(v);showDetails(group);});addView(tile);slots.add(new Slot(group,tile,name,room,more));
        }
    }
    private void showDetails(Group group){
        LinearLayout content=new LinearLayout(getContext());content.setOrientation(LinearLayout.VERTICAL);content.setPadding(ui.dp(20),ui.dp(8),ui.dp(20),ui.dp(16));
        final AlertDialog[] dialog={null};
        for(Entry entry:group.entries){
            Course course=entry.course;
            TextView name=ui.text(safe(course.getName())+(course.getSample()?"（示例）":""),18,ui.ink,true);name.setPadding(0,ui.dp(14),0,ui.dp(8));content.addView(name,new LinearLayout.LayoutParams(-1,-2));
            String text=ScheduleKt.md(monday.plusDays(entry.day))+"  "+ScheduleKt.weekday(monday.plusDays(entry.day))+"\n"+clock(entry.start)+"–"+clock(entry.end)+"  "+periodLabel(course);
            if(!safe(course.getRoom()).isEmpty())text+="\n地点："+course.getRoom();
            if(!safe(course.getTeacher()).isEmpty())text+="\n教师："+course.getTeacher();
            text+="\n第 "+course.getFromWeek()+(course.getFromWeek()==course.getToWeek()?"":"–"+course.getToWeek())+" 周";
            TextView details=ui.text(text,14,ui.muted,false);details.setLineSpacing(ui.dp(5),1);details.setTextIsSelectable(true);details.setPadding(0,0,0,ui.dp(10));content.addView(details,new LinearLayout.LayoutParams(-1,-2));
            TextView edit=ui.button("编辑课程",()->{if(dialog[0]!=null)dialog[0].dismiss();CourseEditor.show(getContext(),ui,data,course,onSave);},false);edit.setContentDescription("编辑 "+safe(course.getName())+"，第 "+course.getFromWeek()+"–"+course.getToWeek()+" 周");LinearLayout.LayoutParams action=new LinearLayout.LayoutParams(-1,-2);action.bottomMargin=ui.dp(14);content.addView(edit,action);
        }
        ScrollView scroll=new ScrollView(getContext());scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        dialog[0]=new AlertDialog.Builder(ui.themed()).setTitle(group.entries.size()>1?"同一时段 · "+group.entries.size()+"门课程":"课程详情").setView(scroll).setPositiveButton("关闭",null).create();ui.finishDialog(dialog[0]);
    }
    private float y(int minute){
        if(periods.isEmpty())return 0;
        for(int i=0;i<periods.size();i++){Period p=periods.get(i);if(minute<=p.start)return i*rowHeight;if(minute<p.end)return (i+(minute-p.start)/(float)(p.end-p.start))*rowHeight;}
        return periods.size()*rowHeight;
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int width=MeasureSpec.getSize(widthSpec);if(width==0)width=ui.dp(360);
        gutter=ui.dp(37);header=ui.dp(36);columnWidth=(width-gutter)/(float)visibleDays;
        int available=viewportHeight>0?viewportHeight:getResources().getDisplayMetrics().heightPixels-ui.dp(242);
        rowHeight=Math.max(ui.dp(30),(available-header-ui.dp(4))/(float)Math.max(1,periods.size()));
        for(int i=0;i<headings.size();i++)headings.get(i).measure(MeasureSpec.makeMeasureSpec(i==0?gutter:Math.max(1,(int)columnWidth-ui.dp(2)),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(header,MeasureSpec.EXACTLY));
        for(Slot slot:slots){int tileWidth=Math.max(1,(int)(columnWidth/slot.group.laneCount)-ui.dp(3));slot.name.setTextSize(visibleDays==7?10:11);slot.room.setTextSize(visibleDays==7?9:10);slot.view.measure(MeasureSpec.makeMeasureSpec(tileWidth,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));}
        gridHeight=Math.round(periods.size()*rowHeight);
        for(Slot slot:slots){float units=Math.max(.5f,(y(slot.group.end)-y(slot.group.start))/rowHeight);slot.name.setMaxLines(Math.min(2,Math.max(1,(int)Math.floor(units + .01f))));boolean compact=units<1.5f;slot.room.setVisibility(compact?GONE:VISIBLE);if(slot.more!=null)slot.more.setVisibility(compact?GONE:VISIBLE);slot.room.setMaxLines(Math.min(3,Math.max(1,(int)Math.ceil(units))));int height=Math.max(1,Math.round(y(slot.group.end)-y(slot.group.start))-ui.dp(3));slot.view.measure(MeasureSpec.makeMeasureSpec(Math.max(1,(int)(columnWidth/slot.group.laneCount)-ui.dp(3)),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));}
        for(int i=0;i<axis.size();i++){
            int axisRowHeight=Math.round((i+1)*rowHeight)-Math.round(i*rowHeight);
            axis.get(i).view.measure(MeasureSpec.makeMeasureSpec(gutter-ui.dp(1),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(axisRowHeight,MeasureSpec.EXACTLY));
        }
        if(empty!=null)empty.measure(MeasureSpec.makeMeasureSpec(width-gutter,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(ui.dp(40),MeasureSpec.EXACTLY));
        setMeasuredDimension(resolveSize(width,widthSpec),resolveSize(header+gridHeight+ui.dp(4),heightSpec));
    }
    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom){
        headings.get(0).layout(0,0,gutter,header);for(int i=1;i<headings.size();i++){int x=gutter+Math.round((i-1)*columnWidth)+ui.dp(1);headings.get(i).layout(x,0,x+headings.get(i).getMeasuredWidth(),header);}
        for(Slot slot:slots){int x=gutter+Math.round(slot.group.day*columnWidth+slot.group.lane*columnWidth/slot.group.laneCount)+ui.dp(1),topY=header+Math.round(y(slot.group.start))+ui.dp(1);slot.view.layout(x,topY,x+slot.view.getMeasuredWidth(),topY+slot.view.getMeasuredHeight());}
        for(int i=0;i<axis.size();i++){AxisLabel label=axis.get(i);int topY=header+Math.round(i*rowHeight);label.view.layout(0,topY,label.view.getMeasuredWidth(),topY+label.view.getMeasuredHeight());}
        if(empty!=null)empty.layout(gutter,header+ui.dp(12),right-left,header+ui.dp(52));
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);lines.setStrokeWidth(Math.max(1,ui.dp(1)));lines.setColor(ui.line);lines.setAlpha(ui.dark?150:130);
        for(int i=0;i<=visibleDays;i++){float x=gutter+i*columnWidth;canvas.drawLine(x,header-ui.dp(4),x,header+gridHeight,lines);}
        for(int i=0;i<=periods.size();i++)canvas.drawLine(gutter,header+i*rowHeight,getWidth(),header+i*rowHeight,lines);
        lines.setAlpha(255);
    }
    static final class Entry {final Course course;final int day,start,end;Entry(Course c,int d,int s,int e){course=c;day=d;start=s;end=e;}}
    static final class Group {final int day,start;int end,lane,laneCount=1;final List<Entry> entries=new ArrayList<Entry>();Group(Entry first){day=first.day;start=first.start;end=first.end;entries.add(first);}}
    static final class Period {final int start,end;final String label;Period(int s,int e,String l){start=s;end=e;label=l;}}
    static final class AxisLabel {final TextView view;final int start,end;AxisLabel(TextView v,int s,int e){view=v;start=s;end=e;}}
    static final class Slot {final Group group;final View view;final TextView name,room,more;Slot(Group g,View v,TextView n,TextView r,TextView m){group=g;view=v;name=n;room=r;more=m;}}
}
