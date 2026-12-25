package com.dayu.xueyetixing;

import android.animation.ValueAnimator;
import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.time.*;
import java.util.function.Consumer;

public final class SoftUi {
    final Context context;
    final boolean dark;
    final int bg,surface,ink,muted,primary,tonal,line,rose,roseInk;
    SoftUi(Context c){this(c,ThemeDefaults.mode(c));}
    SoftUi(Context c,String mode){
        context=c;dark=ThemeDefaults.isDark(c,mode);
        bg=color(dark?"#0B0A10":"#F5F2ED");surface=color(dark?"#16161E":"#FFFCF6");
        ink=color(dark?"#F5F5F8":"#253245");muted=color(dark?"#ACABB9":"#637084");
        primary=color(dark?"#5B94FF":"#426697");tonal=color(dark?"#1B2D52":"#E4EBF5");line=color(dark?"#30303E":"#DDDCD8");
        rose=color(dark?"#401A17":"#F2E3E4");roseInk=color(dark?"#FF756D":"#88575F");
    }
    public static kotlin.jvm.functions.Function0<kotlin.Unit> systemBars(Window window,boolean dark){return ()->{SoftUi ui=new SoftUi(window.getDecorView().getContext(),dark?"DARK":"LIGHT");window.setStatusBarColor(ui.bg);window.setNavigationBarColor(ui.bg);window.setBackgroundDrawable(new ColorDrawable(ui.bg));View decor=window.getDecorView();int flags=decor.getSystemUiVisibility(),light=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;decor.setSystemUiVisibility(ui.dark?flags&~light:flags|light);if(Build.VERSION.SDK_INT>=29){window.setStatusBarContrastEnforced(false);window.setNavigationBarContrastEnforced(false);}return kotlin.Unit.INSTANCE;};}
    static int color(String s){return Color.parseColor(s);}
    int dp(float n){return Math.round(n*context.getResources().getDisplayMetrics().density);}
    Context themed(){return new ContextThemeWrapper(context,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert);}
    static GradientDrawable shape(Context c,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius*c.getResources().getDisplayMetrics().density);return d;}
    GradientDrawable shape(int color,int radius){return shape(context,color,radius);}
    TextView text(String value,int size,int color,boolean strong){TextView t=new TextView(context);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setIncludeFontPadding(false);t.setFontFeatureSettings("tnum");RoundedFonts.apply(t,strong);return t;}
    static int blend(int from,int to,float amount){return Color.argb(Math.round(Color.alpha(from)+(Color.alpha(to)-Color.alpha(from))*amount),Math.round(Color.red(from)+(Color.red(to)-Color.red(from))*amount),Math.round(Color.green(from)+(Color.green(to)-Color.green(from))*amount),Math.round(Color.blue(from)+(Color.blue(to)-Color.blue(from))*amount));}
    GradientDrawable gradient(int start,int end,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{start,end});d.setCornerRadius(dp(radius));return d;}
    GradientDrawable bubbleFill(int fill,int radius){if(dark)return shape(fill,radius);float light=Color.red(fill)+Color.green(fill)+Color.blue(fill)<480?.055f:.26f;GradientDrawable d=gradient(blend(fill,Color.WHITE,light),blend(fill,bg,.05f),radius);d.setStroke(dp(1),0xD9FFFFFF);return d;}
    void bubble(View view,int radius){view.setBackground(bubbleFill(surface,radius));view.setElevation(dp(dark?0:3));view.setOutlineProvider(ViewOutlineProvider.BACKGROUND);view.setClipToOutline(true);}
    void surface(View view,int radius){bubble(view,radius);}
    void raised(View view,int radius){GradientDrawable fill=gradient(dark?0xFF252532:0xFFFFFEFB,dark?0xFF191922:0xFFF1ECE4,radius);fill.setStroke(dp(1),dark?0xFF424354:0xFFFFFFFF);view.setBackground(fill);view.setElevation(dp(dark?5:6));view.setOutlineProvider(ViewOutlineProvider.BACKGROUND);view.setClipToOutline(true);if(Build.VERSION.SDK_INT>=28){view.setOutlineAmbientShadowColor(0x40000000);view.setOutlineSpotShadowColor(0x58000000);}}
    void ripple(View v,int fill,int radius){v.setBackground(new RippleDrawable(ColorStateList.valueOf(dark?0x22FFFFFF:0x18426697),bubbleFill(fill,radius),shape(Color.WHITE,radius)));v.setClickable(true);v.setFocusable(true);}
    TextView button(String label,Runnable click,boolean filled){TextView b=text(label,15,filled?Color.WHITE:primary,true);b.setGravity(Gravity.CENTER);b.setMinHeight(dp(48));b.setPadding(dp(20),dp(12),dp(20),dp(12));ripple(b,filled?primary:tonal,28);b.setOnClickListener(v->{feedback(v);click.run();});return b;}
    static boolean motion(){return Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled();}
    static void feedback(View v){v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);if(motion()){v.animate().cancel();v.setScaleX(.975f);v.setScaleY(.975f);v.animate().scaleX(1).scaleY(1).setDuration(180).setInterpolator(new DecelerateInterpolator(2)).start();}}
    void date(LocalDate selected,boolean optional,Consumer<LocalDate> accepted){
        final LocalDate[] chosen={selected==null?LocalDate.now():selected};final YearMonth[] month={YearMonth.from(chosen[0])};
        LinearLayout content=new LinearLayout(context);content.setOrientation(1);content.setPadding(dp(16),dp(8),dp(16),dp(8));
        TextView selectedText=text("",22,ink,true);selectedText.setPadding(dp(4),dp(4),0,dp(16));content.addView(selectedText);
        LinearLayout navigation=new LinearLayout(context);navigation.setGravity(Gravity.CENTER_VERTICAL);TextView previous=button("‹",()->{},false),next=button("›",()->{},false),monthText=text("",16,ink,true);monthText.setGravity(Gravity.CENTER);navigation.addView(previous,new LinearLayout.LayoutParams(dp(48),dp(48)));navigation.addView(monthText,new LinearLayout.LayoutParams(0,-2,1));navigation.addView(next,new LinearLayout.LayoutParams(dp(48),dp(48)));content.addView(navigation);
        LinearLayout weekdays=new LinearLayout(context);for(char c:"一二三四五六日".toCharArray()){TextView t=text(String.valueOf(c),12,muted,false);t.setGravity(Gravity.CENTER);weekdays.addView(t,new LinearLayout.LayoutParams(0,dp(40),1));}content.addView(weekdays);
        GridLayout grid=new GridLayout(context);grid.setColumnCount(7);content.addView(grid,new LinearLayout.LayoutParams(-1,-2));
        final Runnable[] render={null};render[0]=()->{selectedText.setText(chosen[0].getMonthValue()+"月"+chosen[0].getDayOfMonth()+"日  周"+"一二三四五六日".charAt(chosen[0].getDayOfWeek().getValue()-1));monthText.setText(month[0].getYear()+"年 "+month[0].getMonthValue()+"月");grid.removeAllViews();int lead=month[0].atDay(1).getDayOfWeek().getValue()-1;for(int i=0;i<((lead+month[0].lengthOfMonth()+6)/7)*7;i++){final int day=i-lead+1;TextView t=text(day>0&&day<=month[0].lengthOfMonth()?String.valueOf(day):"",15,ink,false);t.setGravity(Gravity.CENTER);GridLayout.LayoutParams p=new GridLayout.LayoutParams(GridLayout.spec(i/7),GridLayout.spec(i%7,1f));p.width=0;p.height=dp(40);p.setMargins(dp(1),dp(1),dp(1),dp(1));grid.addView(t,p);if(day>0&&day<=month[0].lengthOfMonth()){LocalDate date=month[0].atDay(day);boolean active=date.equals(chosen[0]);ripple(t,active?primary:surface,30);t.setTextColor(active?(dark?0xFF102545:Color.WHITE):ink);t.setContentDescription(date.toString());t.setOnClickListener(v->{chosen[0]=date;feedback(v);render[0].run();});}}};previous.setOnClickListener(v->{month[0]=month[0].minusMonths(1);render[0].run();});next.setOnClickListener(v->{month[0]=month[0].plusMonths(1);render[0].run();});monthText.setOnClickListener(v->{LinearLayout pick=new LinearLayout(context);NumberPicker year=new NumberPicker(themed()),mon=new NumberPicker(themed());year.setMinValue(1900);year.setMaxValue(2200);year.setValue(month[0].getYear());mon.setMinValue(1);mon.setMaxValue(12);mon.setValue(month[0].getMonthValue());pick.addView(year,new LinearLayout.LayoutParams(0,-2,1));pick.addView(mon,new LinearLayout.LayoutParams(0,-2,1));finishDialog(new AlertDialog.Builder(themed()).setTitle("年月").setView(pick).setNegativeButton("取消",null).setPositiveButton("确定",(d,w)->{month[0]=YearMonth.of(year.getValue(),mon.getValue());render[0].run();}).create());});monthText.setMinimumHeight(dp(48));render[0].run();
        if(optional){
            LinearLayout quick=new LinearLayout(context);quick.setGravity(Gravity.CENTER);quick.setMinimumHeight(dp(80));quick.setClipChildren(false);quick.setClipToPadding(false);quick.setPadding(0,0,0,dp(16));String[] labels={"今天","明天","一周后"};
            for(int i=0;i<labels.length;i++){final int offset=i==2?7:i;TextView item=button(labels[i],()->{chosen[0]=LocalDate.now().plusDays(offset);month[0]=YearMonth.from(chosen[0]);render[0].run();},false);item.setPadding(dp(6),dp(12),dp(6),dp(12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);p.setMargins(dp(3),dp(8),dp(3),dp(8));quick.addView(item,p);}content.addView(quick);
        }
        ScrollView scroll=new ScrollView(context);scroll.setClipToPadding(false);scroll.setPadding(0,0,0,dp(12));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        AlertDialog.Builder builder=new AlertDialog.Builder(themed()).setTitle("选择日期").setView(scroll).setNegativeButton("取消",null).setPositiveButton("确定",(d,w)->accepted.accept(chosen[0]));
        if(optional)builder.setNeutralButton("不设日期",(d,w)->accepted.accept(null));finishDialog(builder.create());
    }
    void time(LocalTime selected,boolean optional,Consumer<LocalTime> accepted){
        new TimeEntry(this, selected == null ? LocalTime.of(9, 0) : selected, optional, accepted);
    }
    void finishDialog(AlertDialog d){d.show();Window w=d.getWindow();if(w!=null)w.setBackgroundDrawable(shape(surface,28));for(int which:new int[]{-1,-2,-3}){android.widget.Button b=d.getButton(which);if(b!=null){b.setTextColor(primary);b.setMinHeight(dp(48));}}}
}
