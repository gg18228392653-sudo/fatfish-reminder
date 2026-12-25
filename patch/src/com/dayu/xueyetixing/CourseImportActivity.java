package com.dayu.xueyetixing;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.net.*;
import android.net.http.SslError;
import android.os.*;
import android.text.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

public final class CourseImportActivity extends Activity {
    LinearLayout root,bar,content,outer;
    boolean onboarding;
    String importedWeekSummary="", exportTimeNote="";
    int importedWeekCount,singleImportedWeek;
    boolean isOnboarding(){return onboarding;}
    TextView heading;
    WebView web;
    HainanExport hainanExport;
    ProgressBar progress;
    int bg,surface,ink,muted,blue,tonal;
    SoftUi ui;
    boolean dark,previewBusy,saving,committed;
    StudyState importState;
    CourseImportParser.Result pending;
    ArrayList<JSONObject> schools=new ArrayList<>();

    String stage="home",lastUrl="";
    LocalDate chosenSemester;
    boolean semesterChosen;
    final int PICK_FILE=9042;
    EditText pasteInput;
    int requestGeneration;
    String previewSource;
    boolean previewFromWeb;
    static final String HAINAN_HOST = "jxgl.hainanu.edu.cn";
    static final String HAINAN_TIMETABLE = "https://jxgl.hainanu.edu.cn/jsxsd/xskb/xskb_list.do";
    final SchoolWebPolicy webPolicy=new SchoolWebPolicy();
    boolean httpPrompted,httpPromptOpen,webPageReady,webFailed;
    TextView webDomain,webState;
    String selectedSchool="";

    @Override public void onCreate(Bundle bundle){super.onCreate(bundle);onboarding=getIntent().getBooleanExtra("onboarding",false)||(bundle!=null&&bundle.getBoolean("onboarding",false));ThemeDefaults.install(this);ui=new SoftUi(this);dark=ui.dark;
        bg=ui.bg;surface=ui.surface;ink=ui.ink;muted=ui.muted;blue=ui.primary;tonal=ui.tonal;setTheme(dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        outer=new LinearLayout(this);outer.setOrientation(1);outer.setBackgroundColor(bg);root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(bg);outer.addView(root,new LinearLayout.LayoutParams(-1,0,1));setContentView(outer);frame("正在读取课表");loadState(bundle);}
    void loadState(Bundle bundle){StoreBridge.load(this,(state,failure)->{if(isFinishing()||isDestroyed())return;if(failure!=null){frame("课表读取失败");button(scrollContent(),"重新读取",()->loadState(bundle),true);error("课表数据读取失败，请重试");return;}importState=state;onboarding=onboarding||!state.getReady();SettingsPanel.latest=state;chosenSemester=SemesterSelection.preferred(this,state.getConfig().getSemester());semesterChosen=SemesterSelection.explicit(this)!=null;if(bundle!=null&&bundle.getString("semester")!=null){try{chosenSemester=SemesterSelection.preferred(this,LocalDate.parse(bundle.getString("semester")));semesterChosen=semesterChosen||bundle.getBoolean("semester_chosen",false);}catch(RuntimeException ignored){}}home();if(bundle!=null){if(bundle.getBoolean("committed")){importedWeekSummary=bundle.getString("week_summary","");exportTimeNote=bundle.getString("export_time_note","");importedWeekCount=bundle.getInt("week_count",0);singleImportedWeek=bundle.getInt("single_week",0);committed=true;showImportSuccess();}else restore(bundle);}});}
    void frame(String title){if(web!=null&&web.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)web.getParent()).removeView(web);root.removeAllViews();bar=new LinearLayout(this);bar.setPadding(dp(8),dp(8),dp(20),dp(8));bar.setGravity(Gravity.CENTER_VERTICAL);FrameLayout back=new FrameLayout(this);back.setContentDescription("返回");SettingsPanel.Glyph arrow=new SettingsPanel.Glyph(this,"back",ink);back.addView(arrow,new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));bar.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));back.setOnClickListener(v->onBackPressed());heading=text(title,21,ink,true);bar.addView(heading,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar);}
    LinearLayout scrollContent(){ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(20),dp(15),dp(20),dp(28));scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));return content;}
    void home(){endWebSession();stage="home";frame("课表导入");LinearLayout c=scrollContent();
        LinearLayout welcome=new LinearLayout(this);welcome.setGravity(Gravity.CENTER_VERTICAL);welcome.setPadding(0,dp(4),0,dp(24));
        TextView title=text("选择导入方式",26,ink,true);title.setPadding(0,0,dp(12),0);welcome.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        welcome.addView(new BrandArt(this,false),new LinearLayout.LayoutParams(dp(106),dp(100)));c.addView(welcome);
        option(c,"import","从教务网页导入","选择学校，登录后识别课表",()->schoolPage());
        option(c,"course","导入课表文件","教务表 .xls、WakeUp、JSON、CSV",()->selectFile());
        option(c,"calendar","粘贴课表内容","WakeUp 导出文本、JSON、CSV",()->pastePage());
    }
    void option(LinearLayout parent,String icon,String title,String subtitle,Runnable action){LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(18),dp(20),dp(16),dp(20));card.setBackground(ripple(surface,24));card.setElevation(dp(4));card.setMinimumHeight(dp(88));card.addView(new SettingsPanel.Glyph(this,icon,blue),new LinearLayout.LayoutParams(dp(26),dp(26)));LinearLayout labels=new LinearLayout(this);labels.setOrientation(1);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(16),0,dp(10),0);card.addView(labels,lp);labels.addView(text(title,17,ink,true));TextView sub=text(subtitle,13,muted,false);sub.setPadding(0,dp(8),0,0);labels.addView(sub);card.addView(new SettingsPanel.Glyph(this,"chevron",muted),new LinearLayout.LayoutParams(dp(20),dp(20)));card.setClickable(true);card.setFocusable(true);card.setOnClickListener(v->action.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);parent.addView(card,p);}
    void selectFile(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(i,PICK_FILE);}catch(Exception ex){error("无法打开文件选择器");}}
    @Override protected void onActivityResult(int request,int result,Intent i){super.onActivityResult(request,result,i);if(request==PICK_FILE&&result==RESULT_OK&&i!=null&&i.getData()!=null){Uri uri=i.getData();new Thread(()->{try(InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] bytes=new byte[8192];int n,total=0;while((n=in.read(bytes))!=-1){total+=n;if(total>2097152)throw new IOException("课表文件超过 2 MB");out.write(bytes,0,n);}String value=CourseImportFile.read(out.toByteArray());runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())parse(value);});}catch(Exception e){runOnUiThread(()->error(e.getMessage()==null?"文件读取失败":e.getMessage()));}},"course-file").start();}}
    void pastePage(){stage="paste";frame("粘贴课表");LinearLayout c=scrollContent();EditText input=field(c,"课表内容","",android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);pasteInput=input;input.setMinLines(11);input.setGravity(Gravity.TOP);input.setHint("粘贴 WakeUp 导出文本、JSON 或 CSV");button(c,"从剪贴板粘贴",()->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cm!=null&&cm.hasPrimaryClip()&&cm.getPrimaryClip()!=null){CharSequence value=cm.getPrimaryClip().getItemAt(0).coerceToText(this);if(value!=null)input.setText(value);}} ,false);button(c,"识别课表",()->parse(input.getText().toString()),true);}
    void parse(String text){previewFromWeb=stage.equals("web")||(stage.equals("times")&&previewFromWeb); final boolean webImport=previewFromWeb;if(importState==null||previewBusy||saving||committed||isFinishing()||isDestroyed())return;previewBusy=true;final int generation=++requestGeneration;new Thread(()->{try{CourseImportParser.Result parsed=CourseImportParser.parse(text,importState.getConfig()); CourseImportParser.Result result=webImport?onePerTimeslot(parsed):parsed;runOnUiThread(()->{previewBusy=false;if(isFinishing()||isDestroyed()||generation!=requestGeneration)return;previewSource=text;pending=result;if(!semesterChosen)chosenSemester=SemesterSelection.preferred(this,CourseImportParser.suggestSemester(result,importState.getConfig(),hasRealCourses(),LocalDate.now()));preview();});}catch(CourseImportParser.MissingTimesException missing){runOnUiThread(()->{previewBusy=false;if(isFinishing()||isDestroyed()||generation!=requestGeneration)return;previewSource=text;missingTimes(text,missing.missing);});}catch(Exception ex){runOnUiThread(()->{previewBusy=false;if(isFinishing()||isDestroyed()||generation!=requestGeneration)return;error(ex.getMessage()==null?"未识别到课程，请核对文件或网页内容":ex.getMessage());});}},"course-parse").start();}
    void missingTimes(String source,List<CourseImportParser.MissingTime> missing){
        stage="times";frame("补齐上课时间");LinearLayout c=scrollContent();TextView title=text("缺少逐节准确时间",22,ink,true);title.setPadding(0,0,0,dp(8));c.addView(title);TextView explanation=text("课表课程已识别，但来源没有提供这些节次的完整起止时间。相同节次的课程共用一组时间，补齐后即可核对并导入。",14,muted,false);explanation.setLineSpacing(dp(3),1);explanation.setPadding(0,0,0,dp(18));c.addView(explanation);
        LinkedHashMap<String,List<CourseImportParser.MissingTime>> groups=new LinkedHashMap<>();for(CourseImportParser.MissingTime item:missing){List<CourseImportParser.MissingTime> items=groups.get(item.key);if(items==null){items=new ArrayList<>();groups.put(item.key,items);}items.add(item);}
        Map<String,Hours> values=new LinkedHashMap<>();
        for(Map.Entry<String,List<CourseImportParser.MissingTime>> group:groups.entrySet()){
            List<CourseImportParser.MissingTime> items=group.getValue();CourseImportParser.MissingTime first=items.get(0);LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(18),dp(18),dp(18),dp(18));ui.surface(card,24);TextView label=text(first.startNode==first.endNode?"第 "+first.startNode+" 节":"第 "+first.startNode+"–"+first.endNode+" 节",18,ink,true);card.addView(label);LinkedHashSet<String> names=new LinkedHashSet<>();for(CourseImportParser.MissingTime item:items)names.add(item.courseName);TextView namesText=text(android.text.TextUtils.join("、",names),14,muted,false);namesText.setPadding(0,dp(8),0,dp(12));card.addView(namesText);
            final LocalTime[] selected={null,null};String key=group.getKey();TextView start=ui.button("选择开始时间",()->{},false),end=ui.button("选择结束时间",()->{},false);start.setOnClickListener(v->ui.time(selected[0],false,t->{selected[0]=t;start.setText("开始  "+t);if(selected[1]!=null)values.put(key,new Hours(t,selected[1]));}));end.setOnClickListener(v->ui.time(selected[1],false,t->{selected[1]=t;end.setText("结束  "+t);if(selected[0]!=null)values.put(key,new Hours(selected[0],t));}));card.addView(start,new LinearLayout.LayoutParams(-1,-2));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2);ep.topMargin=dp(8);card.addView(end,ep);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(14);c.addView(card,p);
        }
        button(c,"继续核对课表",()->{for(String key:groups.keySet()){Hours h=values.get(key);if(h==null){error("请选择第 "+key+" 节的开始和结束时间");return;}if(!h.getEnd().isAfter(h.getStart())){error("结束时间须晚于开始时间");return;}}try{parse(CourseImportParser.supplyTimes(source,values));}catch(Exception ex){error(ex.getMessage()==null?"上课时间保存失败":ex.getMessage());}},true);
    }
    boolean hasRealCourses(){for(Course course:importState.getCourses())if(!course.getSample())return true;return false;}
    void openImportedWeek(){Intent next=new Intent(Intent.ACTION_VIEW,Uri.parse("xueye://open/week"));next.setClassName(this,"com.dayu.xueyetixing.MainActivity");next.putExtra("route","week");next.putExtra("import_week",CourseImportParser.visibleWeek(importState.getCourses(),importState.getConfig(),LocalDate.now()));next.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(next);finish();}
    void nextWizardStep(){Intent next=new Intent(Intent.ACTION_VIEW,Uri.parse("xueye://open/wizard"));next.setClassName(this,"com.dayu.xueyetixing.MainActivity");next.putExtra("route","wizard");next.putExtra("wizard_step",2);next.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(next);finish();}
    String groupWeeks(List<Course> group){BitSet weeks=new BitSet(61);for(Course course:group)weeks.set(course.getFromWeek(),course.getToWeek()+1);StringBuilder out=new StringBuilder();for(int from=weeks.nextSetBit(1);from>=0;){int to=weeks.nextClearBit(from)-1;if(out.length()>0)out.append("、");out.append(from);if(to>from)out.append("–").append(to);from=weeks.nextSetBit(to+1);}return out.toString();}
    private CourseImportParser.Result onePerTimeslot(CourseImportParser.Result parsed) {
        List<Course> selected = CourseConflicts.resolve(parsed.courses, importState.getConfig());
        List<String> warnings = new ArrayList<>(parsed.warnings);
        int rawMeetings = 0, keptMeetings = 0;
        for (Course course : parsed.courses) rawMeetings += course.getToWeek() - course.getFromWeek() + 1;
        for (Course course : selected) keptMeetings += course.getToWeek() - course.getFromWeek() + 1;
        if (rawMeetings > keptMeetings) warnings.add(0, "已合并重复或重叠的排课，每个时段只保留一节。请核对下课时间。");
        return new CourseImportParser.Result(selected, warnings, parsed.semester);
    }
    void collectImportedWeeks(){BitSet weeks=new BitSet();for(Course course:pending.courses)weeks.set(Math.max(1,course.getFromWeek()),course.getToWeek()+1);importedWeekCount=weeks.cardinality();singleImportedWeek=importedWeekCount==1?weeks.nextSetBit(1):0;StringBuilder label=new StringBuilder();for(int start=weeks.nextSetBit(1);start>=0;){int end=weeks.nextClearBit(start)-1;if(label.length()>0)label.append("、");label.append(start);if(end>start)label.append("–").append(end);start=weeks.nextSetBit(end+1);}importedWeekSummary="覆盖第 "+label+" 周 · 共 "+importedWeekCount+" 周";}
    void preview(){collectImportedWeeks();stage="preview";frame("核对课表");LinearLayout c=scrollContent();List<List<Course>> groups=CourseDeduplicator.groupedCourses(pending.courses,importState.getConfig());TextView count=text("识别到 "+groups.size()+" 项课程安排",24,ink,true);count.setPadding(0,0,0,dp(10));c.addView(count);TextView coverage=text(importedWeekSummary,15,blue,true);coverage.setPadding(0,0,0,dp(18));c.addView(coverage);if(importedWeekCount==1){TextView warning=text("当前仅识别到第 "+singleImportedWeek+" 周，其他周未导入",14,dark?0xFFFFC977:0xFF825015,false);warning.setPadding(dp(14),dp(14),dp(14),dp(14));warning.setBackground(shape(dark?0xFF352A1B:0xFFFFF2DA,24));c.addView(warning);}
        TextView semester=text("学期开始  "+chosenSemester,15,blue,true);semester.setMinHeight(dp(48));semester.setGravity(Gravity.CENTER_VERTICAL);c.addView(semester);semester.setOnClickListener(v->new DatePickerDialog(this,(d,y,m,day)->{chosenSemester=LocalDate.of(y,m+1,day);semesterChosen=true;SemesterSelection.remember(this,chosenSemester);semester.setText("学期开始  "+chosenSemester);},chosenSemester.getYear(),chosenSemester.getMonthValue()-1,chosenSemester.getDayOfMonth()).show());
        CheckBox confirm=new CheckBox(this);confirm.setText(importedWeekCount==1?"确认仅导入第 "+singleImportedWeek+" 周，并已核对学期开始日期、课程和时间":"已核对学期开始日期、课程、周次和上课时间");confirm.setTextColor(ink);confirm.setMinHeight(dp(52));
        if(!pending.warnings.isEmpty()){TextView warnings=text(android.text.TextUtils.join("\n",pending.warnings),14,dark?0xFFFFC977:0xFF825015,false);warnings.setPadding(dp(14),dp(14),dp(14),dp(14));warnings.setBackground(shape(dark?0xFF352A1B:0xFFFFF2DA,24));c.addView(warnings);}
        for(List<Course> group:groups){Course course=group.get(0);LinearLayout row=new LinearLayout(this);row.setOrientation(1);row.setPadding(dp(16),dp(15),dp(16),dp(15));row.setBackground(ui.bubbleFill(surface,24));TextView name=text(course.getName(),16,ink,true);row.addView(name);Hours h=course.getCustom();if(h==null&&course.getSlot()>=0&&course.getSlot()<importState.getConfig().getPeriods().size())h=importState.getConfig().getPeriods().get(course.getSlot());String times=h==null?"时间待核对":h.getStart()+"–"+h.getEnd();String weeks=groupWeeks(group);String detail="周"+"一二三四五六日".charAt(course.getDay().getValue()-1)+" · "+times+" · 第 "+weeks+" 周";if(!course.getRoom().isEmpty())detail+="\n地点："+course.getRoom();if(!course.getTeacher().isEmpty())detail+="\n教师："+course.getTeacher();else detail+="\n教师待核对";TextView details=text(detail,13,muted,false);details.setPadding(0,dp(7),0,0);row.addView(details);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);c.addView(row,p);}
        CheckBox replaceImported = new CheckBox(this);
        replaceImported.setText("替换该学期之前导入的课程（保留手动添加）");
        replaceImported.setTextColor(ink);
        boolean hainanFull = false;
        if (previewFromWeb) try { hainanFull = "hainanu-semester-grid".equals(new JSONObject(previewSource).optString("source")); }
        catch (JSONException ignored) {}
        if (importedWeekCount > 1 && (!previewFromWeb || hainanFull)) {
            c.addView(replaceImported);
        }
        c.addView(confirm);button(c,"确认导入",()->{if(!confirm.isChecked()){error("请先核对课表并勾选确认");return;}if(saving||committed)return;SemesterSelection.remember(this,chosenSemester);semesterChosen=true;saving=true;heading.setText("正在保存课表");
            SettingsPanel.importCourses(this,pending.courses,chosenSemester,replaceImported.isChecked(),failure->{saving=false;if(isFinishing()||isDestroyed())return;if(failure!=null){heading.setText("核对课表");error("保存或读取课表失败，请重试");return;}importState=SettingsPanel.latest;committed=true;showImportSuccess();});},true);}
    void showImportSuccess(){
        LinearLayout result=new LinearLayout(this);result.setOrientation(1);result.setGravity(Gravity.CENTER_HORIZONTAL);result.setPadding(dp(24),dp(8),dp(24),dp(12));
        result.addView(new BrandArt(this,false),new LinearLayout.LayoutParams(dp(144),dp(136)));
        TextView summary=text("课表已保存，现有 "+CourseDeduplicator.uniqueCourseCount(importState.getCourses(),importState.getConfig())+" 项课程安排。"+(importedWeekSummary.isEmpty()?"":"\n"+importedWeekSummary)+(importedWeekCount==1?"\n当前仅识别到第 "+singleImportedWeek+" 周，其他周未导入":""),15,muted,false);summary.setGravity(Gravity.CENTER);summary.setPadding(0,dp(18),0,dp(4));result.addView(summary,new LinearLayout.LayoutParams(-1,-2));
        if(!exportTimeNote.isEmpty()){
            TextView note=text(exportTimeNote,13,muted,false);
            note.setPadding(0,dp(10),0,0);
            result.addView(note);
        }
        new AlertDialog.Builder(this).setTitle("导入完成").setView(result).setPositiveButton(onboarding?"下一步":"查看课表",(d,w)->{if(onboarding)nextWizardStep();else openImportedWeek();}).setCancelable(false).show();
    }
    void schoolPage(){stage="school";frame("选择学校");LinearLayout c=scrollContent();EditText search=field(c,"搜索学校","",1);search.setHint("输入学校名称");LinearLayout results=new LinearLayout(this);results.setOrientation(1);c.addView(results);if(schools.isEmpty())try(InputStream in=getAssets().open("course-import-schools.json")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);JSONArray list=new JSONArray(out.toString("UTF-8"));for(int i=0;i<list.length();i++)schools.add(list.getJSONObject(i));}catch(Exception ignored){}
        Runnable update=()->{results.removeAllViews();String key=search.getText().toString().trim();int count=0;for(JSONObject school:schools){String name=school.optString("name");if(!key.isEmpty()&&name.toLowerCase(Locale.ROOT).contains(key.toLowerCase(Locale.ROOT))){String url=school.optString("url");if(!validUrl(url))continue;option(results,"calendar",name,SchoolWebPolicy.site(url),()->openSchool(name,url));if(++count>=20)break;}}if(key.isEmpty()){TextView label=text("输入学校名称查找教务入口",14,muted,false);label.setPadding(0,dp(20),0,dp(20));results.addView(label);}else if(count==0)results.addView(text("未找到教务入口",14,muted,false));button(results,"输入教务网址",()->urlPage(),false);};search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){update.run();}public void afterTextChanged(Editable e){}});update.run();}
    String host(String url){return SchoolWebPolicy.host(url);}
    boolean validUrl(String url){return SchoolWebPolicy.validUrl(url);}
    void urlPage(){stage="url";frame("教务网址");LinearLayout c=scrollContent();EditText url=field(c,"教务系统网址",getSharedPreferences("course_import",0).getString("last_url",""),android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);url.setHint("https://");button(c,"打开教务系统",()->{String value=url.getText().toString().trim();if(!value.contains("://"))value="https://"+value;if(!validUrl(value)){error("请输入有效的 HTTP 或 HTTPS 教务网址");return;}openSchool("",value);},true);}
    void openSchool(String name,String url){
        if(!validUrl(url)){error("教务网址无效");return;}
        endWebSession();webPolicy.select(url);selectedSchool=name;lastUrl=url;
        browser(url);
    }
    void endWebSession(){
        disconnectHainanExport();
        webPolicy.clear();httpPrompted=false;httpPromptOpen=false;
        webPageReady=false;webFailed=false;selectedSchool="";
        if(web!=null){if(web.getParent() instanceof ViewGroup)((ViewGroup)web.getParent()).removeView(web);web.stopLoading();web.destroy();web=null;}
    }
    void disconnectHainanExport(){
        if(hainanExport!=null){hainanExport.close();hainanExport=null;}
    }
    void connectHainanExport(WebView current,String address){
        if(!HainanExport.supports(address)||!address.equals(current.getUrl()))return;
        if(hainanExport==null)hainanExport=new HainanExport(this,current);
        hainanExport.connect();
    }
    void saveHainanExport(CourseImportParser.Result parsed,LocalDate semester,String term){
        if(saving||committed||hainanExport==null)return;
        pending=onePerTimeslot(parsed);
        collectImportedWeeks();
        saving=true;
        webStatus("正在保存海大课表…",false);
        SettingsPanel.importHainanExport(this,pending.courses,semester,term,failure->{
            saving=false;
            if(isFinishing()||isDestroyed())return;
            if(failure!=null){
                if(hainanExport!=null)hainanExport.fail("课表保存失败，请检查 App 的学期开始日期后重新导出");
                else error("课表保存失败，请返回海大教务页重新导出");
                return;
            }
            importState=SettingsPanel.latest;
            chosenSemester=semester;
            if(!parsed.warnings.isEmpty())exportTimeNote="原表有部分节次只给出合计时间，已按原表时段导入。";
            committed=true;
            disconnectHainanExport();
            webStatus("海大课表已导入",false);
            showImportSuccess();
        });
    }
    boolean platformAllowsHttp(String url){return android.security.NetworkSecurityPolicy.getInstance().isCleartextTrafficPermitted(host(url));}
    void webStatus(String message,boolean failed){
        webFailed=failed;if(failed)webPageReady=false;
        if(webState!=null)webState.setText(message);
        if(failed&&progress!=null)progress.setVisibility(View.GONE);
    }
    void updateDomain(String url){if(webDomain!=null)webDomain.setText((SchoolWebPolicy.isHttp(url)?"HTTP · ":"HTTPS · ")+SchoolWebPolicy.site(url));}
    void confirmHttp(String url){
        if(!webPolicy.canConfirmHttp(url)){webStatus("已阻止其他站点的 HTTP 跳转，请返回选择对应学校或输入该站点网址",true);return;}
        if(!platformAllowsHttp(url)){webStatus("该站点的 HTTP 入口尚未开放，请使用 HTTPS 地址或文件、粘贴导入",true);return;}
        if(httpPromptOpen)return;
        if(httpPrompted){webStatus("本次未允许 HTTP，请返回后重新选择学校",true);return;}
        httpPrompted=true;httpPromptOpen=true;
        String site=SchoolWebPolicy.site(url);String name=selectedSchool.isEmpty()?site:selectedSchool+"（"+site+"）";
        new AlertDialog.Builder(this).setTitle("继续访问 HTTP 教务站点？")
            .setMessage(name+" 未加密，账号和课表可能被窃听或篡改。仅在本次导入中允许此站点。")
            .setNegativeButton("取消",(d,w)->{httpPromptOpen=false;webStatus("已取消 HTTP 访问，可返回选择其他导入方式",true);})
            .setPositiveButton("本次继续",(d,w)->{httpPromptOpen=false;if(web!=null&&webPolicy.confirmHttp(url)){webFailed=false;web.loadUrl(url);}})
            .setOnCancelListener(d->{httpPromptOpen=false;webStatus("已取消 HTTP 访问，可返回选择其他导入方式",true);}).show();
    }
    boolean handleNavigation(String next,boolean mainFrame,String method){
        if(webPolicy.allows(next))return false;
        if(!mainFrame)return true;
        if(!validUrl(next)){webStatus("已阻止无效或不支持的网页地址",true);return true;}
        if(!"GET".equalsIgnoreCase(method)){webStatus("已阻止未确认的 HTTP 提交，请返回并先打开该站点的教务入口",true);return true;}
        if(webPolicy.canConfirmHttp(next)){
            String secure=webPolicy.httpsUpgradeOnce(next);
            if(!secure.isEmpty()){
                final WebView current=web;webStatus("正在连接 HTTPS 教务入口…",false);web.post(()->{if(web==current&&stage.equals("web"))web.loadUrl(secure);});
            }else confirmHttp(next);
        }else webStatus("已阻止其他站点的 HTTP 跳转，请返回选择对应学校或输入该站点网址",true);
        return true;
    }
    WebResourceResponse blockedRequest(){return new WebResourceResponse("text/plain","UTF-8",403,"Blocked",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
    private String hainanScript() throws IOException {
        try (InputStream input = getAssets().open("hainanu-timetable.js"); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            for (int n; (n = input.read(buffer)) != -1;) output.write(buffer, 0, n);
            return output.toString("UTF-8").replace("\ufeff", "");
        }
    }

    void browser(String url){
        boolean retained=web!=null&&url==null;if(!retained&&url==null){home();return;}
        stage="web";if(url!=null)lastUrl=url;frame("教务系统");
        webDomain=text("",12,muted,false);webDomain.setPadding(dp(20),0,dp(20),dp(10));updateDomain(retained?web.getUrl():url);root.addView(webDomain);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setProgressTintList(ColorStateList.valueOf(blue));root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
        if(!retained){disconnectHainanExport();if(web!=null){web.stopLoading();web.destroy();}web=new WebView(this);webPageReady=false;webFailed=false;}
        final WebView sessionWeb=web;
        WebSettings settings=web.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);settings.setSupportMultipleWindows(false);settings.setBuiltInZoomControls(true);settings.setDisplayZoomControls(false);settings.setLoadWithOverviewMode(true);settings.setUseWideViewPort(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebChromeClient(new WebChromeClient(){public void onProgressChanged(WebView v,int p){if(v!=web)return;progress.setProgress(p);progress.setVisibility(p==100||webFailed?View.GONE:View.VISIBLE);}});
        final boolean hainan = HAINAN_HOST.equals(host(retained ? web.getUrl() : url))
                || HAINAN_HOST.equals(host(lastUrl));
        final TextView[] timetableLink = {null};
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return v!=web||handleNavigation(r.getUrl().toString(),r.isForMainFrame(),r.getMethod());}
            @Override public boolean shouldOverrideUrlLoading(WebView v,String next){return v!=web||handleNavigation(next,true,"GET");}
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
                String next=r.getUrl().toString();
                if(!webPolicy.allows(next)){
                    if(r.isForMainFrame())runOnUiThread(()->{if(v==web&&stage.equals("web"))handleNavigation(next,true,r.getMethod());});
                    return blockedRequest();
                }
                return null;
            }
            @Override public void onPageStarted(WebView v,String address,android.graphics.Bitmap icon){
                if(v!=web)return;disconnectHainanExport();webPageReady=false;
                if(!webPolicy.allows(address)){v.stopLoading();handleNavigation(address,true,"GET");return;}
                webFailed=false;updateDomain(address);webStatus("网页加载中…",false);
            }
            @Override public void onPageFinished(WebView v,String address){
                if(v!=web||webFailed||!webPolicy.allows(address))return;
                webPageReady=true;lastUrl=address;updateDomain(address);
                if (timetableLink[0] != null) timetableLink[0].setVisibility(address.contains("/framework/xsMain") ? View.VISIBLE : View.GONE);
                if(hainanExport==null || !hainanExport.busy())
                    webStatus(hainan ? HainanExport.HINT : "登录后将周次切换为“全部”，再识别当前课表",false);
                connectHainanExport(v,address);
            }
            @Override public void onReceivedSslError(WebView v,SslErrorHandler handler,SslError e){handler.cancel();if(v!=web)return;disconnectHainanExport();v.stopLoading();webStatus("教务网站证书验证失败，连接已停止",true);}
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){
                if(v!=web||!r.isForMainFrame())return;
                if(e.getErrorCode()==ERROR_UNSUPPORTED_SCHEME&&!validUrl(r.getUrl().toString()))return;
                webStatus(SchoolWebPolicy.isHttp(r.getUrl().toString())&&!platformAllowsHttp(r.getUrl().toString())?"该站点的 HTTP 入口尚未开放，请使用 HTTPS 地址或文件、粘贴导入":"网页加载失败，请核对网址或网络连接",true);
            }
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse response){if(v==web&&r.isForMainFrame())webStatus("教务网页返回错误（"+response.getStatusCode()+"），请稍后重试",true);}
        });
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));LinearLayout bottom=new LinearLayout(this);bottom.setOrientation(1);bottom.setPadding(dp(20),dp(10),dp(20),dp(18));
        webState=text(webFailed?"网页加载失败，请返回后重试":"登录后将周次切换为“全部”，再识别当前课表",13,muted,false);webState.setPadding(0,0,0,dp(8));webState.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);bottom.addView(webState);
        if (hainan) {
            timetableLink[0] = button(bottom, "打开海大学期课表", () -> {
                if (sessionWeb == web && HAINAN_HOST.equals(host(web.getUrl()))) web.loadUrl(HAINAN_TIMETABLE);
            }, false);
            timetableLink[0].setVisibility(retained && web.getUrl() != null && web.getUrl().contains("/framework/xsMain") ? View.VISIBLE : View.GONE);
        }
        button(bottom,hainan ? "识别海大全学期课表" : "识别当前课表",()->{
            if(hainanExport!=null&&hainanExport.busy())return;
            if(web==null||!webPageReady||webFailed||!webPolicy.allows(web.getUrl())){error("当前网页尚未加载完成，请打开完整课表后重试");return;}
            String address=web.getUrl();
            final boolean useHainan = hainan && HAINAN_HOST.equals(host(address));
            final String script;
            try { script = useHainan ? hainanScript() : CourseImportParser.extractionScript(); }
            catch (IOException failure) { error("海大课表适配器加载失败，请使用 .xls 导入"); return; }
            web.evaluateJavascript(script,value->{
                if(web!=sessionWeb||!stage.equals("web")||!webPageReady||webFailed||!address.equals(web.getUrl())||!webPolicy.allows(address))return;
                try{Object result=new JSONTokener(value).nextValue();if(!(result instanceof String))throw new Exception();
                    if (useHainan) {
                        String message = new JSONObject((String)result).optString("error");
                        if (!message.isEmpty()) { error(message); return; }
                    }
                    if(hainanExport==null||!hainanExport.busy())parse((String)result);}catch(Exception e){error("未取得课表内容，请打开完整课表页面后重试");}
            });
        },true);root.addView(bottom);ImeVisibility.hideWhileTyping(bottom,()->true);
        if(!retained){
            if(SchoolWebPolicy.isHttp(url))confirmHttp(url);else web.loadUrl(url);
            Uri saved=Uri.parse(url);String safe=saved.buildUpon().clearQuery().fragment(null).build().toString();getSharedPreferences("course_import",0).edit().putString("last_url",safe).apply();
        }else {
            progress.setVisibility(webPageReady||webFailed?View.GONE:View.VISIBLE);
            if(webPageReady&&!webFailed){
                if(hainan)webStatus(HainanExport.HINT,false);
                connectHainanExport(web, web.getUrl());
            }
        }
    }
    @Override public void onBackPressed(){if(saving)return;disconnectHainanExport();requestGeneration++;previewBusy=false;if(stage.equals("web")&&web!=null&&web.canGoBack()){web.goBack();return;}if(stage.equals("home")){super.onBackPressed();return;}if((stage.equals("preview")||stage.equals("times"))&&previewFromWeb&&web!=null){browser(null);return;}home();}
    @Override protected void onSaveInstanceState(Bundle state){
        super.onSaveInstanceState(state);state.putString("week_summary",importedWeekSummary);state.putString("export_time_note",exportTimeNote);state.putInt("week_count",importedWeekCount);state.putInt("single_week",singleImportedWeek);state.putBoolean("onboarding",onboarding);state.putBoolean("committed",committed);state.putString("stage",stage);state.putString("url",web!=null?web.getUrl():lastUrl);if(chosenSemester!=null)state.putString("semester",chosenSemester.toString());state.putBoolean("semester_chosen",semesterChosen);state.putBoolean("from_web",previewFromWeb);
        if(pasteInput!=null&&stage.equals("paste"))try(FileOutputStream out=openFileOutput("course-import-paste.txt",MODE_PRIVATE)){out.write(pasteInput.getText().toString().getBytes(StandardCharsets.UTF_8));state.putBoolean("has_paste",true);}catch(Exception ignored){}
        if(previewSource!=null)try(FileOutputStream out=openFileOutput("course-import-draft.json",MODE_PRIVATE)){out.write(previewSource.getBytes(StandardCharsets.UTF_8));state.putBoolean("has_preview",true);}catch(Exception ignored){}
    }
    void restore(Bundle state){
        previewFromWeb=state.getBoolean("from_web");String screen=state.getString("stage","home");lastUrl=state.getString("url","");
        if(screen.equals("web")&&validUrl(lastUrl)){openSchool("",lastUrl);return;}
        if(screen.equals("paste")){pastePage();if(state.getBoolean("has_paste"))try(FileInputStream in=openFileInput("course-import-paste.txt")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))>0&&out.size()<2097152)out.write(b,0,n);pasteInput.setText(out.toString("UTF-8"));}catch(Exception ignored){}return;}
        if(screen.equals("school")){schoolPage();return;}if(screen.equals("url")){urlPage();return;}
        if((screen.equals("preview")||screen.equals("times"))&&state.getBoolean("has_preview"))try(FileInputStream in=openFileInput("course-import-draft.json")){
            byte[] bytes=new byte[2097153];int size=in.read(bytes);if(size>0&&size<=2097152){previewSource=new String(bytes,0,size,StandardCharsets.UTF_8);chosenSemester=SemesterSelection.preferred(this,LocalDate.parse(state.getString("semester")));if(screen.equals("times")){stage="times";parse(previewSource);}else{pending=CourseImportParser.parse(previewSource,importState.getConfig());if(previewFromWeb)pending=onePerTimeslot(pending);preview();}}
        }catch(Exception ex){error("导入草稿恢复失败，请重新选择课表");}
    }
    @Override protected void onDestroy(){disconnectHainanExport();requestGeneration++;if(isFinishing()){deleteFile("course-import-draft.json");deleteFile("course-import-paste.txt");}if(web!=null){web.stopLoading();web.clearFormData();web.destroy();web=null;}super.onDestroy();}
    EditText field(LinearLayout c,String label,String value,int input){TextView l=text(label,13,muted,false);l.setPadding(0,dp(10),0,dp(8));c.addView(l);EditText e=new EditText(this);e.setInputType(input);e.setTextSize(16);e.setTextColor(ink);e.setHintTextColor(muted);e.setText(value);e.setPadding(dp(14),dp(12),dp(14),dp(12));e.setMinHeight(dp(50));e.setBackground(shape(surface,24));c.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
    TextView button(LinearLayout parent,String title,Runnable action,boolean filled){TextView b=text(title,16,filled?(dark?0xFF182F48:Color.WHITE):blue,true);b.setGravity(Gravity.CENTER);b.setMinHeight(dp(52));b.setPadding(dp(18),dp(12),dp(18),dp(12));b.setBackground(ripple(filled?blue:tonal,99));if(filled)b.setElevation(dp(4));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(14);parent.addView(b,lp);b.setOnClickListener(v->action.run());b.setFocusable(true);b.setAccessibilityDelegate(new View.AccessibilityDelegate(){@Override public void onInitializeAccessibilityNodeInfo(View v,android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(v,info);info.setClassName(Button.class.getName());}});return b;}
    TextView text(String s,float size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setIncludeFontPadding(false);if(bold)t.setTypeface(Typeface.create("sans-serif-medium",0));return t;}
    Drawable ripple(int color,int radius){return new RippleDrawable(ColorStateList.valueOf(dark?0x22FFFFFF:0x18426697),ui.bubbleFill(color,radius),shape(Color.WHITE,radius));}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void error(String text){if(isFinishing()||isDestroyed())return;new AlertDialog.Builder(this).setMessage(text).setPositiveButton("确定",null).show();}
}
