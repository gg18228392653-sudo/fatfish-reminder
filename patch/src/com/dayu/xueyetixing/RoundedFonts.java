package com.dayu.xueyetixing;

import android.content.Context;
import android.graphics.Typeface;
import android.widget.TextView;

public final class RoundedFonts {
    private static volatile Typeface regular,medium;
    private RoundedFonts(){}
    public static Typeface face(Context context,boolean strong){
        Typeface result=strong?medium:regular;
        if(result!=null)return result;
        synchronized(RoundedFonts.class){
            result=strong?medium:regular;
            if(result==null){
                String asset="fonts/ResourceHanRoundedCN-"+(strong?"Medium":"Regular")+".ttf";
                try{result=Typeface.createFromAsset(context.getAssets(),asset);}catch(RuntimeException failure){result=Typeface.create("sans-serif",Typeface.NORMAL);}
                if(strong)medium=result;else regular=result;
            }
        }
        return result;
    }
    public static void apply(TextView view,boolean strong){view.setTypeface(face(view.getContext(),strong));view.getPaint().setFakeBoldText(strong);}
}
