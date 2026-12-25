package com.dayu.xueyetixing;
import android.content.Context;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;

public final class NavUndo {
    private static final Handler main=new Handler(Looper.getMainLooper());
    private static final Set<BubbleNav> hosts=Collections.newSetFromMap(new WeakHashMap<BubbleNav,Boolean>());
    private static String id;
    private static long expires;
    private static int generation;
    private NavUndo(){}
    static void dismiss(){id=null;expires=0;generation++;for(BubbleNav host:new ArrayList<>(hosts))host.hideUndoBubble();}
    static void register(BubbleNav nav){hosts.add(nav);if(available())nav.post(()->nav.showUndoBubble());}
    static void unregister(BubbleNav nav){hosts.remove(nav);nav.hideUndoBubble();}
    static boolean available(){return id!=null&&SystemClock.uptimeMillis()<expires;}
    public static void deleted(Context context,String todoId){id=todoId;expires=SystemClock.uptimeMillis()+3000;int current=++generation;for(BubbleNav host:new ArrayList<>(hosts))if(host.isAttachedToWindow())host.showUndoBubble();main.postDelayed(()->{if(current==generation){id=null;for(BubbleNav host:new ArrayList<>(hosts))host.hideUndoBubble();}},3000);}
    static void undo(Context context){if(!available())return;String target=id;id=null;generation++;for(BubbleNav host:new ArrayList<>(hosts))host.hideUndoBubble();StoreBridge.save(context,s->{List<Todo> list=new ArrayList<>();for(Todo t:s.getTodos())list.add(t.getId().equals(target)?TodayPanel.copy(t,null,t.getPinned()):t);return TodayPanel.replace(s,list);},error->{if(error!=null)new android.app.AlertDialog.Builder(new SoftUi(context).themed()).setMessage("撤销失败，请重试").setPositiveButton("确定",null).show();});}
}
