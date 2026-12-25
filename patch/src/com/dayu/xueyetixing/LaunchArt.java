package com.dayu.xueyetixing;
import android.app.Activity;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import java.io.InputStream;

public final class LaunchArt {
    public static void show(Activity activity,Bundle saved){
        if(saved!=null)return;
        android.content.Intent intent=activity.getIntent();if(intent!=null&&intent.hasExtra("route"))return;
        FrameLayout host=activity.findViewById(android.R.id.content);if(host==null)return;host.post(()->display(activity,host));
    }
    private static void display(Activity activity,FrameLayout host){
        if(activity.isFinishing()||activity.isDestroyed())return;
        SoftUi ui=new SoftUi(activity);FrameLayout cover=new FrameLayout(activity);cover.setBackgroundColor(ui.bg);
        ImageView art=new ImageView(activity);art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        try(InputStream in=activity.getAssets().open("brand/fatfish-portrait.jpg")){art.setImageBitmap(BitmapFactory.decodeStream(in));}catch(Exception e){return;}
        cover.addView(art,new FrameLayout.LayoutParams(-1,-1));
        cover.setTag(PageSwipe.BLOCK_TAG);
        cover.setClickable(true);host.addView(cover,new FrameLayout.LayoutParams(-1,-1));Runnable close=()->{if(cover.getParent()==null)return;if(SoftUi.motion())cover.animate().alpha(0).setDuration(220).withEndAction(()->host.removeView(cover)).start();else host.removeView(cover);};cover.setOnClickListener(v->close.run());cover.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){public boolean onPreDraw(){cover.getViewTreeObserver().removeOnPreDrawListener(this);cover.postDelayed(close,1200);return true;}});
    }
}
