package com.dayu.xueyetixing;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.Gravity;
import android.widget.TextView;

public final class InkLabel extends TextView {
    private final RectF ink=new RectF();
    private final Path outline=new Path();
    public InkLabel(Context context){super(context);setIncludeFontPadding(false);setSingleLine(true);}
    private void measureInk(){String text=getText()==null?"":getText().toString();outline.reset();boolean bold=getPaint().isFakeBoldText();getPaint().setFakeBoldText(false);getPaint().getTextPath(text,0,text.length(),0,0,outline);getPaint().setFakeBoldText(bold);outline.computeBounds(ink,true);}
    @Override protected void onMeasure(int width,int height){measureInk();int w=(int)Math.ceil(ink.width())+getPaddingLeft()+getPaddingRight()+2;int h=(int)Math.ceil(ink.height())+getPaddingTop()+getPaddingBottom()+2;setMeasuredDimension(resolveSize(w,width),resolveSize(h,height));}
    @Override protected void onDraw(Canvas canvas){measureInk();if(ink.isEmpty())return;getPaint().setColor(getCurrentTextColor());float availableW=Math.max(1,getWidth()-getPaddingLeft()-getPaddingRight()-2),availableH=Math.max(1,getHeight()-getPaddingTop()-getPaddingBottom()-2);float scale=Math.min(1,Math.min(availableW/ink.width(),availableH/ink.height()));float width=ink.width()*scale,height=ink.height()*scale;int gravity=getGravity()&Gravity.HORIZONTAL_GRAVITY_MASK;float x=getPaddingLeft()+1;if(gravity==Gravity.CENTER_HORIZONTAL)x=(getWidth()-width)/2f;else if(gravity==Gravity.RIGHT)x=getWidth()-getPaddingRight()-width-1;float y=getPaddingTop()+1;if((getGravity()&Gravity.VERTICAL_GRAVITY_MASK)==Gravity.CENTER_VERTICAL)y=(getHeight()-height)/2f;int save=canvas.save();canvas.translate(x,y);canvas.scale(scale,scale);canvas.translate(-ink.left,-ink.top);android.graphics.Paint paint=getPaint();android.graphics.Paint.Style style=paint.getStyle();float stroke=paint.getStrokeWidth();if(paint.isFakeBoldText()){paint.setStyle(android.graphics.Paint.Style.FILL_AND_STROKE);paint.setStrokeWidth(paint.getTextSize()*.022f);}canvas.drawPath(outline,paint);paint.setStyle(style);paint.setStrokeWidth(stroke);canvas.restoreToCount(save);}
}
