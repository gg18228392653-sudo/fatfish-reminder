package com.dayu.xueyetixing;

import android.content.Context;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;

public final class CourseDedupMigration {
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static volatile boolean complete;
    private CourseDedupMigration() {}

    public static void install(Context context) {
        if (complete || !RUNNING.compareAndSet(false, true)) return;
        try {
            final Context app = context.getApplicationContext();
            new Thread(() -> run(app), "course-dedup-migration").start();
        } catch (Throwable failure) { RUNNING.set(false); }
    }

    private static void run(Context app) {
        try {
            Object result = new Store(app).change(state -> {
                try { return migrate(app.getFilesDir(), state); }
                catch (IOException failure) { throw new IllegalStateException("Course backup failed", failure); }
            }, new Continuation<Unit>() {
                public CoroutineContext getContext() { return EmptyCoroutineContext.INSTANCE; }
                public void resumeWith(Object result) { finish(result); }
            });
            if (result != IntrinsicsKt.getCOROUTINE_SUSPENDED()) finish(result);
        } catch (Throwable failure) { RUNNING.set(false); }
    }

    private static void finish(Object result) {
        try { ResultKt.throwOnFailure(result); complete = true; }
        catch (Throwable failure) { complete = false; }
        RUNNING.set(false);
    }

    static StudyState migrate(File files, StudyState state) throws IOException {
        CourseDeduplicator.Analysis normalized = CourseDeduplicator.analyze(state.getCourses(), state.getConfig());
        List<Course> courses = CourseConflicts.resolve(normalized.merged ? normalized.courses : state.getCourses(), state.getConfig());
        if (state.getCourses().equals(courses)) return state;
        snapshot(files, state.getCourses());
        return new StudyState(state.getTodos(), courses, state.getExams(), state.getConfig(),
                state.getReady(), state.getSent(), state.getArmedKeys(), state.getAlarmTimes());
    }

    static void snapshot(File files, List<Course> courses) throws IOException {
        File directory = new File(files, "course-dedup-backups");
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Course backup directory unavailable");
        File backup = File.createTempFile("courses-before-dedup-", ".bin", directory);
        try {
            try (FileOutputStream stream = new FileOutputStream(backup);
                 DataOutputStream out = new DataOutputStream(stream)) {
                out.writeInt(0x43445531); out.writeInt(courses.size());
                for (Course course : courses) {
                    out.writeUTF(course.getId()); out.writeUTF(course.getName());
                    out.writeUTF(course.getTeacher()); out.writeUTF(course.getRoom());
                    out.writeUTF(course.getDay().name()); out.writeInt(course.getSlot());
                    out.writeInt(course.getFromWeek()); out.writeInt(course.getToWeek());
                    out.writeBoolean(course.getCustom() != null);
                    if (course.getCustom() != null) {
                        out.writeUTF(course.getCustom().getStart().toString());
                        out.writeUTF(course.getCustom().getEnd().toString());
                    }
                    out.writeBoolean(course.getSample());
                }
                out.flush(); stream.getFD().sync();
            }
            try (DataInputStream in = new DataInputStream(new FileInputStream(backup))) {
                if (in.readInt() != 0x43445531 || in.readInt() != courses.size()) throw new IOException("Course backup verification failed");
                for (Course course : courses) {
                    if (!in.readUTF().equals(course.getId()) || !in.readUTF().equals(course.getName())
                            || !in.readUTF().equals(course.getTeacher()) || !in.readUTF().equals(course.getRoom())
                            || !in.readUTF().equals(course.getDay().name()) || in.readInt() != course.getSlot()
                            || in.readInt() != course.getFromWeek() || in.readInt() != course.getToWeek())
                        throw new IOException("Course backup verification failed");
                    boolean custom = in.readBoolean();
                    if (custom != (course.getCustom() != null)) throw new IOException("Course backup verification failed");
                    if (custom && (!in.readUTF().equals(course.getCustom().getStart().toString())
                            || !in.readUTF().equals(course.getCustom().getEnd().toString())))
                        throw new IOException("Course backup verification failed");
                    if (in.readBoolean() != course.getSample()) throw new IOException("Course backup verification failed");
                }
                if (in.read() != -1) throw new IOException("Course backup verification failed");
            }
        } catch (IOException failure) {
            if (!backup.delete()) backup.deleteOnExit();
            throw failure;
        }
    }
}
