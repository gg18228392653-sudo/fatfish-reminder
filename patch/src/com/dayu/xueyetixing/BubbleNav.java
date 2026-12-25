package com.dayu.xueyetixing;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import java.util.function.Consumer;
import android.graphics.drawable.ColorDrawable;
import android.widget.PopupWindow;
import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;

public final class BubbleNav extends FrameLayout {
    private static final String[] ROUTES={"today","week","done","history","settings"};
    private static final String[] LABELS={"今日","课表","已完成","提醒","设置"};
    private final LinearLayout rail;
    private final LinearLayout[] items=new LinearLayout[5];
    private final TextView[] labels=new TextView[5];
    private final Icon[] icons=new Icon[5];
    private MainActivity activity;
    private MutableState<String> tab;
    private String selected,mode;
    private boolean dark;
    private long updateTapAt;
    private SoftUi ui;
    private Consumer<String> navigate;
    private PopupWindow undoWindow;
    public static BubbleNav standalone(Context context,String selected,Consumer<String> navigate){BubbleNav nav=new BubbleNav(context);nav.navigate=navigate;nav.paint(selected);return nav;}
    static void attachMain(android.app.Activity owner,String route,android.widget.LinearLayout root,Runnable close){if(owner instanceof CourseImportActivity&&((CourseImportActivity)owner).isOnboarding())return;if(owner instanceof MainActivity&&!PageSwipe.showNavigation(owner))return;BubbleNav nav=standalone(owner,route,destination->{Context c=owner;while(c instanceof android.content.ContextWrapper&&!(c instanceof MainActivity))c=((android.content.ContextWrapper)c).getBaseContext();if(c instanceof MainActivity){MainActivity.access$setRoute((MainActivity)c,destination);if(close!=null)close.run();}else{android.content.Intent intent=new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("xueye://open/"+destination));intent.setPackage(owner.getPackageName());owner.startActivity(intent);if(close!=null)close.run();}});root.addView(nav,new android.widget.LinearLayout.LayoutParams(-1,-2));}
    static void attach(Context context,String route,android.widget.LinearLayout root,Consumer<String> navigate){if(!PageSwipe.showNavigation(context))return;root.addView(standalone(context,route,navigate),new android.widget.LinearLayout.LayoutParams(-1,-2));}

    public static void render(final MainActivity activity,final MutableState<String> tab,final String route,Composer composer,int changed){
        AndroidView_androidKt.AndroidView(new Function1<Context,View>(){public View invoke(Context context){return new BubbleNav(context);}},null,new Function1<View,Unit>(){public Unit invoke(View view){((BubbleNav)view).bind(activity,tab,route);return Unit.INSTANCE;}},composer,0,2);
    }
    public BubbleNav(Context context){
        super(context);ui=new SoftUi(context);setClipChildren(false);setClipToPadding(false);
        setPadding(ui.dp(16),ui.dp(8),ui.dp(16),ui.dp(12));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        rail=new LinearLayout(context);rail.setGravity(Gravity.CENTER_VERTICAL);rail.setPadding(ui.dp(4),ui.dp(5),ui.dp(4),ui.dp(5));
        rail.setClipChildren(false);rail.setClipToPadding(false);rail.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(rail,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_HORIZONTAL));
        for(int i=0;i<ROUTES.length;i++){
            final int index=i;
            LinearLayout item=new LinearLayout(context);item.setOrientation(LinearLayout.VERTICAL);item.setGravity(Gravity.CENTER);
            item.setMinimumWidth(ui.dp(48));item.setMinimumHeight(ui.dp(68));item.setPadding(ui.dp(3),ui.dp(8),ui.dp(3),ui.dp(8));
            item.setClipChildren(false);item.setClipToPadding(false);item.setClickable(true);item.setFocusable(true);item.setContentDescription(LABELS[i]);
            Icon icon=new Icon(context,i);icons[i]=icon;item.addView(icon,new LinearLayout.LayoutParams(ui.dp(24),ui.dp(24)));
            TextView label=ui.text(LABELS[i],12,ui.muted,false);labels[i]=label;label.setGravity(Gravity.CENTER);label.setPadding(0,ui.dp(6),0,0);
            label.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);label.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            item.addView(label,new LinearLayout.LayoutParams(-1,-2));
            item.setAccessibilityDelegate(new View.AccessibilityDelegate(){
                @Override public void onInitializeAccessibilityNodeInfo(View view,AccessibilityNodeInfo info){
                    super.onInitializeAccessibilityNodeInfo(view,info);info.setClassName("android.widget.RadioButton");info.setCheckable(true);info.setChecked(view.isSelected());info.setSelected(view.isSelected());
                    info.setCollectionItemInfo(AccessibilityNodeInfo.CollectionItemInfo.obtain(0,1,index,1,false,view.isSelected()));
                }
            });
            item.setOnClickListener(view->{
                if(index==1&&ROUTES[index].equals(selected)){
                    long now=android.os.SystemClock.elapsedRealtime();
                    if(now-updateTapAt<600)AppUpdater.checkManually(view.getContext());
                    updateTapAt=now;
                    return;
                }
                if(ROUTES[index].equals(selected))return;
                NavUndo.dismiss();SoftUi.feedback(view);
                if(navigate!=null){PageSwipe.transition(view,ROUTES[index],()->navigate.accept(ROUTES[index]));return;}
                if(activity==null||tab==null)return;
                PageSwipe.transition(view,ROUTES[index],()->{MainActivity.access$App$lambda$19(tab,ROUTES[index]);MainActivity.access$setRoute(activity,ROUTES[index]);});
            });
            item.setOnLongClickListener(view->{if(index!=1)return false;AppUpdater.checkManually(view.getContext());SoftUi.feedback(view);return true;});
            items[i]=item;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(i>0)lp.leftMargin=ui.dp(8);rail.addView(item,lp);
        }
        rail.setAccessibilityDelegate(new View.AccessibilityDelegate(){
            @Override public void onInitializeAccessibilityNodeInfo(View view,AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(view,info);info.setCollectionInfo(AccessibilityNodeInfo.CollectionInfo.obtain(1,5,false,AccessibilityNodeInfo.CollectionInfo.SELECTION_MODE_SINGLE));}
        });
        setOnApplyWindowInsetsListener((view,insets)->{int bottom=insets.getSystemWindowInsetBottom();setPadding(ui.dp(16),ui.dp(8),ui.dp(16),ui.dp(12)+bottom);return insets;});
        requestApplyInsets();
        ImeVisibility.hideWhileTyping(this, () -> PageSwipe.showNavigation(getContext()));
    }
    void bind(MainActivity activity,MutableState<String> tab,String route){
        setVisibility(PageSwipe.showNavigation(activity)&&!ImeVisibility.visible(this)?VISIBLE:GONE);this.activity=activity;this.tab=tab;for(String mainRoute:ROUTES)if(mainRoute.equals(route)&&!route.equals(tab.getValue()))MainActivity.access$App$lambda$19(tab,route);PageSwipe.bind(this,destination->{MainActivity.access$App$lambda$19(tab,destination);MainActivity.access$setRoute(activity,destination);});String nextMode=ThemeDefaults.mode(getContext());boolean nextDark=ThemeDefaults.isDark(getContext(),nextMode);
        if(route.equals(selected)&&nextMode.equals(mode)&&nextDark==dark)return;
        paint(route);
    }
    void paint(String route){
        if(selected!=null&&!selected.equals(route))NavUndo.dismiss();selected=route;mode=ThemeDefaults.mode(getContext());dark=ThemeDefaults.isDark(getContext(),mode);ui=new SoftUi(getContext(),mode);
        android.graphics.drawable.GradientDrawable navFill=ui.gradient(dark?0xFF303344:0xFFFFFEFA,dark?0xFF232635:0xFFE9E5DF,38);navFill.setStroke(ui.dp(1),dark?0xFF69728A:0xFFD0CAC2);rail.setBackground(navFill);rail.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);rail.setElevation(ui.dp(dark?7:6));
        if(Build.VERSION.SDK_INT>=28){rail.setOutlineAmbientShadowColor(dark?0x26000000:0x18243349);rail.setOutlineSpotShadowColor(dark?0x38000000:0x20243349);}
        for(int i=0;i<items.length;i++){
            boolean active=ROUTES[i].equals(route);LinearLayout item=items[i];item.setSelected(active);
            int foreground=active?ui.primary:ui.muted;
            item.setBackground(new RippleDrawable(ColorStateList.valueOf(dark?0x24FFFFFF:0x18426697),active?ui.bubbleFill(ui.tonal,30):null,ui.shape(android.graphics.Color.WHITE,30)));
            labels[i].setTextColor(foreground);labels[i].setTypeface(android.graphics.Typeface.create(active?"sans-serif-medium":"sans-serif",0));
            icons[i].setColor(foreground);if(Build.VERSION.SDK_INT>=30)item.setStateDescription(active?"已选择":null);
        }
    }
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();NavUndo.register(this);}
    @Override protected void onDetachedFromWindow(){NavUndo.unregister(this);super.onDetachedFromWindow();}
    void hideUndoBubble(){if(undoWindow!=null){undoWindow.dismiss();undoWindow=null;}}
    void showUndoBubble(){
        hideUndoBubble();if(!NavUndo.available()||!isAttachedToWindow())return;
        SoftUi current=new SoftUi(getContext());LinearLayout bubble=new LinearLayout(getContext());bubble.setGravity(Gravity.CENTER_VERTICAL);bubble.setPadding(current.dp(16),current.dp(6),current.dp(6),current.dp(6));android.graphics.drawable.GradientDrawable fill=current.gradient(current.dark?0xFF3B4B68:0xFFECF2FF,current.dark?0xFF263850:0xFFDDE8FF,24);fill.setStroke(current.dp(1),current.dark?0xFF7C9ABC:0xFFC2D2EE);bubble.setBackground(fill);bubble.setElevation(0);TextView label=current.text("已删除",13,current.ink,true);bubble.addView(label);TextView undo=current.button("撤销",()->NavUndo.undo(getContext()),false);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,-2);bp.leftMargin=current.dp(12);bubble.addView(undo,bp);
        undoWindow=new PopupWindow(bubble,-2,-2,false);undoWindow.setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));undoWindow.setElevation(0);undoWindow.setOutsideTouchable(false);undoWindow.setClippingEnabled(true);bubble.measure(MeasureSpec.makeMeasureSpec(getResources().getDisplayMetrics().widthPixels,MeasureSpec.AT_MOST),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));int[] anchor=new int[2];items[2].getLocationOnScreen(anchor);int x=Math.max(current.dp(12),Math.min(getResources().getDisplayMetrics().widthPixels-current.dp(12)-bubble.getMeasuredWidth(),anchor[0]+items[2].getWidth()/2-bubble.getMeasuredWidth()/2));int y=anchor[1]-bubble.getMeasuredHeight()-current.dp(10);undoWindow.showAtLocation(this,Gravity.TOP|Gravity.LEFT,x,y);bubble.setPivotX(bubble.getMeasuredWidth()/2f);bubble.setPivotY(bubble.getMeasuredHeight());if(SoftUi.motion()){bubble.setAlpha(0);bubble.setScaleX(.65f);bubble.setScaleY(.65f);bubble.setTranslationY(current.dp(18));bubble.animate().alpha(1).scaleX(1).scaleY(1).translationY(0).setDuration(260).setInterpolator(new android.view.animation.OvershootInterpolator(.8f)).start();}
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int width=MeasureSpec.getSize(widthSpec)-getPaddingLeft()-getPaddingRight();
        ViewGroup.LayoutParams lp=rail.getLayoutParams();int desired=Math.min(Math.max(0,width),ui.dp(640));if(lp.width!=desired){lp.width=desired;rail.setLayoutParams(lp);}
        super.onMeasure(widthSpec,heightSpec);
    }
    private static final class Icon extends View {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path=new Path();
        private final int kind;
        Icon(Context context,int kind){super(context);this.kind=kind;paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.8f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        void setColor(int color){paint.setColor(color);invalidate();}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);canvas.save();canvas.scale(getWidth()/24f,getHeight()/24f);path.reset();
            if(kind==0){canvas.drawRoundRect(4,5,20,21,3,3,paint);canvas.drawLine(8,3,8,7,paint);canvas.drawLine(16,3,16,7,paint);canvas.drawLine(4,10,20,10,paint);canvas.drawCircle(12,15,1.5f,paint);}
            else if(kind==1){canvas.drawRoundRect(3,4,21,21,3,3,paint);canvas.drawLine(3,9,21,9,paint);canvas.drawLine(9,9,9,21,paint);canvas.drawLine(15,9,15,21,paint);canvas.drawLine(3,15,21,15,paint);}
            else if(kind==2){canvas.drawCircle(12,12,9,paint);path.moveTo(7,12);path.lineTo(10.5f,15.5f);path.lineTo(17,8.5f);canvas.drawPath(path,paint);}
            else if(kind==3){canvas.drawArc(3,3,21,21,-145,290,false,paint);path.moveTo(3,4);path.lineTo(3,9);path.lineTo(8,9);canvas.drawPath(path,paint);canvas.drawLine(12,7,12,12,paint);canvas.drawLine(12,12,16,14,paint);}
            else{canvas.drawCircle(12,12,7,paint);canvas.drawCircle(12,12,2.5f,paint);for(int i=0;i<8;i++){canvas.save();canvas.rotate(i*45,12,12);canvas.drawLine(12,2,12,4,paint);canvas.restore();}}
            canvas.restore();
        }
    }
}
