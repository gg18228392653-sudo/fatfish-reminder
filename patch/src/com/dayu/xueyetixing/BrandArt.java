package com.dayu.xueyetixing;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public final class BrandArt extends View {
    private static final Map<String,Bitmap> images=new HashMap<>();
    private final Bitmap image;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Path clip=new Path();
    private final boolean portrait;
    public BrandArt(Context context,boolean portrait){
        super(context);this.portrait=portrait;
        String asset=portrait?"brand/fatfish-portrait.jpg":"brand/fatfish-chibi.jpg";
        Bitmap loaded=images.get(asset);
        if(loaded==null){
            try(InputStream in=context.getAssets().open(asset)){
                BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=2;
                loaded=BitmapFactory.decodeStream(in,null,options);
                if(loaded!=null)images.put(asset,loaded);
            }catch(Exception ignored){}
        }
        image=loaded;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);if(image==null||getWidth()==0||getHeight()==0)return;
        RectF target=new RectF(0,0,getWidth(),getHeight());
        float radius=16*getResources().getDisplayMetrics().density;
        clip.reset();clip.addRoundRect(target,radius,radius,Path.Direction.CW);
        int save=canvas.save();canvas.clipPath(clip);
        float ratio=getWidth()/(float)getHeight();
        int sourceWidth=image.getWidth(),sourceHeight=image.getHeight();
        int cropWidth=sourceWidth,cropHeight=sourceHeight;
        if(sourceWidth/(float)sourceHeight>ratio)cropWidth=Math.round(sourceHeight*ratio);
        else cropHeight=Math.round(sourceWidth/ratio);
        if(portrait){cropWidth=Math.round(sourceWidth*0.78f);cropHeight=Math.min(sourceHeight,Math.round(cropWidth/ratio));}
        int x=(sourceWidth-cropWidth)/2;
        int y=portrait?0:(sourceHeight-cropHeight)/2;
        canvas.drawBitmap(image,new Rect(x,y,x+cropWidth,y+cropHeight),target,paint);
        canvas.restoreToCount(save);
    }
}
