package com.dayu.xueyetixing;

import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import java.util.function.BooleanSupplier;

final class ImeVisibility {
    private ImeVisibility() {}

    static boolean visible(View view) {
        WindowInsets insets = view.getRootWindowInsets();
        if (Build.VERSION.SDK_INT >= 30 && insets != null && insets.isVisible(WindowInsets.Type.ime())) return true;
        Rect frame = new Rect();
        View root = view.getRootView();
        root.getWindowVisibleDisplayFrame(frame);
        int[] origin = new int[2];
        root.getLocationOnScreen(origin);
        return origin[1] + root.getHeight() - frame.bottom > 110 * view.getResources().getDisplayMetrics().density;
    }

    static void hideWhileTyping(View view, BooleanSupplier allowed) {
        final class Watch implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener {
            ViewTreeObserver observer;
            @Override public void onViewAttachedToWindow(View v) {
                observer = v.getViewTreeObserver();
                observer.addOnGlobalLayoutListener(this);
                onGlobalLayout();
            }
            @Override public void onViewDetachedFromWindow(View v) {
                if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
                observer = null;
            }
            @Override public void onGlobalLayout() {
                int visibility = allowed.getAsBoolean() && !visible(view) ? View.VISIBLE : View.GONE;
                if (view.getVisibility() != visibility) view.setVisibility(visibility);
            }
        }
        Watch watch = new Watch();
        view.addOnAttachStateChangeListener(watch);
        if (view.isAttachedToWindow()) watch.onViewAttachedToWindow(view);
    }
}
