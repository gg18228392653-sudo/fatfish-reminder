package com.dayu.xueyetixing;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Rect;
import java.time.LocalDateTime;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

public final class PageSwipe implements InvocationHandler {
    public static final String BLOCK_TAG = "page-swipe-local-gesture";
    private static final String[] ROUTES = {"today", "week", "done", "history", "settings"};
    private final WeakReference<Activity> activity;
    private final Window.Callback delegate;
    private final float density;
    private final int touchSlop;
    private VelocityTracker velocity;
    private View page;
    private Slide slide;
    private StudyState data;
    private int weekOffset;
    private boolean settling;
    private Consumer<String> navigate;
    private Consumer<String> tabNavigate;
    private boolean candidate, captured;
    private float startX, startY;
    private String downRoute;

    public static void state(Context context, StudyState data) {
        Activity host = owner(context);
        if (host == null) return;
        PageSwipe swipe = install(host);
        if (swipe != null) swipe.data = data;
        ExamCountdown.observe(host.getApplicationContext(), data);
    }

    static void rememberWeek(WeekPanel panel) {
        Activity host = owner(panel.getContext());
        PageSwipe swipe = host == null ? null : handler(host);
        if (swipe != null) swipe.weekOffset = panel.offset;
    }

    static int weekOffset(Context context) {
        Activity host = owner(context);
        PageSwipe swipe = host == null ? null : handler(host);
        return swipe == null ? 0 : swipe.weekOffset;
    }

    static boolean showNavigation(Context context) {
        Activity host = owner(context);
        return host != null && (!(host instanceof MainActivity)
                || !"wizard".equals(MainActivity.access$getRoute((MainActivity) host)));
    }

    static Activity owner(Context context) {
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) break;
            context = base;
        }
        return context instanceof Activity ? (Activity) context : null;
    }

    private static PageSwipe handler(Activity host) {
        Window.Callback callback = host.getWindow().getCallback();
        if (callback != null && Proxy.isProxyClass(callback.getClass())) {
            InvocationHandler handler = Proxy.getInvocationHandler(callback);
            if (handler instanceof PageSwipe) return (PageSwipe) handler;
        }
        return null;
    }

    private static PageSwipe install(Activity host) {
        if (!(host instanceof MainActivity)) return null;
        PageSwipe swipe = handler(host);
        if (swipe != null) return swipe;
        Window.Callback original = host.getWindow().getCallback();
        if (original == null) return null;
        swipe = new PageSwipe(host, original);
        host.getWindow().setCallback((Window.Callback) Proxy.newProxyInstance(
                PageSwipe.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, swipe));
        return swipe;
    }

    public static void bind(View view, Consumer<String> change) {
        PageSwipe swipe = install(owner(view.getContext()));
        if (swipe == null) return;
        if (view instanceof BubbleNav) swipe.tabNavigate = change;
        else swipe.navigate = change;
    }

    static void bindMain(Activity activity, Consumer<String> change) {
        PageSwipe swipe = install(activity);
        if (swipe == null) return;
        swipe.navigate = change;
        swipe.tabNavigate = change;
    }

    private PageSwipe(Activity host, Window.Callback original) {
        activity = new WeakReference<>(host);
        delegate = original;
        density = host.getResources().getDisplayMetrics().density;
        touchSlop = ViewConfiguration.get(host).getScaledTouchSlop();
    }

    static int index(String route) {
        for (int i = 0; i < ROUTES.length; i++) if (ROUTES[i].equals(route)) return i;
        return -1;
    }

    static String destination(String route, boolean left) {
        int i = index(route), next = i + (left ? 1 : -1);
        return i < 0 || next < 0 || next >= ROUTES.length ? route : ROUTES[next];
    }

    private String route() {
        Activity host = activity.get();
        return host instanceof MainActivity ? MainActivity.access$getRoute((MainActivity) host) : null;
    }

    private static BubbleNav findNav(View view) {
        if (view instanceof BubbleNav) return (BubbleNav) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                BubbleNav nav = findNav(group.getChildAt(i));
                if (nav != null) return nav;
            }
        }
        return null;
    }

    private boolean protectedAt(View view, int x, int y) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() == 0) return false;
        android.graphics.Rect bounds = new android.graphics.Rect();
        if (!view.getGlobalVisibleRect(bounds) || !bounds.contains(x, y)) return false;
        if (BLOCK_TAG.equals(view.getTag()) || view instanceof TodayPanel.SwipeCard
                || view instanceof BubbleNav || view instanceof android.widget.EditText
                || view instanceof android.widget.SeekBar || view instanceof android.webkit.WebView
                || view instanceof android.widget.HorizontalScrollView) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                if (protectedAt(group.getChildAt(i), x, y)) return true;
            }
        }
        return false;
    }

    private void navigateTo(String target) {
        Activity host = activity.get();
        if (host == null || target == null || target.equals(route())) return;
        Consumer<String> change = tabNavigate != null ? tabNavigate : navigate;
        if (change == null) return;
        NavUndo.dismiss();
        change.accept(target);
    }

    public static void transition(View view, String target, Runnable change) {
        Activity host = owner(view.getContext());
        String current = host instanceof MainActivity
                ? MainActivity.access$getRoute((MainActivity) host) : null;
        if (target.equals(current)) return;
        NavUndo.dismiss();
        PageSwipe handler = host == null ? null : handler(host);
        if (handler != null && (handler.captured || handler.settling)) return;
        change.run();
    }

    private static View findPage(View view, String route) {
        if ("today".equals(route) && view instanceof TodayPanel
                || "week".equals(route) && view instanceof WeekPanel
                || "done".equals(route) && view instanceof CompletedPanel
                || "history".equals(route) && view instanceof RemindersPanel
                || "settings".equals(route) && view instanceof SettingsPanel) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View result = findPage(group.getChildAt(i), route);
                if (result != null) return result;
            }
        }
        return null;
    }

    private void clearGesture() {
        candidate = false;
        captured = false;
        page = null;
        if (velocity != null) velocity.recycle();
        velocity = null;
    }

    private void cancelChildTouch(MotionEvent event) {
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        try { delegate.dispatchTouchEvent(cancel); }
        finally { cancel.recycle(); }
    }

    private View preview(String route, Context context) {
        if (data == null) return null;
        LocalDateTime now = LocalDateTime.now();
        switch (route) {
            case "today":
                TodayPanel today = new TodayPanel(context);
                today.bindPreview(data, now);
                return today;
            case "week":
                WeekPanel week = new WeekPanel(context);
                week.data = data;
                week.today = now.toLocalDate();
                week.offset = weekOffset;
                week.build();
                return week;
            case "done":
                CompletedPanel completed = new CompletedPanel(context);
                completed.bind(data, now, null, null);
                return completed;
            case "history":
                RemindersPanel reminders = new RemindersPanel(context);
                reminders.bind(data, null);
                return reminders;
            case "settings":
                SettingsPanel settings = new SettingsPanel(context);
                settings.bindPreview(data);
                return settings;
            default: return null;
        }
    }

    private final class Slide extends View {
        final View decor, outgoing;
        final int left, top, width, height;
        View next;
        String target;
        float displacement;
        int direction;
        Slide(View decor, View outgoing) {
            super(outgoing.getContext());
            this.decor = decor;
            this.outgoing = outgoing;
            int[] from = new int[2], root = new int[2];
            outgoing.getLocationOnScreen(from);
            decor.getLocationOnScreen(root);
            left = from[0] - root[0]; top = from[1] - root[1];
            width = outgoing.getWidth(); height = outgoing.getHeight();
            layout(0, 0, decor.getWidth(), decor.getHeight());
        }
        void slideTo(float dx) {
            String route = destination(downRoute, dx < 0);
            if (!route.equals(target)) {
                target = route;
                direction = dx < 0 ? 1 : -1;
                next = route.equals(downRoute) ? null : preview(route, getContext());
                if (next != null) {
                    next.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
                    next.layout(0, 0, width, height);
                }
            }
            setPosition(next == null ? 0 : dx);
        }
        void setPosition(float x) {
            displacement = Math.max(-width, Math.min(width, x));
            if (outgoing.isAttachedToWindow()) outgoing.setTranslationX(displacement);
            invalidate();
        }
        @Override protected void onDraw(Canvas canvas) {
            if (next == null || displacement == 0) return;
            int save = canvas.save();
            canvas.clipRect(left, top, left + width, top + height);
            canvas.translate(left + direction * width + displacement, top);
            next.draw(canvas);
            canvas.restoreToCount(save);
        }
        void remove() {
            outgoing.setTranslationX(0);
            ((ViewGroup) decor).getOverlay().remove(this);
            if (slide == this) slide = null;
            settling = false;
        }
        void holdUntilLive() {
            ViewTreeObserver observer = decor.getViewTreeObserver();
            ViewTreeObserver.OnPreDrawListener listener = new ViewTreeObserver.OnPreDrawListener() {
                @Override public boolean onPreDraw() {
                    View incoming = findPage(decor, target);
                    if (incoming == null || incoming.getWidth() == 0 || !target.equals(route())) return true;
                    if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                    remove();
                    return true;
                }
            };
            observer.addOnPreDrawListener(listener);
            decor.postDelayed(() -> {
                if (observer.isAlive()) observer.removeOnPreDrawListener(listener);
                if (slide == this) remove();
            }, 550);
        }
    }

    private void settle(View decor, float dx, boolean commit) {
        View outgoing = page;
        String target = commit ? destination(downRoute, dx < 0) : downRoute;
        Slide current = slide;
        clearGesture();
        boolean change = !target.equals(downRoute);
        if (outgoing == null) return;
        if (current == null || !SoftUi.motion() || !outgoing.isAttachedToWindow()) {
            if (current != null) current.remove();
            if (change) navigateTo(target);
            return;
        }
        if (change && !target.equals(current.target)) current.slideTo(dx);
        settling = true;
        ValueAnimator animator = ValueAnimator.ofFloat(current.displacement, change ? -current.direction * current.width : 0);
        animator.setDuration(change ? 200 : 155);
        animator.setInterpolator(new DecelerateInterpolator(1.45f));
        animator.addUpdateListener(frame -> current.setPosition((float) frame.getAnimatedValue()));
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                if (change && current.next != null) current.holdUntilLive();
                else current.remove();
                if (change) navigateTo(target);
            }
        });
        animator.start();
    }

    private boolean dispatch(MotionEvent event) {
        Activity host = activity.get();
        if (host == null) return delegate.dispatchTouchEvent(event);
        View decor = host.getWindow().getDecorView();
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            clearGesture();
            startX = event.getRawX();
            startY = event.getRawY();
            downRoute = route();
            if (!settling && index(downRoute) >= 0 && tabNavigate != null && findNav(decor) != null && !ImeVisibility.visible(decor)
                    && startX >= density * 24 && startX <= decor.getWidth() - density * 24
                    && !protectedAt(decor, (int) startX, (int) startY)) {
                page = findPage(decor, downRoute);
                candidate = page != null;
                if (candidate) {
                    velocity = VelocityTracker.obtain();
                    velocity.addMovement(event);
                }
            }
            return delegate.dispatchTouchEvent(event);
        }
        if (!candidate && !captured) return delegate.dispatchTouchEvent(event);
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            if (captured) { settle(decor, 0, false); candidate = false; captured = true; return true; }
            clearGesture();
            return delegate.dispatchTouchEvent(event);
        }
        if (captured && page == null) {
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) clearGesture();
            return true;
        }
        velocity.addMovement(event);
        float dx = event.getRawX() - startX, dy = event.getRawY() - startY;
        if (action == MotionEvent.ACTION_MOVE) {
            if (!captured && Math.abs(dy) > touchSlop && Math.abs(dy) > Math.abs(dx) * 1.2f) clearGesture();
            else if (!captured && Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.25f) {
                if (destination(downRoute, dx < 0).equals(downRoute)) clearGesture();
                else {
                    cancelChildTouch(event);
                    captured = true;
                }
            }
            if (captured) {
                if (SoftUi.motion()) {
                    if (slide == null) {
                        slide = new Slide(decor, page);
                        ((ViewGroup) decor).getOverlay().add(slide);
                    }
                    slide.slideTo(dx);
                }
                return true;
            }
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (!captured) { clearGesture(); return delegate.dispatchTouchEvent(event); }
            velocity.computeCurrentVelocity(1000);
            float speed = velocity.getXVelocity();
            float distance = Math.abs(dx);
            boolean fling = distance > touchSlop * 2 && speed * dx > 0 && Math.abs(speed) > density * 650;
            boolean commit = action == MotionEvent.ACTION_UP && (distance >= Math.min(page.getWidth() * .25f, density * 86) || fling);
            settle(decor, dx, commit);
            return true;
        }
        return delegate.dispatchTouchEvent(event);
    }

    @Override public Object invoke(Object proxy, Method method, Object[] arguments) throws Throwable {
        if (method.getName().equals("dispatchTouchEvent") && arguments != null && arguments.length == 1)
            return dispatch((MotionEvent) arguments[0]);
        try {
            return method.invoke(delegate, arguments);
        } catch (InvocationTargetException error) {
            throw error.getCause();
        }
    }
}
