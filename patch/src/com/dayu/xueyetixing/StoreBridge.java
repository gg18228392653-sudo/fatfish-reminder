package com.dayu.xueyetixing;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import kotlin.Unit;
import kotlin.ResultKt;
import kotlin.coroutines.*;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function1;

public final class StoreBridge {
    public static void load(Context context,java.util.function.BiConsumer<StudyState,Throwable> complete){
        Handler main=new Handler(Looper.getMainLooper());
        AtomicBoolean settled=new AtomicBoolean(false);
        java.util.function.Consumer<Object> finish=result->{if(!settled.compareAndSet(false,true))return;try{ResultKt.throwOnFailure(result);StudyState state=(StudyState)result;main.post(()->complete.accept(state,null));}catch(Throwable failure){main.post(()->complete.accept(null,failure));}};
        try{
            Object result=kotlinx.coroutines.flow.FlowKt.first(new Store(context.getApplicationContext()).getState(),new Continuation<StudyState>(){
                public CoroutineContext getContext(){return EmptyCoroutineContext.INSTANCE;}
                public void resumeWith(Object result){finish.accept(result);}
            });
            if(result!=IntrinsicsKt.getCOROUTINE_SUSPENDED())finish.accept(result);
        }catch(Throwable failure){main.post(()->complete.accept(null,failure));}
    }
    public static void save(Context context,Function1<StudyState,StudyState> update,Consumer<Throwable> complete) {
        Context app=context.getApplicationContext();
        Handler main=new Handler(Looper.getMainLooper());
        AtomicBoolean settled=new AtomicBoolean(false);
        Consumer<Throwable> finish=error->{if(settled.compareAndSet(false,true))main.post(()->{if(error==null)try{ReminderEngine.INSTANCE.refresh(app);}catch(Throwable refreshFailure){}complete.accept(error);});};
        try {
            Object result=new Store(app).change(update,new Continuation<Unit>() {
                public CoroutineContext getContext(){return EmptyCoroutineContext.INSTANCE;}
                public void resumeWith(Object result){try{ResultKt.throwOnFailure(result);finish.accept(null);}catch(Throwable error){finish.accept(error);}}
            });
            if(result!=IntrinsicsKt.getCOROUTINE_SUSPENDED())finish.accept(null);
        } catch(Throwable error){finish.accept(error);}
    }
}
