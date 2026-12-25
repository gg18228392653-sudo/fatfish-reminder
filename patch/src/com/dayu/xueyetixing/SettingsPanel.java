package com.dayu.xueyetixing;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import kotlin.Unit;
import kotlin.jvm.functions.*;
import java.time.*;
import java.util.*;

public final class SettingsPanel extends ScrollView {
    StudyState data;
    ThemeMode theme;
    ReminderAccess access;
    Function1<ThemeMode,Unit> selectTheme;
    Function1<String,Unit> open;
    Function1<Function1<StudyState,StudyState>,Unit> change;
    Function0<Unit> enable,battery,clear;
    LinearLayout body;
    int bg,surface,ink,muted,blue,line,tonal;
    boolean dark;
    SoftUi ui;
    static StudyState latest;
    final java.util.Set<Dialog> pages=new java.util.HashSet<>();
    final java.util.Map<Dialog,Runnable> refreshers=new java.util.LinkedHashMap<>();

    public static void render(final StudyState d, final ThemeMode t, final Function1 st, final ReminderAccess a,
        final Function0 e, final Function0 b, boolean x, final Function1 o, final Function1 c, final Function0 cl, Composer composer,int changed) {
        latest=d;
        AndroidView_androidKt.AndroidView(new Function1<Context,View>() {
            public View invoke(Context context) { return new SettingsPanel(context); }
        },null,new Function1<View,Unit>() {
            public Unit invoke(View view) { ((SettingsPanel)view).bind(d,t,st,a,e,b,o,c,cl); return Unit.INSTANCE; }
        },composer,0,2);
    }
    public SettingsPanel(Context c) {
        super(c);
        setFillViewport(true); setClipToPadding(false); setVerticalScrollBarEnabled(false);
        body=new LinearLayout(c); body.setOrientation(1); body.setPadding(dp(20),dp(18),dp(20),dp(32));
        addView(body,new ScrollView.LayoutParams(-1,-2));
    }
    void bind(StudyState d,ThemeMode t,Function1 st,ReminderAccess a,Function0 e,Function0 b,Function1 o,Function1 c,Function0 cl) {
        boolean refresh=data!=d||theme!=t||access!=a;
        data=d; theme=t; selectTheme=st; access=a; enable=e; battery=b; open=o; change=c; clear=cl;
        latest=d;
        if(refresh) { build(); for(Runnable update:new ArrayList<Runnable>(refreshers.values()))update.run(); }
    }
    void bindPreview(StudyState state) {
        data = state;
        theme = ThemeMode.valueOf(ThemeDefaults.mode(getContext()));
        build();
    }
    void palette() {
        ui=new SoftUi(getContext(),theme==null?"SYSTEM":theme.name());dark=ui.dark;
        bg=ui.bg;surface=ui.surface;ink=ui.ink;muted=ui.muted;blue=ui.primary;line=ui.line;tonal=ui.tonal;
        setBackgroundColor(bg);
    }
    void build() {
        palette(); body.removeAllViews();
        LinearLayout brand=new LinearLayout(getContext());brand.setGravity(Gravity.CENTER_VERTICAL);brand.setPadding(0,0,0,dp(20));
        LinearLayout brandText=new LinearLayout(getContext());brandText.setOrientation(1);
        brandText.addView(text("设置",28,ink,true));
        TextView brandName=text("大肥鱼提醒",14,muted,false);brandName.setPadding(0,dp(8),0,0);brandText.addView(brandName);
        brand.addView(brandText,new LinearLayout.LayoutParams(0,-2,1));
        BrandArt mascot = new BrandArt(getContext(), false);
        brand.addView(mascot, new LinearLayout.LayoutParams(dp(78), dp(74)));

        body.addView(brand,new LinearLayout.LayoutParams(-1,-2));
        section("课表与考试");
        LinearLayout schedule = group();
        row(schedule, "import", "导入课表", "海大教务、Excel、WakeUp", this::launchImport, true);
        row(schedule, "course", "课程管理", data.getCourses().size()+" 条课程", this::courseList, true);
        row(schedule, "calendar", "学期开始", data.getConfig().getSemester().toString(),
                () -> pickDate(data.getConfig().getSemester(), date -> {
                    SemesterSelection.remember(getContext(), date);
                    config(old -> new Config(date, old.getPeriods(), old.getMorning(), old.getNoon(), old.getClassNoon(), old.getEvening(), old.getAfterClass(), old.getClosing()));
                }), true);
        row(schedule, "clock", "节次时间", "", this::periods, true);
        row(schedule, "exam", "考试倒计时", ExamCountdown.upcoming(data).size()+" 项考试", this::exams, false);
        section("提醒");
        LinearLayout reminders = group();
        row(reminders, "clock", "提醒时间", "早间、午间、晚间", this::reminders, true);
        row(reminders, "bell", "通知与后台", "通知权限、准时提醒、省电设置", this::reminderPermissions, true);
        row(reminders, "sound", "声音与振动", "", () -> navigate("channels"), false);
        section("外观");
        LinearLayout appearance = group();
        row(appearance, "theme", "显示模式", theme.getLabel(), this::themes, false);
        row(appearance, "update", "检查更新", AppUpdater.versionLabel(getContext()),
                () -> AppUpdater.checkManually(getContext()), false);
        section("数据管理");
        int destructiveColor = dark ? 0xFFFFB4AB : 0xFF9F231B;
        row(group(), "trash", "清除所有数据", null, () -> confirmClearAppData(destructiveColor), false, destructiveColor);
    }

    private void confirmClearAppData(int destructiveColor) {
        AlertDialog dialog = new AlertDialog.Builder(dialogContext())
                .setTitle("清除所有数据？")
                .setMessage("这将永久删除本机 App 中的课表、待办、考试、提醒、设置和教务登录状态。清除后 App 会退出，下次打开时将重新进入新手指引。")
                .setNegativeButton("取消", null)
                .setPositiveButton("确认清除", null)
                .create();
        dialog.show();
        Button confirm = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        confirm.setTextColor(destructiveColor);
        confirm.setOnClickListener(view -> {
            confirm.setEnabled(false);
            ActivityManager manager = getContext().getSystemService(ActivityManager.class);
            try {
                if (manager != null && manager.clearApplicationUserData()) {
                    dialog.dismiss();
                    return;
                }
            } catch (SecurityException denied) {
                // Some managed devices restrict clearing app data.
            }
            dialog.dismiss();
            error("无法清除 App 数据。请在手机的应用存储设置中重试。");
        });
    }

    private void reminderPermissions() {
        LinearLayout content = pageContent();
        content.addView(new ReminderSetup(getContext()));
        page("通知与后台", content, null, null);
        content.setBackgroundColor(bg);
    }

    void navigate(String route) { closePages();open.invoke(route); }
    void closePages(){for(Dialog dialog:new ArrayList<Dialog>(pages))dialog.dismiss();pages.clear();refreshers.clear();}
    @Override protected void onDetachedFromWindow(){closePages();super.onDetachedFromWindow();}
    void launchImport() { getContext().startActivity(new Intent(getContext(),CourseImportActivity.class)); }
    static StudyState replace(StudyState s,List<Course> courses,List<Exam> exams,Config config) {
        return new StudyState(s.getTodos(),courses==null?s.getCourses():courses,exams==null?s.getExams():exams,config==null?s.getConfig():config,s.getReady(),s.getSent(),s.getArmedKeys(),s.getAlarmTimes());
    }
    void mutate(Function1<StudyState,StudyState> f) { change.invoke(f); }
    void config(Function1<Config,Config> f) { mutate(s->replace(s,null,null,f.invoke(s.getConfig()))); }
    public static void importCourses(Context context,final java.util.List<Course> courses,final LocalDate semester,java.util.function.Consumer<Throwable> completed) {
        importCourses(context, courses, semester, false, completed);
    }
    static void importCourses(Context context, List<Course> courses, LocalDate semester, boolean replaceImported,
                              java.util.function.Consumer<Throwable> completed) {
        StoreBridge.save(context,s->{
            Config cfg=s.getConfig();
            LocalDate selected=SemesterSelection.preferred(context,semester==null?cfg.getSemester():semester);
            cfg=SemesterSelection.dated(cfg,selected);
            List<Course> combined = replaceImported ? CourseDeduplicator.replaceImported(s.getCourses(), courses, cfg, selected)
                    : CourseDeduplicator.mergeImported(s.getCourses(), courses, cfg, selected);
            List<Course> updated = CourseConflicts.resolve(combined, cfg);
            if (!replaceImported && combined.equals(updated)) return replace(s, updated, null, cfg);
            try { CourseDedupMigration.snapshot(context.getFilesDir(), s.getCourses()); }
            catch (java.io.IOException failure) { throw new IllegalStateException("Cannot back up existing courses", failure); }
            return replace(s, updated, null, cfg);
        },failure->{if(failure!=null){completed.accept(failure);return;}StoreBridge.load(context,(saved,readFailure)->{if(readFailure==null)latest=saved;completed.accept(readFailure);});});
    }
    static void importHainanExport(Context context, List<Course> courses, LocalDate semester, String term,
                                   java.util.function.Consumer<Throwable> completed) {
        StoreBridge.save(context, state -> {
            Config config = state.getConfig();
            if (!semester.equals(HainanExport.destinationDate(context, state, term)))
                throw new IllegalStateException("Semester date changed while importing");
            List<Course> updated = CourseDeduplicator.replaceHainanExport(state.getCourses(), courses, config, semester);
            if (state.getCourses().equals(updated) && semester.equals(config.getSemester())) return state;
            try { CourseDedupMigration.snapshot(context.getFilesDir(), state.getCourses()); }
            catch (java.io.IOException failure) { throw new IllegalStateException("Cannot back up existing courses", failure); }
            return replace(state, updated, null, SemesterSelection.dated(config, semester));
        }, failure -> {
            if (failure != null) { completed.accept(failure); return; }
            StoreBridge.load(context, (saved, readFailure) -> {
                if (readFailure == null) latest = saved;
                completed.accept(readFailure);
            });
        });
    }
    void themes() {
        new AlertDialog.Builder(dialogContext()).setTitle("显示模式").setSingleChoiceItems(new String[]{"深色","浅色","跟随系统"},theme.ordinal(),(d,i)->{selectTheme.invoke(ThemeMode.values()[i]);d.dismiss();}).setNegativeButton("取消",null).show();
    }
    Context dialogContext() { return new ContextThemeWrapper(getContext(),dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert); }
    void pickDate(LocalDate date,java.util.function.Consumer<LocalDate> save) {
        new SoftUi(getContext()).date(date,false,save);
    }
    void pickTime(LocalTime time,java.util.function.Consumer<LocalTime> save) {
        new SoftUi(getContext()).time(time,false,save);
    }
    String day(DayOfWeek d) {return "周"+"一二三四五六日".charAt(d.getValue()-1);}
    String time(Course c) { Hours h=c.getCustom();if(h==null&&c.getSlot()<data.getConfig().getPeriods().size())h=data.getConfig().getPeriods().get(c.getSlot());return h==null?"":h.getStart()+"–"+h.getEnd(); }
    Dialog page(String title,LinearLayout content,Runnable primary,String label) {
        Dialog dialog=new Dialog(dialogContext(),dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout root=new LinearLayout(getContext());root.setOrientation(1);root.setBackgroundColor(bg);
        LinearLayout toolbar=new LinearLayout(getContext());toolbar.setPadding(dp(8),dp(8),dp(16),dp(8));toolbar.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout back=new FrameLayout(getContext());Glyph arrow=new Glyph(getContext(),"back",ink);FrameLayout.LayoutParams ap=new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER);back.addView(arrow,ap);toolbar.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));back.setContentDescription("返回");back.setOnClickListener(v->dialog.dismiss());
        TextView name=text(title,21,ink,true);toolbar.addView(name,new LinearLayout.LayoutParams(0,-2,1));root.addView(toolbar);
        content.setBackground(ui.bubbleFill(surface,28));
        ScrollView scroll=new ScrollView(getContext());scroll.setFillViewport(true);scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        if(primary!=null){TextView button=text(label,16,Color.WHITE,true);button.setGravity(Gravity.CENTER);button.setBackground(ui.bubbleFill(0xFF426697,28));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(50));p.setMargins(dp(20),dp(12),dp(20),dp(20));root.addView(button,p);button.setOnClickListener(v->primary.run());}
        BubbleNav.attach(getContext(),"settings",root,destination->{navigate(destination);dialog.dismiss();});
        dialog.setContentView(root);Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,-1);w.setStatusBarColor(bg);w.setNavigationBarColor(bg);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);w.getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);}
        pages.add(dialog);dialog.setOnDismissListener(d->{pages.remove(dialog);refreshers.remove(dialog);});dialog.show();if(w!=null)w.setLayout(-1,-1);return dialog;
    }
    LinearLayout pageContent() {LinearLayout c=new LinearLayout(getContext());c.setOrientation(1);c.setPadding(dp(20),dp(8),dp(20),dp(28));return c;}
    void courseList() {
        LinearLayout c=pageContent();
        Runnable populate=()->{
            c.removeAllViews();
            row(c,"import","导入课表","",()->launchImport(),false);
            c.addView(button("添加课程",()->editCourse(null)));
            for(Course course:CourseDeduplicator.normalize(data.getCourses(),data.getConfig()))row(c,"course",course.getName(),day(course.getDay())+" · "+time(course)+"\n"+course.getFromWeek()+"–"+course.getToWeek()+" 周"+(course.getRoom().isEmpty()?"":" · "+course.getRoom()),()->editCourse(course),true);
            if(data.getCourses().isEmpty())c.addView(text("暂无课程",15,muted,false));
        };
        populate.run();Dialog dialog=page("课程管理",c,null,null);refreshers.put(dialog,populate);dialog.setOnDismissListener(d->{pages.remove(dialog);refreshers.remove(dialog);});
    }
    EditText field(LinearLayout c,String label,String value,int input) {
        TextView name=text(label,13,muted,false); name.setPadding(0,dp(14),0,dp(5));c.addView(name);
        EditText edit=new EditText(getContext());edit.setTextSize(16);edit.setTextColor(ink);edit.setHintTextColor(muted);edit.setPadding(dp(12),dp(10),dp(12),dp(10));edit.setBackground(shape(bg,18));edit.setInputType(input);edit.setText(value);edit.setMinHeight(dp(48));c.addView(edit,new LinearLayout.LayoutParams(-1,-2));return edit;
    }
    TextView button(String label,Runnable action) {TextView b=text(label,15,blue,true);b.setGravity(Gravity.CENTER);b.setMinHeight(dp(48));b.setBackground(ui.bubbleFill(tonal,28));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(12),0,dp(12));b.setLayoutParams(p);b.setOnClickListener(v->{SoftUi.feedback(v);action.run();});return b;}
    void editCourse(Course course) {
        LinearLayout c=pageContent();EditText name=field(c,"课程名称",course==null?"":course.getName(),1);EditText teacher=field(c,"教师",course==null?"":course.getTeacher(),1);EditText room=field(c,"教室",course==null?"":course.getRoom(),1);
        final int[] day={course==null?1:course.getDay().getValue()},slot={course==null?0:course.getSlot()};
        TextView dayButton=button("星期："+day(DayOfWeek.of(day[0])),()->{});dayButton.setOnClickListener(v->new AlertDialog.Builder(dialogContext()).setTitle("星期").setSingleChoiceItems(new String[]{"周一","周二","周三","周四","周五","周六","周日"},day[0]-1,(d,i)->{day[0]=i+1;dayButton.setText("星期："+day(DayOfWeek.of(day[0])));d.dismiss();}).show());c.addView(dayButton);
        String[] slots=new String[data.getConfig().getPeriods().size()];for(int i=0;i<slots.length;i++){Hours h=data.getConfig().getPeriods().get(i);slots[i]=(i*2+1)+"–"+(i*2+2)+" 节  "+h.getStart()+"–"+h.getEnd();}
        TextView slotButton=button(slots[Math.min(slot[0],slots.length-1)],()->{});slotButton.setOnClickListener(v->new AlertDialog.Builder(dialogContext()).setTitle("上课时段").setSingleChoiceItems(slots,slot[0],(d,i)->{slot[0]=i;slotButton.setText(slots[i]);d.dismiss();}).show());c.addView(slotButton);
        EditText from=field(c,"开始周",String.valueOf(course==null?1:course.getFromWeek()),2);EditText to=field(c,"结束周",String.valueOf(course==null?18:course.getToWeek()),2);
        CheckBox custom=new CheckBox(dialogContext());custom.setText("自定义上课时间");custom.setTextColor(ink);custom.setChecked(course!=null&&course.getCustom()!=null);c.addView(custom);
        Hours initial=course!=null&&course.getCustom()!=null?course.getCustom():data.getConfig().getPeriods().get(slot[0]);
        EditText start=field(c,"开始时间",initial.getStart().toString(),1);EditText end=field(c,"结束时间",initial.getEnd().toString(),1);
        final Dialog[] dlg={null};dlg[0]=page(course==null?"添加课程":"编辑课程",c,()->{
            try{String n=name.getText().toString().trim();int f=Integer.parseInt(from.getText().toString()),t=Integer.parseInt(to.getText().toString());if(n.isEmpty()||f<1||t<f||t>60)throw new IllegalArgumentException("请核对课程名称和周次（1–60 周）");
                Hours hours=null;if(custom.isChecked()){LocalTime s=LocalTime.parse(start.getText().toString()),e=LocalTime.parse(end.getText().toString());if(!e.isAfter(s))throw new IllegalArgumentException("结束时间须晚于开始时间");hours=new Hours(s,e);}
                Course next=new Course(course==null?UUID.randomUUID().toString():course.getId(),n,teacher.getText().toString().trim(),room.getText().toString().trim(),DayOfWeek.of(day[0]),slot[0],f,t,hours,false);
                mutate(s->{List<Course> list=new ArrayList<>(s.getCourses());if(course!=null)list.removeIf(q->q.getId().equals(course.getId()));list.add(next);return replace(s,list,null,null);});dlg[0].dismiss();
            }catch(Exception ex){error(ex.getMessage()==null?"时间格式为 HH:mm":ex.getMessage());}
        },"保存课程");
        if(course!=null)c.addView(button("删除课程",()->new AlertDialog.Builder(dialogContext()).setTitle("删除这门课程？").setMessage(course.getName()).setNegativeButton("取消",null).setPositiveButton("删除",(d,w)->{mutate(s->{List<Course>list=new ArrayList<>(s.getCourses());list.removeIf(q->q.getId().equals(course.getId()));return replace(s,list,null,null);});dlg[0].dismiss();}).show()));
    }
    void periods() {
        LinearLayout content = pageContent();
        Runnable populate = () -> populatePeriods(content);
        populate.run();
        Dialog dialog = page("节次时间", content, null, null);
        refreshers.put(dialog, populate);
    }

    private void populatePeriods(LinearLayout content) {
        content.removeAllViews();
        List<Hours> sections = SchoolTimetable.sectionNodes(getContext(), data);
        boolean individual = sections != null;
        List<Hours> saved = SchoolTimetable.savedNodes(getContext());
        String source;
        if (!individual) source = "合并时段 · 适用于未单独指定时间的课程";
        else if (sections.equals(saved)) source = "已保存的逐节时间";
        else if (saved != null) source = "已按海大作息校正旧节次";
        else if (SchoolTimetable.matchesHainanTimes(data)) source = "海大课表作息";
        else source = "每节 45 分钟 · 课间 10 分钟";
        TextView hint = text(source, 13, muted, true);
        hint.setPadding(dp(12), dp(12), dp(12), dp(4));
        content.addView(hint);
        content.addView(button("恢复海大作息", () -> confirmHainanPeriods(content)));
        List<Hours> rows = individual ? sections : data.getConfig().getPeriods();
        for (int i = 0; i < rows.size(); i++) {
            int index = i;
            Hours hours = rows.get(i);
            String title = individual ? "第 " + (i + 1) + " 节" : "第 " + (i * 2 + 1) + "–" + (i * 2 + 2) + " 节";
            String range = hours.getStart() + "–" + hours.getEnd();
            if (!individual) {
                List<Hours> split = SchoolTimetable.splitPeriod(hours);
                if (split.size() == 2) range = split.get(0).getStart() + "–" + split.get(0).getEnd()
                        + "  /  " + split.get(1).getStart() + "–" + split.get(1).getEnd();
            }
            row(content, "clock", title, range,
                    () -> editPeriod(content, index, title, hours, individual), i < rows.size() - 1);
        }
    }

    private void confirmHainanPeriods(LinearLayout content) {
        LinearLayout fields = pageContent();
        fields.addView(text("将第 1–10 节恢复为海大作息，第 1 节从 07:40 开始。使用默认节次的课程会跟随新作息；已导入课程的原始时间、待办和提醒设置不会改动。", 15, ink, false));
        TextView issue = text("", 13, dark ? 0xFFFFB4AB : 0xFF9F231B, false);
        issue.setPadding(0, dp(8), 0, 0);
        issue.setVisibility(View.GONE);
        issue.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        fields.addView(issue);
        AlertDialog dialog = new AlertDialog.Builder(dialogContext()).setTitle("恢复海大作息？").setView(fields)
                .setNegativeButton("取消", null).setPositiveButton("确认恢复", null).create();
        pages.add(dialog);
        dialog.setOnDismissListener(d -> pages.remove(dialog));
        ui.finishDialog(dialog);
        Button confirm = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        confirm.setOnClickListener(v -> {
            confirm.setEnabled(false);
            dialog.setCancelable(false);
            dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(false);
            savePeriod(content, dialog, confirm, message -> {
                issue.setText(message);
                issue.setVisibility(View.VISIBLE);
            }, SchoolTimetable.referenceNodes(), -1, true);
        });
    }

    private void editPeriod(LinearLayout content, int index, String title, Hours hours, boolean individual) {
        LinearLayout fields = pageContent();
        LocalTime[] values = {hours.getStart(), hours.getEnd()};
        List<Hours> initial = individual ? SchoolTimetable.sectionNodes(getContext(), data) : data.getConfig().getPeriods();
        int pairStart = index - index % 2;
        boolean linked = individual ? standardPair(initial, pairStart) : SchoolTimetable.splitPeriod(hours).size() == 2;
        int duration = individual ? SchoolTimetable.SECTION_MINUTES : SchoolTimetable.PERIOD_MINUTES;
        if (linked) fields.addView(text("每节 45 分钟，课间 10 分钟。调整一端会同步更新这一大节。", 13, muted, false));
        TextView start = button("开始时间  " + values[0], () -> {});
        TextView end = button("结束时间  " + values[1], () -> {});
        start.setOnClickListener(v -> pickTime(values[0], value -> {
            values[0] = value;
            start.setText("开始时间  " + value);
            if (linked) {
                values[1] = value.plusMinutes(duration);
                end.setText("结束时间  " + values[1]);
            }
        }));
        end.setOnClickListener(v -> pickTime(values[1], value -> {
            values[1] = value;
            end.setText("结束时间  " + value);
            if (linked) {
                values[0] = value.minusMinutes(duration);
                start.setText("开始时间  " + values[0]);
            }
        }));
        fields.addView(start);
        fields.addView(end);
        TextView issue = text("", 13, dark ? 0xFFFFB4AB : 0xFF9F231B, false);
        issue.setPadding(0, dp(8), 0, 0);
        issue.setVisibility(View.GONE);
        issue.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        fields.addView(issue);
        java.util.function.Consumer<String> showIssue = message -> {
            issue.setText(message);
            issue.setVisibility(View.VISIBLE);
        };
        AlertDialog dialog = new AlertDialog.Builder(dialogContext()).setTitle(title).setView(fields)
                .setNegativeButton("取消", null).setPositiveButton("保存", null).create();
        pages.add(dialog);
        dialog.setOnDismissListener(d -> pages.remove(dialog));
        ui.finishDialog(dialog);
        Button save = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        save.setOnClickListener(v -> {
            if (!values[1].isAfter(values[0])) {
                showIssue.accept("结束时间须晚于开始时间");
                return;
            }
            List<Hours> current = individual ? SchoolTimetable.sectionNodes(getContext(), data) : data.getConfig().getPeriods();
            if (current == null || index >= current.size()) {
                showIssue.accept("节次已更新，请重新打开编辑");
                return;
            }
            List<Hours> updated = new ArrayList<>(current);
            updated.set(index, new Hours(values[0], values[1]));
            if (linked && individual) {
                LocalTime largeStart = index == pairStart ? values[0]
                        : values[0].minusMinutes(SchoolTimetable.SECTION_MINUTES + SchoolTimetable.BREAK_MINUTES);
                List<Hours> split = SchoolTimetable.splitPeriod(new Hours(largeStart,
                        largeStart.plusMinutes(SchoolTimetable.PERIOD_MINUTES)));
                if (split.size() != 2 || !split.get(index - pairStart).equals(updated.get(index))) {
                    showIssue.accept("一大节的时间须在同一天内");
                    return;
                }
                updated.set(pairStart, split.get(0));
                updated.set(pairStart + 1, split.get(1));
            }
            for (int i = 1; i < updated.size(); i++) {
                if (updated.get(i).getStart().isBefore(updated.get(i - 1).getEnd())) {
                    showIssue.accept("这段时间与相邻节次重叠");
                    return;
                }
            }
            save.setEnabled(false);
            dialog.setCancelable(false);
            dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(false);
            savePeriod(content, dialog, save, showIssue, updated, index, individual);
        });
    }

    private boolean standardPair(List<Hours> sections, int first) {
        if (sections == null || first + 1 >= sections.size()) return false;
        Hours left = sections.get(first), right = sections.get(first + 1);
        return SchoolTimetable.splitPeriod(new Hours(left.getStart(), right.getEnd())).equals(sections.subList(first, first + 2));
    }

    private void savePeriod(LinearLayout content, AlertDialog dialog, Button save,
                            java.util.function.Consumer<String> showIssue, List<Hours> updated, int index,
                            boolean individual) {
        Context context = getContext();
        List<Hours> previous = individual ? SchoolTimetable.savedNodes(context) : null;
        if (individual && !SchoolTimetable.saveNodes(context, updated)) {
            SchoolTimetable.restoreNodes(context, previous);
            periodSaveFailed(dialog, save, showIssue);
            return;
        }
        StoreBridge.save(context, state -> {
            Config old = state.getConfig();
            List<Hours> pairs = new ArrayList<>(old.getPeriods());
            if (individual) {
                for (int i = 0; i < updated.size() / 2; i++) {
                    Hours pair = new Hours(updated.get(i * 2).getStart(), updated.get(i * 2 + 1).getEnd());
                    if (i < pairs.size()) pairs.set(i, pair);
                    else pairs.add(pair);
                }
            } else {
                pairs.set(index, updated.get(index));
            }
            return replace(state, null, null, new Config(old.getSemester(), pairs, old.getMorning(), old.getNoon(),
                    old.getClassNoon(), old.getEvening(), old.getAfterClass(), old.getClosing()));
        }, failure -> {
            if (failure != null) {
                if (individual) SchoolTimetable.restoreNodes(context, previous);
                if (dialog.isShowing()) periodSaveFailed(dialog, save, showIssue);
                return;
            }
            StoreBridge.load(context, (saved, loadFailure) -> {
                if (!dialog.isShowing()) return;
                if (loadFailure != null) {
                    periodSaveFailed(dialog, save, showIssue);
                    return;
                }
                data = saved;
                populatePeriods(content);
                dialog.dismiss();
            });
        });
    }

    private void periodSaveFailed(AlertDialog dialog, Button save, java.util.function.Consumer<String> showIssue) {
        dialog.setCancelable(true);
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(true);
        save.setEnabled(true);
        showIssue.accept("时间保存失败，请重试");
    }

    void reminders() {
        LinearLayout content = pageContent();
        ReminderOptions options = new ReminderOptions(getContext(), false);
        Runnable populate = () -> options.bind(data.getConfig(), edit -> { config(edit); return Unit.INSTANCE; });
        populate.run();
        content.addView(options);
        Dialog dialog = page("提醒时间", content, null, null);
        content.setBackgroundColor(bg);
        refreshers.put(dialog, populate);
    }
    void exams() {LinearLayout c=pageContent();Runnable populate=()->{c.removeAllViews();c.addView(button("添加考试",()->editExam(null)));for(Exam e:ExamCountdown.upcoming(data))row(c,"exam",e.getName(),e.getDate().toString(),()->editExam(e),true);};populate.run();Dialog d=page("考试倒计时",c,null,null);refreshers.put(d,populate);d.setOnDismissListener(v->{pages.remove(d);refreshers.remove(d);});}
    void editExam(Exam exam){LinearLayout c=pageContent();EditText name=field(c,"考试名称",exam==null?"":exam.getName(),1);LocalDate[] date={exam==null?LocalDate.now():exam.getDate()};TextView b=button(date[0].toString(),()->{});b.setOnClickListener(v->pickDate(date[0],d->{date[0]=d;b.setText(d.toString());}));c.addView(b);AlertDialog dialog=new AlertDialog.Builder(dialogContext()).setTitle(exam==null?"添加考试":"编辑考试").setView(c).setNegativeButton("取消",null).setPositiveButton("保存",null).create();dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(w->{String n=name.getText().toString().trim();if(n.isEmpty()){error("请填写考试名称");return;}mutate(s->{List<Exam>list=new ArrayList<>(s.getExams());if(exam!=null)list.removeIf(e->e.getId().equals(exam.getId()));list.add(new Exam(exam==null?UUID.randomUUID().toString():exam.getId(),n,date[0],false));return replace(s,null,list,null);});dialog.dismiss();}));dialog.show();if(exam!=null)c.addView(button("删除考试",()->new AlertDialog.Builder(dialogContext()).setTitle("删除这项考试？").setNegativeButton("取消",null).setPositiveButton("删除",(d,w)->{mutate(s->{List<Exam>list=new ArrayList<>(s.getExams());list.removeIf(e->e.getId().equals(exam.getId()));return replace(s,null,list,null);});dialog.dismiss();}).show()));}
    void section(String title){TextView t=text(title,13,muted,true);t.setPadding(dp(4),dp(25),0,dp(9));body.addView(t);}
    LinearLayout group(){LinearLayout l=new LinearLayout(getContext());l.setOrientation(1);ui.bubble(l,28);body.addView(l,new LinearLayout.LayoutParams(-1,-2));return l;}
    void row(LinearLayout parent,String icon,String title,String value,Runnable click,boolean divider){
        row(parent, icon, title, value, click, divider, null);
    }
    private void row(LinearLayout parent, String icon, String title, String value, Runnable click, boolean divider, Integer highlight) {
        LinearLayout r=new LinearLayout(getContext());r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(18),dp(15),dp(16),dp(15));r.setMinimumHeight(dp(62));
        r.addView(new Glyph(getContext(),icon,highlight == null ? blue : highlight),new LinearLayout.LayoutParams(dp(22),dp(22)));
        LinearLayout labels=new LinearLayout(getContext());labels.setOrientation(1);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(13),0,dp(8),0);r.addView(labels,lp);
        labels.addView(text(title,15,highlight == null ? ink : highlight,false));boolean longValue=value!=null&&value.length()>14;
        if(longValue){TextView s=text(value,12,muted,false);s.setPadding(0,dp(5),0,0);labels.addView(s);}else if(value!=null&&!value.isEmpty()){TextView s=text(value,13,muted,false);s.setMaxLines(1);r.addView(s);}
        Glyph chevron=new Glyph(getContext(),"chevron",muted);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(18),dp(18));cp.leftMargin=dp(6);r.addView(chevron,cp);r.setContentDescription(title+(value==null?"":"，"+value));r.setClickable(true);r.setFocusable(true);r.setBackground(new RippleDrawable(ColorStateList.valueOf(dark?0x22FFFFFF:0x11000000),null,shape(Color.WHITE,12)));r.setOnClickListener(v->{SoftUi.feedback(v);click.run();});parent.addView(r,new LinearLayout.LayoutParams(-1,-2));
        if(divider){View d=new View(getContext());d.setBackgroundColor(line);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(1));p.setMargins(dp(51),0,dp(16),0);parent.addView(d,p);}
    }
    TextView text(String s,float size,int color,boolean bold){TextView t=new TextView(getContext());t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setFontFeatureSettings("tnum");t.setIncludeFontPadding(false);RoundedFonts.apply(t,bold);return t;}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void error(String message){new AlertDialog.Builder(dialogContext()).setMessage(message).setPositiveButton("确定",null).show();}
    public static final class Glyph extends View {
        final Paint p=new Paint(3);final String kind;
        public Glyph(Context c,String k,int color){super(c);kind=k;p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/24f,getHeight()/24f);Path a=new Path();
            if(kind.equals("chevron")){a.moveTo(9,6);a.lineTo(15,12);a.lineTo(9,18);c.drawPath(a,p);}
            else if(kind.equals("back")){a.moveTo(14,5);a.lineTo(7,12);a.lineTo(14,19);c.drawPath(a,p);c.drawLine(7,12,21,12,p);}
            else if(kind.equals("clock")){c.drawCircle(12,12,9,p);c.drawLine(12,6,12,12,p);c.drawLine(12,12,16,14,p);}
            else if(kind.equals("calendar")){c.drawRoundRect(3,5,21,21,3,3,p);c.drawLine(7,3,7,7,p);c.drawLine(17,3,17,7,p);c.drawLine(3,10,21,10,p);}
            else if(kind.equals("import")){c.drawRoundRect(4,3,20,21,3,3,p);c.drawLine(12,7,12,16,p);a.moveTo(8,12);a.lineTo(12,16);a.lineTo(16,12);c.drawPath(a,p);}
            else if(kind.equals("course")){a.moveTo(12,5);a.cubicTo(8,2,4,3,3,4);a.lineTo(3,20);a.cubicTo(6,18,9,18,12,20);a.cubicTo(15,18,18,18,21,20);a.lineTo(21,4);a.cubicTo(18,2,15,3,12,5);a.lineTo(12,20);c.drawPath(a,p);}
            else if(kind.equals("bell")){a.moveTo(5,17);a.lineTo(7,14);a.lineTo(7,9);a.cubicTo(7,2,17,2,17,9);a.lineTo(17,14);a.lineTo(19,17);a.close();c.drawPath(a,p);c.drawArc(9,17,15,22,10,160,false,p);}
            else if(kind.equals("battery")){c.drawRoundRect(2,6,20,18,2,2,p);c.drawLine(22,10,22,14,p);a.moveTo(12,8);a.lineTo(8,13);a.lineTo(13,13);a.lineTo(10,16);c.drawPath(a,p);}
            else if(kind.equals("sound")){a.moveTo(4,9);a.lineTo(8,9);a.lineTo(13,5);a.lineTo(13,19);a.lineTo(8,15);a.lineTo(4,15);a.close();c.drawPath(a,p);c.drawArc(11,6,21,18,-60,120,false,p);}
            else if(kind.equals("trash")){
                c.drawLine(4,6,20,6,p);
                a.moveTo(9,6);a.lineTo(9,3);a.lineTo(15,3);a.lineTo(15,6);
                a.moveTo(6,6);a.lineTo(7,21);a.lineTo(17,21);a.lineTo(18,6);
                c.drawPath(a,p);c.drawLine(10,10,10,17,p);c.drawLine(14,10,14,17,p);
            }
            else if(kind.equals("theme")){c.drawCircle(12,12,9,p);p.setStyle(Paint.Style.FILL);c.drawArc(3,3,21,21,90,180,true,p);p.setStyle(Paint.Style.STROKE);}
            else if(kind.equals("check")){c.drawCircle(12,12,9,p);a.moveTo(7,12);a.lineTo(10,15);a.lineTo(17,8);c.drawPath(a,p);}
            else if(kind.equals("exam")){c.drawRoundRect(5,4,19,21,2,2,p);c.drawLine(9,3,15,3,p);c.drawLine(9,10,15,10,p);c.drawLine(9,15,13,15,p);}
            else {c.drawCircle(12,12,8,p);c.drawCircle(12,12,3,p);for(int i=0;i<8;i++){c.save();c.rotate(i*45,12,12);c.drawLine(12,1,12,4,p);c.restore();}}
            c.restore();}
    }
}
