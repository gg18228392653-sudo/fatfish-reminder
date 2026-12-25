package com.dayu.xueyetixing;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
public final class SampleBridge {
    public static void load(Function1<Function1<StudyState,StudyState>,Unit> update){update.invoke(s->StoreKt.samples(s,true));}
    public static void remove(Function1<Function1<StudyState,StudyState>,Unit> update){update.invoke(s->StoreKt.samples(s,false));}
}
