.class public final Lcom/dayu/xueyetixing/ReminderEngine;
.super Ljava/lang/Object;
.source "ReminderEngine.kt"


# annotations
.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nReminderEngine.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ReminderEngine.kt\ncom/dayu/xueyetixing/ReminderEngine\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 PeriodicWorkRequest.kt\nandroidx/work/PeriodicWorkRequestKt\n+ 4 OneTimeWorkRequest.kt\nandroidx/work/OneTimeWorkRequestKt\n+ 5 Data.kt\nandroidx/work/DataKt\n+ 6 Mutex.kt\nkotlinx/coroutines/sync/MutexKt\n*L\n1#1,151:1\n1549#2:152\n1620#2,3:153\n2624#2,3:171\n1360#2:174\n1446#2,5:175\n1620#2,3:180\n766#2:183\n857#2,2:184\n1620#2,3:186\n1855#2,2:189\n1855#2,2:191\n272#3:156\n100#4:157\n31#5,5:158\n120#6,8:163\n129#6:193\n*S KotlinDebug\n*F\n+ 1 ReminderEngine.kt\ncom/dayu/xueyetixing/ReminderEngine\n*L\n34#1:152\n34#1:153,3\n100#1:171,3\n105#1:174\n105#1:175,5\n106#1:180,3\n114#1:183\n114#1:184,2\n115#1:186,3\n116#1:189,2\n122#1:191,2\n42#1:156\n70#1:157\n71#1:158,5\n91#1:163,8\n91#1:193\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000p\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\u0008\u0002\n\u0002\u0010\u000e\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\u0008\u0002\n\u0002\u0010\u0008\n\u0002\u0008\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0008\u0008\u00c7\u0002\u0018\u00002\u00020\u0001B\u0007\u0008\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0015J\u001e\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ*\u0010\u001c\u001a\u0004\u0018\u00010\u001d2\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020\u00042\u0006\u0010!\u001a\u00020\"H\u0002J \u0010#\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020\'H\u0002J\u000e\u0010(\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u0015J\u000e\u0010)\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u0015J\"\u0010*\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u001e\u001a\u00020\u001f2\u0008\u0008\u0002\u0010 \u001a\u00020\u0004H\u0002J\u000e\u0010+\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u0015J \u0010,\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u00152\u0008\u0008\u0002\u0010-\u001a\u00020\u001fH\u0086@\u00a2\u0006\u0002\u0010.R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u0008\u0012\u0004\u0012\u00020\t0\u0008X\u0080\u0004\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\n\u0010\u000bR\u000e\u0010\u000c\u001a\u00020\rX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u00020\u000fX\u0080\u0004\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u0010\u0010\u0011\u00a8\u0006/"
    }
    d2 = {
        "Lcom/dayu/xueyetixing/ReminderEngine;",
        "",
        "()V",
        "FIRE",
        "",
        "PERIODIC",
        "TEST",
        "channels",
        "Lkotlin/enums/EnumEntries;",
        "Lcom/dayu/xueyetixing/ReminderType;",
        "getChannels$app_debug",
        "()Lkotlin/enums/EnumEntries;",
        "mutex",
        "Lkotlinx/coroutines/sync/Mutex;",
        "scope",
        "Lkotlinx/coroutines/CoroutineScope;",
        "getScope$app_debug",
        "()Lkotlinx/coroutines/CoroutineScope;",
        "exact",
        "",
        "context",
        "Landroid/content/Context;",
        "onReceive",
        "",
        "intent",
        "Landroid/content/Intent;",
        "pending",
        "Landroid/content/BroadcastReceiver$PendingResult;",
        "operation",
        "Landroid/app/PendingIntent;",
        "epoch",
        "",
        "action",
        "flags",
        "",
        "post",
        "r",
        "Lcom/dayu/xueyetixing/Reminder;",
        "message",
        "Lcom/dayu/xueyetixing/Message;",
        "prepare",
        "refresh",
        "schedule",
        "scheduleTest",
        "tick",
        "testEpoch",
        "(Landroid/content/Context;JLkotlin/coroutines/Continuation;)Ljava/lang/Object;",
        "app_debug"
    }
    k = 0x1
    mv = {
        0x1,
        0x9,
        0x0
    }
    xi = 0x30
.end annotation


# static fields
.field public static final $stable:I

.field private static final FIRE:Ljava/lang/String; = "com.dayu.xueyetixing.FIRE_REMINDER"

.field public static final INSTANCE:Lcom/dayu/xueyetixing/ReminderEngine;

.field private static final PERIODIC:Ljava/lang/String; = "study-reminder-reconcile"

.field private static final TEST:Ljava/lang/String; = "com.dayu.xueyetixing.TEST_REMINDER"

.field private static final channels:Lkotlin/enums/EnumEntries;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlin/enums/EnumEntries<",
            "Lcom/dayu/xueyetixing/ReminderType;",
            ">;"
        }
    .end annotation
.end field

.field private static final mutex:Lkotlinx/coroutines/sync/Mutex;

.field private static final scope:Lkotlinx/coroutines/CoroutineScope;


# direct methods
.method static constructor <clinit>()V
    .registers 3

    new-instance v0, Lcom/dayu/xueyetixing/ReminderEngine;

    invoke-direct {v0}, Lcom/dayu/xueyetixing/ReminderEngine;-><init>()V

    sput-object v0, Lcom/dayu/xueyetixing/ReminderEngine;->INSTANCE:Lcom/dayu/xueyetixing/ReminderEngine;

    .line 24
    const/4 v0, 0x0

    const/4 v1, 0x1

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Lkotlinx/coroutines/sync/MutexKt;->Mutex$default(ZILjava/lang/Object;)Lkotlinx/coroutines/sync/Mutex;

    move-result-object v0

    sput-object v0, Lcom/dayu/xueyetixing/ReminderEngine;->mutex:Lkotlinx/coroutines/sync/Mutex;

    .line 25
    invoke-static {v2, v1, v2}, Lkotlinx/coroutines/SupervisorKt;->SupervisorJob$default(Lkotlinx/coroutines/Job;ILjava/lang/Object;)Lkotlinx/coroutines/CompletableJob;

    move-result-object v0

    invoke-static {}, Lkotlinx/coroutines/Dispatchers;->getIO()Lkotlinx/coroutines/CoroutineDispatcher;

    move-result-object v1

    check-cast v1, Lkotlin/coroutines/CoroutineContext;

    invoke-interface {v0, v1}, Lkotlinx/coroutines/CompletableJob;->plus(Lkotlin/coroutines/CoroutineContext;)Lkotlin/coroutines/CoroutineContext;

    move-result-object v0

    invoke-static {v0}, Lkotlinx/coroutines/CoroutineScopeKt;->CoroutineScope(Lkotlin/coroutines/CoroutineContext;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v0

    sput-object v0, Lcom/dayu/xueyetixing/ReminderEngine;->scope:Lkotlinx/coroutines/CoroutineScope;

    .line 26
    invoke-static {}, Lcom/dayu/xueyetixing/ReminderType;->getEntries()Lkotlin/enums/EnumEntries;

    move-result-object v0

    sput-object v0, Lcom/dayu/xueyetixing/ReminderEngine;->channels:Lkotlin/enums/EnumEntries;

    const/16 v0, 0x8

    sput v0, Lcom/dayu/xueyetixing/ReminderEngine;->$stable:I

    return-void
.end method

.method private constructor <init>()V
    .registers 1

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private final operation(Landroid/content/Context;JLjava/lang/String;I)Landroid/app/PendingIntent;
    .registers 9
    .param p1, "context"    # Landroid/content/Context;
    .param p2, "epoch"    # J
    .param p4, "action"    # Ljava/lang/String;
    .param p5, "flags"    # I

    .line 51
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lcom/dayu/xueyetixing/ReminderReceiver;

    invoke-direct {v0, p1, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {v0, p4}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    .line 52
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "xueye://alarm/"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p2, p3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    move-result-object v0

    const/high16 v1, 0x4000000

    or-int/2addr v1, p5

    .line 51
    const/4 v2, 0x0

    invoke-static {p1, v2, v0, v1}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v0

    .line 52
    return-object v0
.end method

.method private final post(Landroid/content/Context;Lcom/dayu/xueyetixing/Reminder;Lcom/dayu/xueyetixing/Message;)Z
    .registers 12
    .param p1, "context"    # Landroid/content/Context;
    .param p2, "r"    # Lcom/dayu/xueyetixing/Reminder;
    .param p3, "message"    # Lcom/dayu/xueyetixing/Message;

    .line 75
    const-class v0, Landroid/app/NotificationManager;

    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/NotificationManager;

    .line 76
    .local v0, "nm":Landroid/app/NotificationManager;
    invoke-virtual {v0}, Landroid/app/NotificationManager;->areNotificationsEnabled()Z

    move-result v1

    const/4 v2, 0x0

    if-eqz v1, :cond_116

    invoke-virtual {p2}, Lcom/dayu/xueyetixing/Reminder;->getType()Lcom/dayu/xueyetixing/ReminderType;

    move-result-object v1

    const-string v1, "EVENT"

    invoke-virtual {v0, v1}, Landroid/app/NotificationManager;->getNotificationChannel(Ljava/lang/String;)Landroid/app/NotificationChannel;

    move-result-object v1

    const/4 v3, 0x1

    if-eqz v1, :cond_26

    invoke-virtual {v1}, Landroid/app/NotificationChannel;->getImportance()I

    move-result v1

    if-nez v1, :cond_26

    move v1, v3

    goto :goto_27

    :cond_26
    move v1, v2

    :goto_27
    if-eqz v1, :cond_2b

    goto/16 :goto_116

    .line 77
    :cond_2b
    invoke-virtual {p2}, Lcom/dayu/xueyetixing/Reminder;->getType()Lcom/dayu/xueyetixing/ReminderType;

    move-result-object v1

    sget-object v4, Lcom/dayu/xueyetixing/ReminderType;->EVENT:Lcom/dayu/xueyetixing/ReminderType;

    if-ne v1, v4, :cond_4b

    invoke-virtual {p2}, Lcom/dayu/xueyetixing/Reminder;->getTarget()Ljava/lang/String;

    move-result-object v1

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "todo/"

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    goto :goto_4d

    :cond_4b
    const-string v1, "today"

    .line 78
    .local v1, "route":Ljava/lang/String;
    :goto_4d
    new-instance v4, Landroid/content/Intent;

    const-class v5, Lcom/dayu/xueyetixing/MainActivity;

    invoke-direct {v4, p1, v5}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 79
    const-string v5, "android.intent.action.VIEW"

    invoke-virtual {v4, v5}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v4

    invoke-virtual {p2}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v5

    invoke-static {v5}, Landroid/net/Uri;->encode(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    const-string v7, "xueye://open/"

    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    const-string v7, "?key="

    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-static {v5}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v5

    invoke-virtual {v4, v5}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    move-result-object v4

    .line 80
    const/high16 v5, 0x24000000

    invoke-virtual {v4, v5}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    move-result-object v4

    .line 78
    const/high16 v5, 0x4000000

    invoke-static {p1, v2, v4, v5}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v4

    .line 81
    .local v4, "content":Landroid/app/PendingIntent;
    new-instance v5, Landroid/app/Notification$Builder;

    invoke-virtual {p2}, Lcom/dayu/xueyetixing/Reminder;->getType()Lcom/dayu/xueyetixing/ReminderType;

    move-result-object v6

    const-string v6, "EVENT"

    invoke-direct {v5, p1, v6}, Landroid/app/Notification$Builder;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    .line 82
    sget v6, Lcom/dayu/xueyetixing/R$drawable;->ic_reminder:I

    invoke-virtual {v5, v6}, Landroid/app/Notification$Builder;->setSmallIcon(I)Landroid/app/Notification$Builder;

    move-result-object v5

    invoke-virtual {p3}, Lcom/dayu/xueyetixing/Message;->getTitle()Ljava/lang/String;

    move-result-object v6

    check-cast v6, Ljava/lang/CharSequence;

    invoke-virtual {v5, v6}, Landroid/app/Notification$Builder;->setContentTitle(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object v5

    .line 83
    invoke-virtual {p3}, Lcom/dayu/xueyetixing/Message;->getBody()Ljava/lang/String;

    move-result-object v6

    check-cast v6, Ljava/lang/CharSequence;

    invoke-static {v6}, Lkotlin/text/StringsKt;->lineSequence(Ljava/lang/CharSequence;)Lkotlin/sequences/Sequence;

    move-result-object v6

    invoke-static {v6}, Lkotlin/sequences/SequencesKt;->firstOrNull(Lkotlin/sequences/Sequence;)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/String;

    if-nez v6, :cond_c4

    const-string v6, ""

    :cond_c4
    check-cast v6, Ljava/lang/CharSequence;

    invoke-virtual {v5, v6}, Landroid/app/Notification$Builder;->setContentText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object v5

    .line 84
    new-instance v6, Landroid/app/Notification$BigTextStyle;

    invoke-direct {v6}, Landroid/app/Notification$BigTextStyle;-><init>()V

    invoke-virtual {p3}, Lcom/dayu/xueyetixing/Message;->getBody()Ljava/lang/String;

    move-result-object v7

    check-cast v7, Ljava/lang/CharSequence;

    invoke-virtual {v6, v7}, Landroid/app/Notification$BigTextStyle;->bigText(Ljava/lang/CharSequence;)Landroid/app/Notification$BigTextStyle;

    move-result-object v6

    check-cast v6, Landroid/app/Notification$Style;

    invoke-virtual {v5, v6}, Landroid/app/Notification$Builder;->setStyle(Landroid/app/Notification$Style;)Landroid/app/Notification$Builder;

    move-result-object v5

    .line 85
    const-string v6, "reminder"

    invoke-virtual {v5, v6}, Landroid/app/Notification$Builder;->setCategory(Ljava/lang/String;)Landroid/app/Notification$Builder;

    move-result-object v5

    invoke-virtual {v5, v2}, Landroid/app/Notification$Builder;->setVisibility(I)Landroid/app/Notification$Builder;

    move-result-object v5

    .line 86
    invoke-virtual {p2}, Lcom/dayu/xueyetixing/Reminder;->getEpoch()J

    move-result-wide v6

    invoke-virtual {v5, v6, v7}, Landroid/app/Notification$Builder;->setWhen(J)Landroid/app/Notification$Builder;

    move-result-object v5

    invoke-virtual {v5, v3}, Landroid/app/Notification$Builder;->setShowWhen(Z)Landroid/app/Notification$Builder;

    move-result-object v5

    invoke-virtual {v5, v3}, Landroid/app/Notification$Builder;->setOnlyAlertOnce(Z)Landroid/app/Notification$Builder;

    move-result-object v5

    invoke-virtual {v5, v3}, Landroid/app/Notification$Builder;->setAutoCancel(Z)Landroid/app/Notification$Builder;

    move-result-object v5

    .line 87
    invoke-virtual {v5, v4}, Landroid/app/Notification$Builder;->setContentIntent(Landroid/app/PendingIntent;)Landroid/app/Notification$Builder;

    move-result-object v5

    invoke-virtual {v5}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    move-result-object v5

    const-string v6, "build(...)"

    invoke-static {v5, v6}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    .line 81
    nop

    .line 88
    .local v5, "notification":Landroid/app/Notification;
    :try_start_10b
    invoke-virtual {p2}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v0, v6, v3, v5}, Landroid/app/NotificationManager;->notify(Ljava/lang/String;ILandroid/app/Notification;)V
    :try_end_112
    .catch Ljava/lang/SecurityException; {:try_start_10b .. :try_end_112} :catch_114

    move v2, v3

    goto :goto_115

    :catch_114
    move-exception v3

    :goto_115
    return v2

    .line 76
    .end local v1    # "route":Ljava/lang/String;
    .end local v4    # "content":Landroid/app/PendingIntent;
    .end local v5    # "notification":Landroid/app/Notification;
    :cond_116
    :goto_116
    return v2
.end method

.method private final schedule(Landroid/content/Context;JLjava/lang/String;)V
    .registers 12
    .param p1, "context"    # Landroid/content/Context;
    .param p2, "epoch"    # J
    .param p4, "action"    # Ljava/lang/String;

    .line 55
    const-class v0, Landroid/app/AlarmManager;

    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/AlarmManager;

    .line 56
    .local v0, "manager":Landroid/app/AlarmManager;
    const/high16 v6, 0x8000000

    move-object v1, p0

    move-object v2, p1

    move-wide v3, p2

    move-object v5, p4

    invoke-direct/range {v1 .. v6}, Lcom/dayu/xueyetixing/ReminderEngine;->operation(Landroid/content/Context;JLjava/lang/String;I)Landroid/app/PendingIntent;

    move-result-object v1

    if-eqz v1, :cond_25

    .line 57
    .local v1, "intent":Landroid/app/PendingIntent;
    invoke-virtual {p0, p1}, Lcom/dayu/xueyetixing/ReminderEngine;->exact(Landroid/content/Context;)Z

    move-result v2

    const/4 v3, 0x0

    if-eqz v2, :cond_21

    .line 58
    nop

    .line 59
    :try_start_1c
    invoke-virtual {v0, v3, p2, p3, v1}, Landroid/app/AlarmManager;->setExactAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V
    :try_end_1f
    .catch Ljava/lang/SecurityException; {:try_start_1c .. :try_end_1f} :catch_20

    .line 60
    return-void

    .line 61
    :catch_20
    move-exception v2

    .line 63
    :cond_21
    invoke-virtual {v0, v3, p2, p3, v1}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V

    .line 64
    return-void

    .line 56
    .end local v1    # "intent":Landroid/app/PendingIntent;
    :cond_25
    new-instance v1, Ljava/lang/IllegalArgumentException;

    const-string v2, "Required value was null."

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-direct {v1, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v1
.end method

.method static synthetic schedule$default(Lcom/dayu/xueyetixing/ReminderEngine;Landroid/content/Context;JLjava/lang/String;ILjava/lang/Object;)V
    .registers 7

    .line 54
    and-int/lit8 p5, p5, 0x4

    if-eqz p5, :cond_6

    const-string p4, "com.dayu.xueyetixing.FIRE_REMINDER"

    :cond_6
    invoke-direct {p0, p1, p2, p3, p4}, Lcom/dayu/xueyetixing/ReminderEngine;->schedule(Landroid/content/Context;JLjava/lang/String;)V

    return-void
.end method

.method public static synthetic tick$default(Lcom/dayu/xueyetixing/ReminderEngine;Landroid/content/Context;JLkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;
    .registers 7

    .line 91
    and-int/lit8 p5, p5, 0x2

    if-eqz p5, :cond_6

    const-wide/16 p2, 0x0

    :cond_6
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/dayu/xueyetixing/ReminderEngine;->tick(Landroid/content/Context;JLkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object p0

    return-object p0
.end method


# virtual methods
.method public final exact(Landroid/content/Context;)Z
    .registers 4
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1f

    if-lt v0, v1, :cond_1c

    .line 28
    const-class v0, Landroid/app/AlarmManager;

    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/AlarmManager;

    invoke-virtual {v0}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v0

    if-eqz v0, :cond_1a

    goto :goto_1c

    :cond_1a
    const/4 v0, 0x0

    goto :goto_1d

    :cond_1c
    :goto_1c
    const/4 v0, 0x1

    :goto_1d
    return v0
.end method

.method public final getChannels$app_debug()Lkotlin/enums/EnumEntries;
    .registers 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlin/enums/EnumEntries<",
            "Lcom/dayu/xueyetixing/ReminderType;",
            ">;"
        }
    .end annotation

    .line 26
    sget-object v0, Lcom/dayu/xueyetixing/ReminderEngine;->channels:Lkotlin/enums/EnumEntries;

    return-object v0
.end method

.method public final getScope$app_debug()Lkotlinx/coroutines/CoroutineScope;
    .registers 2

    .line 25
    sget-object v0, Lcom/dayu/xueyetixing/ReminderEngine;->scope:Lkotlinx/coroutines/CoroutineScope;

    return-object v0
.end method

.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;Landroid/content/BroadcastReceiver$PendingResult;)V
    .registers 20
    .param p1, "context"    # Landroid/content/Context;
    .param p2, "intent"    # Landroid/content/Intent;
    .param p3, "pending"    # Landroid/content/BroadcastReceiver$PendingResult;

    const-string v0, "context"

    move-object/from16 v7, p1

    invoke-static {v7, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "intent"

    move-object/from16 v8, p2

    invoke-static {v8, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "pending"

    move-object/from16 v9, p3

    invoke-static {v9, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 127
    invoke-virtual/range {p2 .. p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    move-result-object v0

    const-string v1, "com.dayu.xueyetixing.TEST_REMINDER"

    invoke-static {v0, v1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v0

    const-wide/16 v1, 0x0

    if-eqz v0, :cond_3b

    invoke-virtual/range {p2 .. p2}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    move-result-object v0

    if-eqz v0, :cond_3b

    invoke-virtual {v0}, Landroid/net/Uri;->getLastPathSegment()Ljava/lang/String;

    move-result-object v0

    if-eqz v0, :cond_3b

    invoke-static {v0}, Lkotlin/text/StringsKt;->toLongOrNull(Ljava/lang/String;)Ljava/lang/Long;

    move-result-object v0

    if-eqz v0, :cond_3b

    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    move-result-wide v0

    move-wide v3, v0

    goto :goto_3c

    :cond_3b
    move-wide v3, v1

    .line 128
    .local v3, "test":J
    :goto_3c
    sget-object v10, Lcom/dayu/xueyetixing/ReminderEngine;->scope:Lkotlinx/coroutines/CoroutineScope;

    new-instance v0, Lcom/dayu/xueyetixing/ReminderEngine$onReceive$1;

    const/4 v6, 0x0

    move-object v1, v0

    move-object/from16 v2, p1

    move-object/from16 v5, p3

    invoke-direct/range {v1 .. v6}, Lcom/dayu/xueyetixing/ReminderEngine$onReceive$1;-><init>(Landroid/content/Context;JLandroid/content/BroadcastReceiver$PendingResult;Lkotlin/coroutines/Continuation;)V

    move-object v13, v0

    check-cast v13, Lkotlin/jvm/functions/Function2;

    const/4 v14, 0x3

    const/4 v15, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    invoke-static/range {v10 .. v15}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 137
    return-void
.end method

.method public final prepare(Landroid/content/Context;)V
    .locals 7
    invoke-static {p1}, Lcom/dayu/xueyetixing/NotificationAccess;->prepare(Landroid/content/Context;)V
    invoke-static {p1}, Landroidx/work/WorkManager;->getInstance(Landroid/content/Context;)Landroidx/work/WorkManager;
    move-result-object v0
    sget-object v1, Landroidx/work/ExistingPeriodicWorkPolicy;->KEEP:Landroidx/work/ExistingPeriodicWorkPolicy;
    new-instance v2, Landroidx/work/PeriodicWorkRequest$Builder;
    const-class v3, Lcom/dayu/xueyetixing/ReminderWorker;
    const-wide/16 v4, 0xf
    sget-object v6, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;
    invoke-direct {v2, v3, v4, v5, v6}, Landroidx/work/PeriodicWorkRequest$Builder;-><init>(Ljava/lang/Class;JLjava/util/concurrent/TimeUnit;)V
    invoke-virtual {v2}, Landroidx/work/PeriodicWorkRequest$Builder;->build()Landroidx/work/WorkRequest;
    move-result-object v2
    check-cast v2, Landroidx/work/PeriodicWorkRequest;
    const-string v3, "study-reminder-reconcile"
    invoke-virtual {v0, v3, v1, v2}, Landroidx/work/WorkManager;->enqueueUniquePeriodicWork(Ljava/lang/String;Landroidx/work/ExistingPeriodicWorkPolicy;Landroidx/work/PeriodicWorkRequest;)Landroidx/work/Operation;
    return-void
.end method

.method public final refresh(Landroid/content/Context;)V
    .registers 9
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object v0

    .line 47
    .local v0, "app":Landroid/content/Context;
    sget-object v1, Lcom/dayu/xueyetixing/ReminderEngine;->scope:Lkotlinx/coroutines/CoroutineScope;

    new-instance v2, Lcom/dayu/xueyetixing/ReminderEngine$refresh$1;

    const/4 v3, 0x0

    invoke-direct {v2, v0, v3}, Lcom/dayu/xueyetixing/ReminderEngine$refresh$1;-><init>(Landroid/content/Context;Lkotlin/coroutines/Continuation;)V

    move-object v4, v2

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v2, 0x0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 48
    return-void
.end method

.method public final scheduleTest(Landroid/content/Context;)V
    .registers 14
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 67
    invoke-virtual {p0, p1}, Lcom/dayu/xueyetixing/ReminderEngine;->prepare(Landroid/content/Context;)V

    .line 68
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    const/16 v2, 0x3a98

    int-to-long v2, v2

    add-long/2addr v0, v2

    .line 69
    .local v0, "time":J
    const-string v2, "com.dayu.xueyetixing.TEST_REMINDER"

    invoke-direct {p0, p1, v0, v1, v2}, Lcom/dayu/xueyetixing/ReminderEngine;->schedule(Landroid/content/Context;JLjava/lang/String;)V

    .line 70
    invoke-static {p1}, Landroidx/work/WorkManager;->getInstance(Landroid/content/Context;)Landroidx/work/WorkManager;

    move-result-object v2

    const/4 v3, 0x0

    .line 157
    .local v3, "$i$f$OneTimeWorkRequestBuilder":I
    new-instance v4, Landroidx/work/OneTimeWorkRequest$Builder;

    const-class v5, Lcom/dayu/xueyetixing/ReminderWorker;

    invoke-direct {v4, v5}, Landroidx/work/OneTimeWorkRequest$Builder;-><init>(Ljava/lang/Class;)V

    .line 71
    .end local v3    # "$i$f$OneTimeWorkRequestBuilder":I
    const-wide/16 v5, 0x2d

    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    invoke-virtual {v4, v5, v6, v3}, Landroidx/work/OneTimeWorkRequest$Builder;->setInitialDelay(JLjava/util/concurrent/TimeUnit;)Landroidx/work/WorkRequest$Builder;

    move-result-object v3

    check-cast v3, Landroidx/work/OneTimeWorkRequest$Builder;

    const/4 v4, 0x1

    new-array v4, v4, [Lkotlin/Pair;

    const-string v5, "test"

    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v6

    invoke-static {v5, v6}, Lkotlin/TuplesKt;->to(Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Pair;

    move-result-object v5

    const/4 v6, 0x0

    aput-object v5, v4, v6

    .local v4, "pairs$iv":[Lkotlin/Pair;
    const/4 v5, 0x0

    .line 158
    .local v5, "$i$f$workDataOf":I
    new-instance v7, Landroidx/work/Data$Builder;

    invoke-direct {v7}, Landroidx/work/Data$Builder;-><init>()V

    .line 159
    .local v7, "dataBuilder$iv":Landroidx/work/Data$Builder;
    array-length v8, v4

    :goto_42
    if-ge v6, v8, :cond_56

    aget-object v9, v4, v6

    .line 160
    .local v9, "pair$iv":Lkotlin/Pair;
    invoke-virtual {v9}, Lkotlin/Pair;->getFirst()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/lang/String;

    invoke-virtual {v9}, Lkotlin/Pair;->getSecond()Ljava/lang/Object;

    move-result-object v11

    invoke-virtual {v7, v10, v11}, Landroidx/work/Data$Builder;->put(Ljava/lang/String;Ljava/lang/Object;)Landroidx/work/Data$Builder;

    .line 159
    .end local v9    # "pair$iv":Lkotlin/Pair;
    add-int/lit8 v6, v6, 0x1

    goto :goto_42

    .line 162
    :cond_56
    invoke-virtual {v7}, Landroidx/work/Data$Builder;->build()Landroidx/work/Data;

    move-result-object v6

    const-string v8, "dataBuilder.build()"

    invoke-static {v6, v8}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .end local v4    # "pairs$iv":[Lkotlin/Pair;
    .end local v5    # "$i$f$workDataOf":I
    .end local v7    # "dataBuilder$iv":Landroidx/work/Data$Builder;
    invoke-virtual {v3, v6}, Landroidx/work/OneTimeWorkRequest$Builder;->setInputData(Landroidx/work/Data;)Landroidx/work/WorkRequest$Builder;

    move-result-object v3

    check-cast v3, Landroidx/work/OneTimeWorkRequest$Builder;

    invoke-virtual {v3}, Landroidx/work/OneTimeWorkRequest$Builder;->build()Landroidx/work/WorkRequest;

    move-result-object v3

    .line 70
    invoke-virtual {v2, v3}, Landroidx/work/WorkManager;->enqueue(Landroidx/work/WorkRequest;)Landroidx/work/Operation;

    .line 72
    return-void
.end method

.method public final tick(Landroid/content/Context;JLkotlin/coroutines/Continuation;)Ljava/lang/Object;
    .registers 32
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/content/Context;",
            "J",
            "Lkotlin/coroutines/Continuation<",
            "-",
            "Lkotlin/Unit;",
            ">;)",
            "Ljava/lang/Object;"
        }
    .end annotation

    move-object/from16 v0, p4

    instance-of v1, v0, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;

    if-eqz v1, :cond_19

    move-object v1, v0

    check-cast v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;

    iget v2, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    const/high16 v3, -0x80000000

    and-int/2addr v2, v3

    if-eqz v2, :cond_19

    iget v0, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    sub-int/2addr v0, v3

    iput v0, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    move-object v0, v1

    move-object/from16 v2, p0

    goto :goto_21

    :cond_19
    new-instance v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;

    move-object/from16 v2, p0

    invoke-direct {v1, v2, v0}, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;-><init>(Lcom/dayu/xueyetixing/ReminderEngine;Lkotlin/coroutines/Continuation;)V

    move-object v0, v1

    .local v1, "$continuation":Lkotlin/coroutines/Continuation;
    :goto_21
    iget-object v3, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->result:Ljava/lang/Object;

    .local v3, "$result":Ljava/lang/Object;
    invoke-static {}, Lkotlin/coroutines/intrinsics/IntrinsicsKt;->getCOROUTINE_SUSPENDED()Ljava/lang/Object;

    move-result-object v0

    .line 91
    iget v4, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    packed-switch v4, :pswitch_data_500

    move-object/from16 v20, v1

    .end local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .end local v3    # "$result":Ljava/lang/Object;
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .restart local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .restart local v3    # "$result":Ljava/lang/Object;
    :pswitch_36
    const/4 v4, 0x0

    .local v4, "$i$f$withLock":I
    const/4 v0, 0x0

    .local v0, "$i$a$-withLock$default-ReminderEngine$tick$2":I
    const/4 v5, 0x0

    .local v5, "owner$iv":Ljava/lang/Object;
    iget-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    check-cast v6, Lkotlinx/coroutines/sync/Mutex;

    .local v6, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    :try_start_3d
    invoke-static {v3}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V
    :try_end_40
    .catchall {:try_start_3d .. :try_end_40} :catchall_42

    goto/16 :goto_4bf

    .line 193
    .end local v0    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    :catchall_42
    move-exception v0

    goto/16 :goto_4fc

    .line 91
    .end local v4    # "$i$f$withLock":I
    .end local v5    # "owner$iv":Ljava/lang/Object;
    .end local v6    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    :pswitch_45
    const/4 v4, 0x0

    .restart local v4    # "$i$f$withLock":I
    const/4 v7, 0x0

    .local v7, "$i$a$-withLock$default-ReminderEngine$tick$2":I
    iget-object v8, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$8:Ljava/lang/Object;

    check-cast v8, Ljava/util/Iterator;

    iget-object v9, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$7:Ljava/lang/Object;

    check-cast v9, Ljava/util/Set;

    .local v9, "retry":Ljava/util/Set;
    iget-object v10, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$6:Ljava/lang/Object;

    check-cast v10, Ljava/util/HashSet;

    .local v10, "sent":Ljava/util/HashSet;
    iget-object v11, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$5:Ljava/lang/Object;

    check-cast v11, Ljava/util/List;

    .local v11, "plan":Ljava/util/List;
    iget-object v12, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$4:Ljava/lang/Object;

    check-cast v12, Ljava/time/LocalDateTime;

    .local v12, "now":Ljava/time/LocalDateTime;
    iget-object v13, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$3:Ljava/lang/Object;

    check-cast v13, Lcom/dayu/xueyetixing/StudyState;

    .local v13, "state":Lcom/dayu/xueyetixing/StudyState;
    iget-object v14, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$2:Ljava/lang/Object;

    check-cast v14, Lcom/dayu/xueyetixing/Store;

    .local v14, "store":Lcom/dayu/xueyetixing/Store;
    const/4 v15, 0x0

    .local v15, "owner$iv":Ljava/lang/Object;
    iget-object v5, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    check-cast v5, Lkotlinx/coroutines/sync/Mutex;

    .local v5, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    iget-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    check-cast v6, Landroid/content/Context;

    .local v6, "context":Landroid/content/Context;
    :try_start_6c
    invoke-static {v3}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V
    :try_end_6f
    .catchall {:try_start_6c .. :try_end_6f} :catchall_78

    move-object v2, v5

    move-object v5, v15

    move-object/from16 v25, v11

    move v11, v7

    move-object/from16 v7, v25

    goto/16 :goto_36c

    .line 193
    .end local v6    # "context":Landroid/content/Context;
    .end local v7    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local v9    # "retry":Ljava/util/Set;
    .end local v10    # "sent":Ljava/util/HashSet;
    .end local v11    # "plan":Ljava/util/List;
    .end local v12    # "now":Ljava/time/LocalDateTime;
    .end local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .end local v14    # "store":Lcom/dayu/xueyetixing/Store;
    :catchall_78
    move-exception v0

    move-object v6, v5

    move-object v5, v15

    goto/16 :goto_4fc

    .line 91
    .end local v4    # "$i$f$withLock":I
    .end local v5    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local v15    # "owner$iv":Ljava/lang/Object;
    :pswitch_7d
    const/4 v4, 0x0

    .restart local v4    # "$i$f$withLock":I
    const/4 v5, 0x0

    .local v5, "$i$a$-withLock$default-ReminderEngine$tick$2":I
    iget-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$4:Ljava/lang/Object;

    check-cast v6, Ljava/time/LocalDateTime;

    .local v6, "now":Ljava/time/LocalDateTime;
    iget-object v7, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$3:Ljava/lang/Object;

    check-cast v7, Lcom/dayu/xueyetixing/StudyState;

    .local v7, "state":Lcom/dayu/xueyetixing/StudyState;
    iget-object v8, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$2:Ljava/lang/Object;

    check-cast v8, Lcom/dayu/xueyetixing/Store;

    .local v8, "store":Lcom/dayu/xueyetixing/Store;
    const/4 v9, 0x0

    .local v9, "owner$iv":Ljava/lang/Object;
    iget-object v10, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    check-cast v10, Lkotlinx/coroutines/sync/Mutex;

    .local v10, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    iget-object v11, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    check-cast v11, Landroid/content/Context;

    .local v11, "context":Landroid/content/Context;
    :try_start_94
    invoke-static {v3}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V
    :try_end_97
    .catchall {:try_start_94 .. :try_end_97} :catchall_bb

    move-object v2, v10

    move-object v10, v3

    goto/16 :goto_1f5

    .end local v4    # "$i$f$withLock":I
    .end local v5    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local v6    # "now":Ljava/time/LocalDateTime;
    .end local v7    # "state":Lcom/dayu/xueyetixing/StudyState;
    .end local v8    # "store":Lcom/dayu/xueyetixing/Store;
    .end local v9    # "owner$iv":Ljava/lang/Object;
    .end local v10    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local v11    # "context":Landroid/content/Context;
    :pswitch_9b
    const/4 v4, 0x0

    .restart local v4    # "$i$f$withLock":I
    const/4 v5, 0x0

    .restart local v5    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    iget-wide v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->J$0:J

    .local v6, "testEpoch":J
    iget-object v8, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$2:Ljava/lang/Object;

    check-cast v8, Lcom/dayu/xueyetixing/Store;

    .restart local v8    # "store":Lcom/dayu/xueyetixing/Store;
    const/4 v9, 0x0

    .restart local v9    # "owner$iv":Ljava/lang/Object;
    iget-object v10, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    check-cast v10, Lkotlinx/coroutines/sync/Mutex;

    .restart local v10    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    iget-object v11, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    check-cast v11, Landroid/content/Context;

    .restart local v11    # "context":Landroid/content/Context;
    :try_start_ac
    invoke-static {v3}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V
    :try_end_af
    .catchall {:try_start_ac .. :try_end_af} :catchall_bb

    move-object v13, v3

    move-object v12, v8

    move-object v8, v10

    const/4 v10, 0x1

    move-object/from16 v25, v11

    move v11, v5

    move-object v5, v9

    move-object/from16 v9, v25

    goto/16 :goto_120

    .line 193
    .end local v5    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local v6    # "testEpoch":J
    .end local v8    # "store":Lcom/dayu/xueyetixing/Store;
    .end local v11    # "context":Landroid/content/Context;
    :catchall_bb
    move-exception v0

    move-object v5, v9

    move-object v6, v10

    goto/16 :goto_4fc

    .line 91
    .end local v4    # "$i$f$withLock":I
    .end local v9    # "owner$iv":Ljava/lang/Object;
    .end local v10    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    :pswitch_c0
    const/4 v4, 0x0

    .restart local v4    # "$i$f$withLock":I
    iget-wide v5, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->J$0:J

    .local v5, "testEpoch":J
    const/4 v7, 0x0

    .local v7, "owner$iv":Ljava/lang/Object;
    iget-object v8, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    check-cast v8, Lkotlinx/coroutines/sync/Mutex;

    .local v8, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    iget-object v9, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    check-cast v9, Landroid/content/Context;

    .local v9, "context":Landroid/content/Context;
    invoke-static {v3}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V

    const/4 v10, 0x1

    move-wide/from16 v25, v5

    move-object v5, v7

    move-object v6, v8

    move-wide/from16 v7, v25

    goto :goto_f9

    .end local v4    # "$i$f$withLock":I
    .end local v5    # "testEpoch":J
    .end local v7    # "owner$iv":Ljava/lang/Object;
    .end local v8    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local v9    # "context":Landroid/content/Context;
    :pswitch_d7
    invoke-static {v3}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V

    move-wide/from16 v4, p2

    .local v4, "testEpoch":J
    move-object/from16 v9, p1

    .restart local v9    # "context":Landroid/content/Context;
    sget-object v6, Lcom/dayu/xueyetixing/ReminderEngine;->mutex:Lkotlinx/coroutines/sync/Mutex;

    .line 163
    .local v6, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    const/4 v7, 0x0

    .restart local v7    # "owner$iv":Ljava/lang/Object;
    const/4 v8, 0x0

    .line 164
    .local v8, "$i$f$withLock":I
    nop

    .line 168
    iput-object v9, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    iput-wide v4, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->J$0:J

    const/4 v10, 0x1

    iput v10, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    invoke-interface {v6, v7, v1}, Lkotlinx/coroutines/sync/Mutex;->lock(Ljava/lang/Object;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object v11

    if-ne v11, v0, :cond_f3

    .line 91
    return-object v0

    .line 168
    :cond_f3
    move-wide/from16 v25, v4

    move-object v5, v7

    move v4, v8

    move-wide/from16 v7, v25

    .line 169
    .end local v8    # "$i$f$withLock":I
    .local v4, "$i$f$withLock":I
    .local v5, "owner$iv":Ljava/lang/Object;
    .local v7, "testEpoch":J
    :goto_f9
    nop

    .line 170
    const/4 v11, 0x0

    .line 92
    .local v11, "$i$a$-withLock$default-ReminderEngine$tick$2":I
    :try_start_fb
    sget-object v12, Lcom/dayu/xueyetixing/ReminderEngine;->INSTANCE:Lcom/dayu/xueyetixing/ReminderEngine;

    invoke-virtual {v12, v9}, Lcom/dayu/xueyetixing/ReminderEngine;->prepare(Landroid/content/Context;)V

    .line 93
    new-instance v12, Lcom/dayu/xueyetixing/Store;

    invoke-direct {v12, v9}, Lcom/dayu/xueyetixing/Store;-><init>(Landroid/content/Context;)V

    .line 94
    .local v12, "store":Lcom/dayu/xueyetixing/Store;
    invoke-virtual {v12}, Lcom/dayu/xueyetixing/Store;->getState()Lkotlinx/coroutines/flow/Flow;

    move-result-object v13

    iput-object v9, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    iput-object v12, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$2:Ljava/lang/Object;

    iput-wide v7, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->J$0:J

    const/4 v14, 0x2

    iput v14, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    invoke-static {v13, v1}, Lkotlinx/coroutines/flow/FlowKt;->first(Lkotlinx/coroutines/flow/Flow;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object v13
    :try_end_118
    .catchall {:try_start_fb .. :try_end_118} :catchall_4f8

    if-ne v13, v0, :cond_11b

    .line 91
    return-object v0

    .line 94
    :cond_11b
    move-wide/from16 v25, v7

    move-object v8, v6

    move-wide/from16 v6, v25

    .line 91
    .end local v7    # "testEpoch":J
    .local v6, "testEpoch":J
    .local v8, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    :goto_120
    :try_start_120
    check-cast v13, Lcom/dayu/xueyetixing/StudyState;

    .line 95
    .restart local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    invoke-static {}, Ljava/time/LocalDateTime;->now()Ljava/time/LocalDateTime;

    move-result-object v14

    .line 96
    .local v14, "now":Ljava/time/LocalDateTime;
    invoke-static {}, Ljava/time/ZoneId;->systemDefault()Ljava/time/ZoneId;

    move-result-object v15
    :try_end_12a
    .catchall {:try_start_120 .. :try_end_12a} :catchall_4f0

    .line 97
    .local v15, "zone":Ljava/time/ZoneId;
    const-wide/16 v16, 0x0

    cmp-long v16, v6, v16

    if-eqz v16, :cond_222

    .line 98
    :try_start_130
    invoke-static {v6, v7}, Ljava/time/Instant;->ofEpochMilli(J)Ljava/time/Instant;

    move-result-object v10

    invoke-virtual {v10, v15}, Ljava/time/Instant;->atZone(Ljava/time/ZoneId;)Ljava/time/ZonedDateTime;

    move-result-object v10

    invoke-virtual {v10}, Ljava/time/ZonedDateTime;->toLocalDateTime()Ljava/time/LocalDateTime;

    move-result-object v10

    move-object v6, v10

    .line 99
    .end local v15    # "zone":Ljava/time/ZoneId;
    .local v6, "at":Ljava/time/LocalDateTime;
    new-instance v7, Lcom/dayu/xueyetixing/Reminder;

    sget-object v18, Lcom/dayu/xueyetixing/ReminderType;->TEST:Lcom/dayu/xueyetixing/ReminderType;

    invoke-static {v6}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    const/16 v21, 0x4

    const/16 v22, 0x0

    const/16 v20, 0x0

    move-object/from16 v17, v7

    move-object/from16 v19, v6

    invoke-direct/range {v17 .. v22}, Lcom/dayu/xueyetixing/Reminder;-><init>(Lcom/dayu/xueyetixing/ReminderType;Ljava/time/LocalDateTime;Ljava/lang/String;ILkotlin/jvm/internal/DefaultConstructorMarker;)V

    .line 100
    .local v7, "r":Lcom/dayu/xueyetixing/Reminder;
    move-object v10, v6

    check-cast v10, Ljava/time/chrono/ChronoLocalDateTime;

    invoke-virtual {v14, v10}, Ljava/time/LocalDateTime;->compareTo(Ljava/time/chrono/ChronoLocalDateTime;)I

    move-result v10
    :try_end_158
    .catchall {:try_start_130 .. :try_end_158} :catchall_21b

    if-ltz v10, :cond_217

    move-object v10, v3

    .end local v3    # "$result":Ljava/lang/Object;
    .local v10, "$result":Ljava/lang/Object;
    const-wide/16 v2, 0x5

    :try_start_15d
    invoke-virtual {v6, v2, v3}, Ljava/time/LocalDateTime;->plusMinutes(J)Ljava/time/LocalDateTime;

    move-result-object v2

    check-cast v2, Ljava/time/chrono/ChronoLocalDateTime;

    invoke-virtual {v14, v2}, Ljava/time/LocalDateTime;->compareTo(Ljava/time/chrono/ChronoLocalDateTime;)I

    move-result v2

    if-gtz v2, :cond_20d

    invoke-virtual {v13}, Lcom/dayu/xueyetixing/StudyState;->getSent()Ljava/util/List;

    move-result-object v2

    check-cast v2, Ljava/lang/Iterable;

    .end local v6    # "at":Ljava/time/LocalDateTime;
    .local v2, "$this$none$iv":Ljava/lang/Iterable;
    const/4 v3, 0x0

    .line 171
    .local v3, "$i$f$none":I
    instance-of v6, v2, Ljava/util/Collection;
    :try_end_172
    .catchall {:try_start_15d .. :try_end_172} :catchall_210

    if-eqz v6, :cond_184

    :try_start_174
    move-object v6, v2

    check-cast v6, Ljava/util/Collection;

    invoke-interface {v6}, Ljava/util/Collection;->isEmpty()Z

    move-result v6
    :try_end_17b
    .catchall {:try_start_174 .. :try_end_17b} :catchall_17f

    if-eqz v6, :cond_184

    const/4 v2, 0x1

    goto :goto_1b1

    .line 193
    .end local v2    # "$this$none$iv":Ljava/lang/Iterable;
    .end local v3    # "$i$f$none":I
    .end local v7    # "r":Lcom/dayu/xueyetixing/Reminder;
    .end local v9    # "context":Landroid/content/Context;
    .end local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local v12    # "store":Lcom/dayu/xueyetixing/Store;
    .end local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .end local v14    # "now":Ljava/time/LocalDateTime;
    :catchall_17f
    move-exception v0

    move-object v6, v8

    move-object v3, v10

    goto/16 :goto_4fc

    .line 172
    .restart local v2    # "$this$none$iv":Ljava/lang/Iterable;
    .restart local v3    # "$i$f$none":I
    .restart local v7    # "r":Lcom/dayu/xueyetixing/Reminder;
    .restart local v9    # "context":Landroid/content/Context;
    .restart local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local v12    # "store":Lcom/dayu/xueyetixing/Store;
    .restart local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .restart local v14    # "now":Ljava/time/LocalDateTime;
    :cond_184
    :try_start_184
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v6

    .end local v2    # "$this$none$iv":Ljava/lang/Iterable;
    :goto_188
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v2
    :try_end_18c
    .catchall {:try_start_184 .. :try_end_18c} :catchall_210

    if-eqz v2, :cond_1ae

    :try_start_18e
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    .local v2, "element$iv":Ljava/lang/Object;
    move-object v15, v2

    check-cast v15, Lcom/dayu/xueyetixing/Sent;

    .local v15, "it":Lcom/dayu/xueyetixing/Sent;
    const/16 v17, 0x0

    .line 100
    .local v17, "$i$a$-none-ReminderEngine$tick$2$1":I
    move-object/from16 p1, v2

    .end local v2    # "element$iv":Ljava/lang/Object;
    .local p1, "element$iv":Ljava/lang/Object;
    invoke-virtual {v15}, Lcom/dayu/xueyetixing/Sent;->getKey()Ljava/lang/String;

    move-result-object v2

    move/from16 p2, v3

    .end local v3    # "$i$f$none":I
    .local p2, "$i$f$none":I
    invoke-virtual {v7}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v3

    invoke-static {v2, v3}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2
    :try_end_1a7
    .catchall {:try_start_18e .. :try_end_1a7} :catchall_17f

    .line 172
    .end local v15    # "it":Lcom/dayu/xueyetixing/Sent;
    .end local v17    # "$i$a$-none-ReminderEngine$tick$2$1":I
    if-eqz v2, :cond_1ab

    const/4 v2, 0x0

    goto :goto_1b1

    :cond_1ab
    move/from16 v3, p2

    goto :goto_188

    .line 173
    .end local p1    # "element$iv":Ljava/lang/Object;
    .end local p2    # "$i$f$none":I
    .restart local v3    # "$i$f$none":I
    :cond_1ae
    move/from16 p2, v3

    .end local v3    # "$i$f$none":I
    .restart local p2    # "$i$f$none":I
    const/4 v2, 0x1

    .line 100
    .end local p2    # "$i$f$none":I
    :goto_1b1
    if-eqz v2, :cond_20a

    .line 101
    :try_start_1b3
    invoke-static {v14}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    invoke-static {v7, v13, v14}, Lcom/dayu/xueyetixing/ReminderRulesKt;->message(Lcom/dayu/xueyetixing/Reminder;Lcom/dayu/xueyetixing/StudyState;Ljava/time/LocalDateTime;)Lcom/dayu/xueyetixing/Message;

    move-result-object v2

    .line 102
    .local v2, "msg":Lcom/dayu/xueyetixing/Message;
    sget-object v3, Lcom/dayu/xueyetixing/ReminderEngine;->INSTANCE:Lcom/dayu/xueyetixing/ReminderEngine;

    invoke-direct {v3, v9, v7, v2}, Lcom/dayu/xueyetixing/ReminderEngine;->post(Landroid/content/Context;Lcom/dayu/xueyetixing/Reminder;Lcom/dayu/xueyetixing/Message;)Z

    move-result v3

    if-eqz v3, :cond_207

    new-instance v3, Lcom/dayu/xueyetixing/Sent;

    invoke-virtual {v7}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v2}, Lcom/dayu/xueyetixing/Message;->getTitle()Ljava/lang/String;

    move-result-object v15
    :try_end_1cc
    .catchall {:try_start_1b3 .. :try_end_1cc} :catchall_210

    move/from16 p1, v4

    .end local v4    # "$i$f$withLock":I
    .local p1, "$i$f$withLock":I
    :try_start_1ce
    invoke-virtual {v2}, Lcom/dayu/xueyetixing/Message;->getBody()Ljava/lang/String;

    move-result-object v4

    invoke-direct {v3, v6, v14, v15, v4}, Lcom/dayu/xueyetixing/Sent;-><init>(Ljava/lang/String;Ljava/time/LocalDateTime;Ljava/lang/String;Ljava/lang/String;)V

    iput-object v9, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    iput-object v8, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    iput-object v12, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$2:Ljava/lang/Object;

    iput-object v13, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$3:Ljava/lang/Object;

    iput-object v14, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$4:Ljava/lang/Object;

    const/4 v4, 0x3

    iput v4, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    invoke-virtual {v12, v3, v1}, Lcom/dayu/xueyetixing/Store;->record(Lcom/dayu/xueyetixing/Sent;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object v3
    :try_end_1e6
    .catchall {:try_start_1ce .. :try_end_1e6} :catchall_200

    .end local v2    # "msg":Lcom/dayu/xueyetixing/Message;
    .end local v7    # "r":Lcom/dayu/xueyetixing/Reminder;
    if-ne v3, v0, :cond_1e9

    .line 91
    return-object v0

    .line 102
    :cond_1e9
    move/from16 v4, p1

    move-object v2, v8

    move-object v8, v12

    move-object v7, v13

    move-object v6, v14

    move-object/from16 v25, v9

    move-object v9, v5

    move v5, v11

    move-object/from16 v11, v25

    .line 105
    .end local v12    # "store":Lcom/dayu/xueyetixing/Store;
    .end local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .end local v14    # "now":Ljava/time/LocalDateTime;
    .end local p1    # "$i$f$withLock":I
    .local v2, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .restart local v4    # "$i$f$withLock":I
    .local v5, "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .local v6, "now":Ljava/time/LocalDateTime;
    .local v7, "state":Lcom/dayu/xueyetixing/StudyState;
    .local v8, "store":Lcom/dayu/xueyetixing/Store;
    .local v9, "owner$iv":Ljava/lang/Object;
    .local v11, "context":Landroid/content/Context;
    :goto_1f5
    move-object v14, v6

    move-object v13, v7

    move-object v12, v8

    move-object v6, v2

    move-object/from16 v25, v11

    move v11, v5

    move-object v5, v9

    move-object/from16 v9, v25

    goto :goto_228

    .line 193
    .end local v2    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local v4    # "$i$f$withLock":I
    .end local v6    # "now":Ljava/time/LocalDateTime;
    .end local v7    # "state":Lcom/dayu/xueyetixing/StudyState;
    .end local v9    # "owner$iv":Ljava/lang/Object;
    .end local v11    # "context":Landroid/content/Context;
    .local v5, "owner$iv":Ljava/lang/Object;
    .local v8, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .restart local p1    # "$i$f$withLock":I
    :catchall_200
    move-exception v0

    move/from16 v4, p1

    move-object v6, v8

    move-object v3, v10

    goto/16 :goto_4fc

    .line 102
    .end local p1    # "$i$f$withLock":I
    .local v2, "msg":Lcom/dayu/xueyetixing/Message;
    .restart local v4    # "$i$f$withLock":I
    .local v7, "r":Lcom/dayu/xueyetixing/Reminder;
    .local v9, "context":Landroid/content/Context;
    .local v11, "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local v12    # "store":Lcom/dayu/xueyetixing/Store;
    .restart local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .restart local v14    # "now":Ljava/time/LocalDateTime;
    :cond_207
    move/from16 p1, v4

    .end local v4    # "$i$f$withLock":I
    .restart local p1    # "$i$f$withLock":I
    goto :goto_225

    .line 100
    .end local v2    # "msg":Lcom/dayu/xueyetixing/Message;
    .end local p1    # "$i$f$withLock":I
    .restart local v4    # "$i$f$withLock":I
    :cond_20a
    move/from16 p1, v4

    .end local v4    # "$i$f$withLock":I
    .restart local p1    # "$i$f$withLock":I
    goto :goto_225

    .end local p1    # "$i$f$withLock":I
    .restart local v4    # "$i$f$withLock":I
    .local v6, "at":Ljava/time/LocalDateTime;
    :cond_20d
    move/from16 p1, v4

    .end local v4    # "$i$f$withLock":I
    .restart local p1    # "$i$f$withLock":I
    goto :goto_225

    .line 193
    .end local v6    # "at":Ljava/time/LocalDateTime;
    .end local v7    # "r":Lcom/dayu/xueyetixing/Reminder;
    .end local v9    # "context":Landroid/content/Context;
    .end local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local v12    # "store":Lcom/dayu/xueyetixing/Store;
    .end local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .end local v14    # "now":Ljava/time/LocalDateTime;
    .end local p1    # "$i$f$withLock":I
    .restart local v4    # "$i$f$withLock":I
    :catchall_210
    move-exception v0

    move/from16 p1, v4

    move-object v6, v8

    move-object v3, v10

    .end local v4    # "$i$f$withLock":I
    .restart local p1    # "$i$f$withLock":I
    goto/16 :goto_4fc

    .line 100
    .end local v10    # "$result":Ljava/lang/Object;
    .end local p1    # "$i$f$withLock":I
    .local v3, "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .restart local v6    # "at":Ljava/time/LocalDateTime;
    .restart local v7    # "r":Lcom/dayu/xueyetixing/Reminder;
    .restart local v9    # "context":Landroid/content/Context;
    .restart local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local v12    # "store":Lcom/dayu/xueyetixing/Store;
    .restart local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .restart local v14    # "now":Ljava/time/LocalDateTime;
    :cond_217
    move-object v10, v3

    move/from16 p1, v4

    .end local v3    # "$result":Ljava/lang/Object;
    .end local v4    # "$i$f$withLock":I
    .restart local v10    # "$result":Ljava/lang/Object;
    .restart local p1    # "$i$f$withLock":I
    goto :goto_225

    .line 193
    .end local v6    # "at":Ljava/time/LocalDateTime;
    .end local v7    # "r":Lcom/dayu/xueyetixing/Reminder;
    .end local v9    # "context":Landroid/content/Context;
    .end local v10    # "$result":Ljava/lang/Object;
    .end local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local v12    # "store":Lcom/dayu/xueyetixing/Store;
    .end local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .end local v14    # "now":Ljava/time/LocalDateTime;
    .end local p1    # "$i$f$withLock":I
    .restart local v3    # "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    :catchall_21b
    move-exception v0

    move-object v10, v3

    move/from16 p1, v4

    move-object v6, v8

    .end local v3    # "$result":Ljava/lang/Object;
    .end local v4    # "$i$f$withLock":I
    .restart local v10    # "$result":Ljava/lang/Object;
    .restart local p1    # "$i$f$withLock":I
    goto/16 :goto_4fc

    .line 97
    .end local v10    # "$result":Ljava/lang/Object;
    .end local p1    # "$i$f$withLock":I
    .restart local v3    # "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .local v6, "testEpoch":J
    .restart local v9    # "context":Landroid/content/Context;
    .restart local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local v12    # "store":Lcom/dayu/xueyetixing/Store;
    .restart local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .restart local v14    # "now":Ljava/time/LocalDateTime;
    .local v15, "zone":Ljava/time/ZoneId;
    :cond_222
    move-object v10, v3

    move/from16 p1, v4

    .line 105
    .end local v3    # "$result":Ljava/lang/Object;
    .end local v4    # "$i$f$withLock":I
    .end local v6    # "testEpoch":J
    .end local v15    # "zone":Ljava/time/ZoneId;
    .restart local v10    # "$result":Ljava/lang/Object;
    .restart local p1    # "$i$f$withLock":I
    :goto_225
    move/from16 v4, p1

    move-object v6, v8

    .end local v8    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local p1    # "$i$f$withLock":I
    .restart local v4    # "$i$f$withLock":I
    .local v6, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    :goto_228
    :try_start_228
    new-instance v2, Lkotlin/ranges/LongRange;
    :try_end_22a
    .catchall {:try_start_228 .. :try_end_22a} :catchall_4e9

    const-wide/16 v7, -0x1

    move-object v15, v0

    move-object v3, v1

    .end local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .local v3, "$continuation":Lkotlin/coroutines/Continuation;
    const-wide/16 v0, 0x7

    :try_start_230
    invoke-direct {v2, v7, v8, v0, v1}, Lkotlin/ranges/LongRange;-><init>(JJ)V

    check-cast v2, Ljava/lang/Iterable;

    move-object v0, v2

    .local v0, "$this$flatMap$iv":Ljava/lang/Iterable;
    const/4 v1, 0x0

    .line 174
    .local v1, "$i$f$flatMap":I
    new-instance v2, Ljava/util/ArrayList;

    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    check-cast v2, Ljava/util/Collection;

    .local v0, "$this$flatMapTo$iv$iv":Ljava/lang/Iterable;
    .local v2, "destination$iv$iv":Ljava/util/Collection;
    const/4 v7, 0x0

    .line 175
    .local v7, "$i$f$flatMapTo":I
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    .end local v0    # "$this$flatMapTo$iv$iv":Ljava/lang/Iterable;
    :goto_243
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_27a

    move-object v0, v8

    check-cast v0, Lkotlin/collections/LongIterator;

    invoke-virtual {v0}, Lkotlin/collections/LongIterator;->nextLong()J

    move-result-wide v17

    .line 176
    .local v17, "element$iv$iv":J
    move-wide/from16 p1, v17

    .local p1, "it":J
    const/4 v0, 0x0

    .line 105
    .local v0, "$i$a$-flatMap-ReminderEngine$tick$2$plan$1":I
    move/from16 p3, v0

    .end local v0    # "$i$a$-flatMap-ReminderEngine$tick$2$plan$1":I
    .local p3, "$i$a$-flatMap-ReminderEngine$tick$2$plan$1":I
    invoke-virtual {v14}, Ljava/time/LocalDateTime;->toLocalDate()Ljava/time/LocalDate;

    move-result-object v0
    :try_end_259
    .catchall {:try_start_230 .. :try_end_259} :catchall_4e0

    move-object/from16 v20, v3

    move/from16 v19, v4

    move-wide/from16 v3, p1

    .end local v4    # "$i$f$withLock":I
    .end local p1    # "it":J
    .local v3, "it":J
    .local v19, "$i$f$withLock":I
    .local v20, "$continuation":Lkotlin/coroutines/Continuation;
    :try_start_25f
    invoke-virtual {v0, v3, v4}, Ljava/time/LocalDate;->plusDays(J)Ljava/time/LocalDate;

    move-result-object v0

    move/from16 p1, v1

    .end local v1    # "$i$f$flatMap":I
    .local p1, "$i$f$flatMap":I
    const-string v1, "plusDays(...)"

    invoke-static {v0, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v0, v13}, Lcom/dayu/xueyetixing/ReminderRulesKt;->reminders(Ljava/time/LocalDate;Lcom/dayu/xueyetixing/StudyState;)Ljava/util/List;

    move-result-object v0

    .line 176
    .end local v3    # "it":J
    .end local p3    # "$i$a$-flatMap-ReminderEngine$tick$2$plan$1":I
    check-cast v0, Ljava/lang/Iterable;

    .line 177
    .local v0, "list$iv$iv":Ljava/lang/Iterable;
    invoke-static {v2, v0}, Lkotlin/collections/CollectionsKt;->addAll(Ljava/util/Collection;Ljava/lang/Iterable;)Z

    move/from16 v1, p1

    move/from16 v4, v19

    move-object/from16 v3, v20

    goto :goto_243

    .line 179
    .end local v0    # "list$iv$iv":Ljava/lang/Iterable;
    .end local v17    # "element$iv$iv":J
    .end local v19    # "$i$f$withLock":I
    .end local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    .end local p1    # "$i$f$flatMap":I
    .restart local v1    # "$i$f$flatMap":I
    .local v3, "$continuation":Lkotlin/coroutines/Continuation;
    .restart local v4    # "$i$f$withLock":I
    :cond_27a
    move/from16 p1, v1

    move-object/from16 v20, v3

    move/from16 v19, v4

    .end local v1    # "$i$f$flatMap":I
    .end local v2    # "destination$iv$iv":Ljava/util/Collection;
    .end local v3    # "$continuation":Lkotlin/coroutines/Continuation;
    .end local v4    # "$i$f$withLock":I
    .end local v7    # "$i$f$flatMapTo":I
    .restart local v19    # "$i$f$withLock":I
    .restart local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    .restart local p1    # "$i$f$flatMap":I
    move-object v0, v2

    check-cast v0, Ljava/util/List;

    .line 174
    nop

    .line 105
    .end local p1    # "$i$f$flatMap":I
    nop

    .line 106
    .local v0, "plan":Ljava/util/List;
    invoke-virtual {v13}, Lcom/dayu/xueyetixing/StudyState;->getSent()Ljava/util/List;

    move-result-object v1

    check-cast v1, Ljava/lang/Iterable;

    .local v1, "$this$mapTo$iv":Ljava/lang/Iterable;
    new-instance v2, Ljava/util/HashSet;

    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    check-cast v2, Ljava/util/Collection;

    .local v2, "destination$iv":Ljava/util/Collection;
    const/4 v3, 0x0

    .line 180
    .local v3, "$i$f$mapTo":I
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v4

    .end local v1    # "$this$mapTo$iv":Ljava/lang/Iterable;
    :goto_297
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_2af

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    .line 181
    .local v1, "item$iv":Ljava/lang/Object;
    move-object v7, v1

    check-cast v7, Lcom/dayu/xueyetixing/Sent;

    .local v7, "it":Lcom/dayu/xueyetixing/Sent;
    const/4 v8, 0x0

    .line 106
    .local v8, "$i$a$-mapTo-ReminderEngine$tick$2$sent$1":I
    move-object/from16 p1, v1

    .end local v1    # "item$iv":Ljava/lang/Object;
    .local p1, "item$iv":Ljava/lang/Object;
    invoke-virtual {v7}, Lcom/dayu/xueyetixing/Sent;->getKey()Ljava/lang/String;

    move-result-object v1

    .line 181
    .end local v7    # "it":Lcom/dayu/xueyetixing/Sent;
    .end local v8    # "$i$a$-mapTo-ReminderEngine$tick$2$sent$1":I
    invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_297

    .line 182
    .end local p1    # "item$iv":Ljava/lang/Object;
    :cond_2af
    nop

    .line 106
    .end local v2    # "destination$iv":Ljava/util/Collection;
    .end local v3    # "$i$f$mapTo":I
    move-object v1, v2

    check-cast v1, Ljava/util/HashSet;

    .line 107
    .local v1, "sent":Ljava/util/HashSet;
    new-instance v2, Ljava/util/LinkedHashSet;

    invoke-direct {v2}, Ljava/util/LinkedHashSet;-><init>()V

    check-cast v2, Ljava/util/Set;

    .line 108
    .local v2, "retry":Ljava/util/Set;
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v3
    :try_end_2be
    .catchall {:try_start_25f .. :try_end_2be} :catchall_4d9

    move-object v7, v0

    move-object v8, v3

    move-object v3, v10

    move-object v0, v15

    move/from16 v4, v19

    move-object v10, v1

    move-object/from16 v1, v20

    move-object/from16 v25, v9

    move-object v9, v2

    move-object v2, v6

    move-object/from16 v6, v25

    move-object/from16 v26, v14

    move-object v14, v12

    move-object/from16 v12, v26

    .end local v0    # "plan":Ljava/util/List;
    .end local v19    # "$i$f$withLock":I
    .end local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    .local v1, "$continuation":Lkotlin/coroutines/Continuation;
    .local v2, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .local v3, "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .local v6, "context":Landroid/content/Context;
    .local v7, "plan":Ljava/util/List;
    .local v9, "retry":Ljava/util/Set;
    .local v10, "sent":Ljava/util/HashSet;
    .local v12, "now":Ljava/time/LocalDateTime;
    .local v14, "store":Lcom/dayu/xueyetixing/Store;
    :goto_2d2
    :try_start_2d2
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_39e

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Lcom/dayu/xueyetixing/Reminder;
    :try_end_2de
    .catchall {:try_start_2d2 .. :try_end_2de} :catchall_4d0

    .line 109
    .local v15, "r":Lcom/dayu/xueyetixing/Reminder;
    move-object/from16 p1, v3

    .end local v3    # "$result":Ljava/lang/Object;
    .local p1, "$result":Ljava/lang/Object;
    :try_start_2e0
    invoke-virtual {v15}, Lcom/dayu/xueyetixing/Reminder;->getAt()Ljava/time/LocalDateTime;

    move-result-object v3
    :try_end_2e4
    .catchall {:try_start_2e0 .. :try_end_2e4} :catchall_394

    move/from16 p2, v4

    .end local v4    # "$i$f$withLock":I
    .local p2, "$i$f$withLock":I
    :try_start_2e6
    move-object v4, v12

    check-cast v4, Ljava/time/chrono/ChronoLocalDateTime;

    invoke-virtual {v3, v4}, Ljava/time/LocalDateTime;->compareTo(Ljava/time/chrono/ChronoLocalDateTime;)I

    move-result v3

    if-gtz v3, :cond_37a

    invoke-virtual {v15}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v10, v3}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_37a

    invoke-virtual {v13}, Lcom/dayu/xueyetixing/StudyState;->getArmedKeys()Ljava/util/Set;

    move-result-object v3

    invoke-virtual {v15}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v4

    invoke-interface {v3, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_37a

    invoke-virtual {v15}, Lcom/dayu/xueyetixing/Reminder;->getAt()Ljava/time/LocalDateTime;

    move-result-object v3

    invoke-virtual {v15}, Lcom/dayu/xueyetixing/Reminder;->getType()Lcom/dayu/xueyetixing/ReminderType;

    move-result-object v4
    :try_end_30f
    .catchall {:try_start_2e6 .. :try_end_30f} :catchall_38a

    move-object/from16 p3, v5

    .end local v5    # "owner$iv":Ljava/lang/Object;
    .local p3, "owner$iv":Ljava/lang/Object;
    :try_start_311
    invoke-virtual {v4}, Lcom/dayu/xueyetixing/ReminderType;->getLateMinutes()J

    move-result-wide v4

    invoke-virtual {v3, v4, v5}, Ljava/time/LocalDateTime;->plusMinutes(J)Ljava/time/LocalDateTime;

    move-result-object v3

    check-cast v3, Ljava/time/chrono/ChronoLocalDateTime;

    invoke-virtual {v12, v3}, Ljava/time/LocalDateTime;->compareTo(Ljava/time/chrono/ChronoLocalDateTime;)I

    move-result v3

    if-lez v3, :cond_324

    move/from16 v24, v11

    .end local v15    # "r":Lcom/dayu/xueyetixing/Reminder;
    goto :goto_380

    .line 110
    .restart local v15    # "r":Lcom/dayu/xueyetixing/Reminder;
    :cond_324
    invoke-static {v12}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    invoke-static {v15, v13, v12}, Lcom/dayu/xueyetixing/ReminderRulesKt;->message(Lcom/dayu/xueyetixing/Reminder;Lcom/dayu/xueyetixing/StudyState;Ljava/time/LocalDateTime;)Lcom/dayu/xueyetixing/Message;

    move-result-object v3

    .line 111
    .local v3, "msg":Lcom/dayu/xueyetixing/Message;
    sget-object v4, Lcom/dayu/xueyetixing/ReminderEngine;->INSTANCE:Lcom/dayu/xueyetixing/ReminderEngine;

    invoke-direct {v4, v6, v15, v3}, Lcom/dayu/xueyetixing/ReminderEngine;->post(Landroid/content/Context;Lcom/dayu/xueyetixing/Reminder;Lcom/dayu/xueyetixing/Message;)Z

    move-result v4

    if-eqz v4, :cond_36e

    new-instance v4, Lcom/dayu/xueyetixing/Sent;

    invoke-virtual {v15}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v5

    move/from16 v24, v11

    .end local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .local v24, "$i$a$-withLock$default-ReminderEngine$tick$2":I
    invoke-virtual {v3}, Lcom/dayu/xueyetixing/Message;->getTitle()Ljava/lang/String;

    move-result-object v11

    move-object/from16 v17, v15

    .end local v15    # "r":Lcom/dayu/xueyetixing/Reminder;
    .local v17, "r":Lcom/dayu/xueyetixing/Reminder;
    invoke-virtual {v3}, Lcom/dayu/xueyetixing/Message;->getBody()Ljava/lang/String;

    move-result-object v15

    invoke-direct {v4, v5, v12, v11, v15}, Lcom/dayu/xueyetixing/Sent;-><init>(Ljava/lang/String;Ljava/time/LocalDateTime;Ljava/lang/String;Ljava/lang/String;)V

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    iput-object v2, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    iput-object v14, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$2:Ljava/lang/Object;

    iput-object v13, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$3:Ljava/lang/Object;

    iput-object v12, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$4:Ljava/lang/Object;

    iput-object v7, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$5:Ljava/lang/Object;

    iput-object v10, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$6:Ljava/lang/Object;

    iput-object v9, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$7:Ljava/lang/Object;

    iput-object v8, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$8:Ljava/lang/Object;

    const/4 v5, 0x4

    iput v5, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    invoke-virtual {v14, v4, v1}, Lcom/dayu/xueyetixing/Store;->record(Lcom/dayu/xueyetixing/Sent;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object v4

    .end local v3    # "msg":Lcom/dayu/xueyetixing/Message;
    .end local v17    # "r":Lcom/dayu/xueyetixing/Reminder;
    if-ne v4, v0, :cond_364

    .line 91
    return-object v0

    .line 111
    :cond_364
    move-object/from16 v3, p1

    move/from16 v4, p2

    move-object/from16 v5, p3

    move/from16 v11, v24

    .end local v24    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local p1    # "$result":Ljava/lang/Object;
    .end local p2    # "$i$f$withLock":I
    .end local p3    # "owner$iv":Ljava/lang/Object;
    .local v3, "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .restart local v5    # "owner$iv":Ljava/lang/Object;
    .restart local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    :goto_36c
    goto/16 :goto_2d2

    .end local v4    # "$i$f$withLock":I
    .end local v5    # "owner$iv":Ljava/lang/Object;
    .local v3, "msg":Lcom/dayu/xueyetixing/Message;
    .restart local v15    # "r":Lcom/dayu/xueyetixing/Reminder;
    .restart local p1    # "$result":Ljava/lang/Object;
    .restart local p2    # "$i$f$withLock":I
    .restart local p3    # "owner$iv":Ljava/lang/Object;
    :cond_36e
    move/from16 v24, v11

    move-object/from16 v17, v15

    .line 112
    .end local v3    # "msg":Lcom/dayu/xueyetixing/Message;
    .end local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local v15    # "r":Lcom/dayu/xueyetixing/Reminder;
    .restart local v17    # "r":Lcom/dayu/xueyetixing/Reminder;
    .restart local v24    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    invoke-virtual/range {v17 .. v17}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v3

    invoke-interface {v9, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    goto :goto_380

    .line 109
    .end local v17    # "r":Lcom/dayu/xueyetixing/Reminder;
    .end local v24    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local p3    # "owner$iv":Ljava/lang/Object;
    .restart local v5    # "owner$iv":Ljava/lang/Object;
    .restart local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local v15    # "r":Lcom/dayu/xueyetixing/Reminder;
    :cond_37a
    move-object/from16 p3, v5

    move/from16 v24, v11

    move-object/from16 v17, v15

    .line 108
    .end local v5    # "owner$iv":Ljava/lang/Object;
    .end local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local v15    # "r":Lcom/dayu/xueyetixing/Reminder;
    .restart local v24    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local p3    # "owner$iv":Ljava/lang/Object;
    :goto_380
    move-object/from16 v3, p1

    move/from16 v4, p2

    move-object/from16 v5, p3

    move/from16 v11, v24

    goto/16 :goto_2d2

    .line 193
    .end local v6    # "context":Landroid/content/Context;
    .end local v7    # "plan":Ljava/util/List;
    .end local v9    # "retry":Ljava/util/Set;
    .end local v10    # "sent":Ljava/util/HashSet;
    .end local v12    # "now":Ljava/time/LocalDateTime;
    .end local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .end local v14    # "store":Lcom/dayu/xueyetixing/Store;
    .end local v24    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local p3    # "owner$iv":Ljava/lang/Object;
    .restart local v5    # "owner$iv":Ljava/lang/Object;
    :catchall_38a
    move-exception v0

    move-object/from16 p3, v5

    move-object/from16 v3, p1

    move/from16 v4, p2

    move-object v6, v2

    .end local v5    # "owner$iv":Ljava/lang/Object;
    .restart local p3    # "owner$iv":Ljava/lang/Object;
    goto/16 :goto_4fc

    .end local p2    # "$i$f$withLock":I
    .end local p3    # "owner$iv":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .restart local v5    # "owner$iv":Ljava/lang/Object;
    :catchall_394
    move-exception v0

    move/from16 p2, v4

    move-object/from16 p3, v5

    move-object/from16 v3, p1

    move-object v6, v2

    .end local v4    # "$i$f$withLock":I
    .end local v5    # "owner$iv":Ljava/lang/Object;
    .restart local p2    # "$i$f$withLock":I
    .restart local p3    # "owner$iv":Ljava/lang/Object;
    goto/16 :goto_4fc

    .line 114
    .end local p1    # "$result":Ljava/lang/Object;
    .end local p2    # "$i$f$withLock":I
    .end local p3    # "owner$iv":Ljava/lang/Object;
    .local v3, "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .restart local v5    # "owner$iv":Ljava/lang/Object;
    .restart local v6    # "context":Landroid/content/Context;
    .restart local v7    # "plan":Ljava/util/List;
    .restart local v9    # "retry":Ljava/util/Set;
    .restart local v10    # "sent":Ljava/util/HashSet;
    .restart local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local v12    # "now":Ljava/time/LocalDateTime;
    .restart local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .restart local v14    # "store":Lcom/dayu/xueyetixing/Store;
    :cond_39e
    move-object/from16 p1, v3

    move/from16 p2, v4

    move-object/from16 p3, v5

    move/from16 v24, v11

    .end local v3    # "$result":Ljava/lang/Object;
    .end local v4    # "$i$f$withLock":I
    .end local v5    # "owner$iv":Ljava/lang/Object;
    .end local v11    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local v24    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .restart local p1    # "$result":Ljava/lang/Object;
    .restart local p2    # "$i$f$withLock":I
    .restart local p3    # "owner$iv":Ljava/lang/Object;
    move-object v3, v7

    check-cast v3, Ljava/lang/Iterable;

    .end local v7    # "plan":Ljava/util/List;
    .local v3, "$this$filter$iv":Ljava/lang/Iterable;
    const/4 v4, 0x0

    .line 183
    .local v4, "$i$f$filter":I
    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    check-cast v5, Ljava/util/Collection;

    .local v3, "$this$filterTo$iv$iv":Ljava/lang/Iterable;
    .local v5, "destination$iv$iv":Ljava/util/Collection;
    const/4 v7, 0x0

    .line 184
    .local v7, "$i$f$filterTo":I
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    .end local v3    # "$this$filterTo$iv$iv":Ljava/lang/Iterable;
    :goto_3b6
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_3ec

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    .local v3, "element$iv$iv":Ljava/lang/Object;
    move-object v11, v3

    check-cast v11, Lcom/dayu/xueyetixing/Reminder;

    .local v11, "it":Lcom/dayu/xueyetixing/Reminder;
    const/4 v15, 0x0

    .line 114
    .local v15, "$i$a$-filter-ReminderEngine$tick$2$future$1":I
    move/from16 v17, v4

    .end local v4    # "$i$f$filter":I
    .local v17, "$i$f$filter":I
    invoke-virtual {v11}, Lcom/dayu/xueyetixing/Reminder;->getAt()Ljava/time/LocalDateTime;

    move-result-object v4

    move/from16 v18, v7

    .end local v7    # "$i$f$filterTo":I
    .local v18, "$i$f$filterTo":I
    move-object v7, v12

    check-cast v7, Ljava/time/chrono/ChronoLocalDateTime;

    invoke-virtual {v4, v7}, Ljava/time/LocalDateTime;->compareTo(Ljava/time/chrono/ChronoLocalDateTime;)I

    move-result v4

    if-lez v4, :cond_3e1

    invoke-virtual {v11}, Lcom/dayu/xueyetixing/Reminder;->getKey()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v10, v4}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    move-result v4

    if-nez v4, :cond_3e1

    const/4 v4, 0x1

    goto :goto_3e2

    .end local v11    # "it":Lcom/dayu/xueyetixing/Reminder;
    :cond_3e1
    const/4 v4, 0x0

    .line 184
    .end local v15    # "$i$a$-filter-ReminderEngine$tick$2$future$1":I
    :goto_3e2
    if-eqz v4, :cond_3e7

    invoke-interface {v5, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_3e7
    move/from16 v4, v17

    move/from16 v7, v18

    goto :goto_3b6

    .end local v3    # "element$iv$iv":Ljava/lang/Object;
    .end local v17    # "$i$f$filter":I
    .end local v18    # "$i$f$filterTo":I
    .restart local v4    # "$i$f$filter":I
    .restart local v7    # "$i$f$filterTo":I
    :cond_3ec
    move/from16 v17, v4

    move/from16 v18, v7

    .line 185
    .end local v4    # "$i$f$filter":I
    .end local v7    # "$i$f$filterTo":I
    .end local v10    # "sent":Ljava/util/HashSet;
    .end local v12    # "now":Ljava/time/LocalDateTime;
    .restart local v17    # "$i$f$filter":I
    .restart local v18    # "$i$f$filterTo":I
    nop

    .end local v5    # "destination$iv$iv":Ljava/util/Collection;
    .end local v18    # "$i$f$filterTo":I
    move-object v3, v5

    check-cast v3, Ljava/util/List;

    .line 183
    nop

    .line 114
    .end local v17    # "$i$f$filter":I
    nop

    .line 115
    .local v3, "future":Ljava/util/List;
    move-object v4, v3

    check-cast v4, Ljava/lang/Iterable;

    .local v4, "$this$mapTo$iv":Ljava/lang/Iterable;
    new-instance v5, Ljava/util/HashSet;

    invoke-direct {v5}, Ljava/util/HashSet;-><init>()V

    check-cast v5, Ljava/util/Collection;

    .local v5, "destination$iv":Ljava/util/Collection;
    const/4 v7, 0x0

    .line 186
    .local v7, "$i$f$mapTo":I
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    .end local v4    # "$this$mapTo$iv":Ljava/lang/Iterable;
    :goto_405
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_41f

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    .line 187
    .local v4, "item$iv":Ljava/lang/Object;
    move-object v10, v4

    check-cast v10, Lcom/dayu/xueyetixing/Reminder;

    .local v10, "it":Lcom/dayu/xueyetixing/Reminder;
    const/4 v11, 0x0

    .line 115
    .local v11, "$i$a$-mapTo-ReminderEngine$tick$2$times$1":I
    invoke-virtual {v10}, Lcom/dayu/xueyetixing/Reminder;->getEpoch()J

    move-result-wide v15

    .end local v10    # "it":Lcom/dayu/xueyetixing/Reminder;
    .end local v11    # "$i$a$-mapTo-ReminderEngine$tick$2$times$1":I
    invoke-static/range {v15 .. v16}, Lkotlin/coroutines/jvm/internal/Boxing;->boxLong(J)Ljava/lang/Long;

    move-result-object v10

    .line 187
    invoke-interface {v5, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_405

    .line 188
    .end local v4    # "item$iv":Ljava/lang/Object;
    :cond_41f
    nop

    .line 115
    .end local v5    # "destination$iv":Ljava/util/Collection;
    .end local v7    # "$i$f$mapTo":I
    move-object v4, v5

    check-cast v4, Ljava/util/HashSet;

    .line 116
    .local v4, "times":Ljava/util/HashSet;
    invoke-virtual {v13}, Lcom/dayu/xueyetixing/StudyState;->getAlarmTimes()Ljava/util/Set;

    move-result-object v5

    move-object v7, v4

    check-cast v7, Ljava/lang/Iterable;

    invoke-static {v5, v7}, Lkotlin/collections/SetsKt;->minus(Ljava/util/Set;Ljava/lang/Iterable;)Ljava/util/Set;

    move-result-object v5

    check-cast v5, Ljava/lang/Iterable;

    .end local v13    # "state":Lcom/dayu/xueyetixing/StudyState;
    .local v5, "$this$forEach$iv":Ljava/lang/Iterable;
    const/4 v7, 0x0

    .line 189
    .local v7, "$i$f$forEach":I
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    .end local v5    # "$this$forEach$iv":Ljava/lang/Iterable;
    :goto_435
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_468

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    .local v5, "element$iv":Ljava/lang/Object;
    move-object v10, v5

    check-cast v10, Ljava/lang/Number;

    invoke-virtual {v10}, Ljava/lang/Number;->longValue()J

    move-result-wide v19

    .end local v5    # "element$iv":Ljava/lang/Object;
    .local v19, "epoch":J
    const/4 v5, 0x0

    .line 117
    .local v5, "$i$a$-forEach-ReminderEngine$tick$2$2":I
    sget-object v17, Lcom/dayu/xueyetixing/ReminderEngine;->INSTANCE:Lcom/dayu/xueyetixing/ReminderEngine;

    const-string v21, "com.dayu.xueyetixing.FIRE_REMINDER"

    const/high16 v22, 0x20000000

    move-object/from16 v18, v6

    invoke-direct/range {v17 .. v22}, Lcom/dayu/xueyetixing/ReminderEngine;->operation(Landroid/content/Context;JLjava/lang/String;I)Landroid/app/PendingIntent;

    move-result-object v10

    if-eqz v10, :cond_466

    .end local v19    # "epoch":J
    .local v10, "token":Landroid/app/PendingIntent;
    const/4 v11, 0x0

    .line 118
    .local v11, "$i$a$-let-ReminderEngine$tick$2$2$1":I
    const-class v12, Landroid/app/AlarmManager;

    invoke-virtual {v6, v12}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Landroid/app/AlarmManager;

    invoke-virtual {v12, v10}, Landroid/app/AlarmManager;->cancel(Landroid/app/PendingIntent;)V

    .line 119
    invoke-virtual {v10}, Landroid/app/PendingIntent;->cancel()V

    .line 120
    nop

    .line 117
    .end local v10    # "token":Landroid/app/PendingIntent;
    .end local v11    # "$i$a$-let-ReminderEngine$tick$2$2$1":I
    nop

    .line 121
    :cond_466
    nop

    .line 189
    .end local v5    # "$i$a$-forEach-ReminderEngine$tick$2$2":I
    goto :goto_435

    .line 190
    :cond_468
    nop

    .line 122
    .end local v7    # "$i$f$forEach":I
    move-object v5, v4

    check-cast v5, Ljava/lang/Iterable;

    .local v5, "$this$forEach$iv":Ljava/lang/Iterable;
    const/4 v7, 0x0

    .line 191
    .restart local v7    # "$i$f$forEach":I
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    .end local v5    # "$this$forEach$iv":Ljava/lang/Iterable;
    :goto_471
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_491

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    .local v5, "element$iv":Ljava/lang/Object;
    move-object v10, v5

    check-cast v10, Ljava/lang/Number;

    invoke-virtual {v10}, Ljava/lang/Number;->longValue()J

    move-result-wide v19

    .local v19, "it":J
    const/4 v10, 0x0

    .line 122
    .local v10, "$i$a$-forEach-ReminderEngine$tick$2$3":I
    sget-object v17, Lcom/dayu/xueyetixing/ReminderEngine;->INSTANCE:Lcom/dayu/xueyetixing/ReminderEngine;

    const/16 v22, 0x4

    const/16 v23, 0x0

    const/16 v21, 0x0

    move-object/from16 v18, v6

    invoke-static/range {v17 .. v23}, Lcom/dayu/xueyetixing/ReminderEngine;->schedule$default(Lcom/dayu/xueyetixing/ReminderEngine;Landroid/content/Context;JLjava/lang/String;ILjava/lang/Object;)V

    .line 191
    .end local v5    # "element$iv":Ljava/lang/Object;
    .end local v10    # "$i$a$-forEach-ReminderEngine$tick$2$3":I
    .end local v19    # "it":J
    goto :goto_471

    .line 192
    .end local v6    # "context":Landroid/content/Context;
    :cond_491
    nop

    .line 123
    .end local v7    # "$i$f$forEach":I
    new-instance v5, Lcom/dayu/xueyetixing/ReminderEngine$tick$2$4;

    invoke-direct {v5, v3, v9, v4}, Lcom/dayu/xueyetixing/ReminderEngine$tick$2$4;-><init>(Ljava/util/List;Ljava/util/Set;Ljava/util/HashSet;)V

    check-cast v5, Lkotlin/jvm/functions/Function1;

    iput-object v2, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$0:Ljava/lang/Object;

    const/4 v6, 0x0

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$1:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$2:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$3:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$4:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$5:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$6:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$7:Ljava/lang/Object;

    iput-object v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->L$8:Ljava/lang/Object;

    const/4 v6, 0x5

    iput v6, v1, Lcom/dayu/xueyetixing/ReminderEngine$tick$1;->label:I

    invoke-virtual {v14, v5, v1}, Lcom/dayu/xueyetixing/Store;->change(Lkotlin/jvm/functions/Function1;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object v5
    :try_end_4b3
    .catchall {:try_start_311 .. :try_end_4b3} :catchall_4c7

    .end local v3    # "future":Ljava/util/List;
    .end local v4    # "times":Ljava/util/HashSet;
    .end local v9    # "retry":Ljava/util/Set;
    .end local v14    # "store":Lcom/dayu/xueyetixing/Store;
    if-ne v5, v0, :cond_4b6

    .line 91
    return-object v0

    .line 123
    :cond_4b6
    move-object/from16 v3, p1

    move/from16 v4, p2

    move-object/from16 v5, p3

    move-object v6, v2

    move/from16 v0, v24

    .line 124
    .end local v2    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local v24    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .end local p1    # "$result":Ljava/lang/Object;
    .end local p2    # "$i$f$withLock":I
    .end local p3    # "owner$iv":Ljava/lang/Object;
    .local v0, "$i$a$-withLock$default-ReminderEngine$tick$2":I
    .local v3, "$result":Ljava/lang/Object;
    .local v4, "$i$f$withLock":I
    .local v5, "owner$iv":Ljava/lang/Object;
    .local v6, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    :goto_4bf
    :try_start_4bf
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    :try_end_4c1
    .catchall {:try_start_4bf .. :try_end_4c1} :catchall_42

    .line 170
    .end local v0    # "$i$a$-withLock$default-ReminderEngine$tick$2":I
    nop

    .line 193
    invoke-interface {v6, v5}, Lkotlinx/coroutines/sync/Mutex;->unlock(Ljava/lang/Object;)V

    .line 170
    .end local v5    # "owner$iv":Ljava/lang/Object;
    .end local v6    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    nop

    .line 124
    .end local v4    # "$i$f$withLock":I
    return-object v0

    .line 193
    .end local v3    # "$result":Ljava/lang/Object;
    .restart local v2    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .restart local p1    # "$result":Ljava/lang/Object;
    .restart local p2    # "$i$f$withLock":I
    .restart local p3    # "owner$iv":Ljava/lang/Object;
    :catchall_4c7
    move-exception v0

    move-object/from16 v3, p1

    move/from16 v4, p2

    move-object/from16 v5, p3

    move-object v6, v2

    goto :goto_4fc

    .end local p1    # "$result":Ljava/lang/Object;
    .end local p2    # "$i$f$withLock":I
    .end local p3    # "owner$iv":Ljava/lang/Object;
    .restart local v3    # "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .restart local v5    # "owner$iv":Ljava/lang/Object;
    :catchall_4d0
    move-exception v0

    move-object/from16 p1, v3

    move/from16 p2, v4

    move-object/from16 p3, v5

    move-object v6, v2

    .end local v3    # "$result":Ljava/lang/Object;
    .end local v4    # "$i$f$withLock":I
    .end local v5    # "owner$iv":Ljava/lang/Object;
    .restart local p1    # "$result":Ljava/lang/Object;
    .restart local p2    # "$i$f$withLock":I
    .restart local p3    # "owner$iv":Ljava/lang/Object;
    goto :goto_4fc

    .end local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .end local v2    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local p1    # "$result":Ljava/lang/Object;
    .end local p2    # "$i$f$withLock":I
    .end local p3    # "owner$iv":Ljava/lang/Object;
    .restart local v5    # "owner$iv":Ljava/lang/Object;
    .restart local v6    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .local v10, "$result":Ljava/lang/Object;
    .local v19, "$i$f$withLock":I
    .restart local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    :catchall_4d9
    move-exception v0

    move-object v3, v10

    move/from16 v4, v19

    move-object/from16 v1, v20

    goto :goto_4fc

    .end local v19    # "$i$f$withLock":I
    .end local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    .local v3, "$continuation":Lkotlin/coroutines/Continuation;
    .restart local v4    # "$i$f$withLock":I
    :catchall_4e0
    move-exception v0

    move-object/from16 v20, v3

    move/from16 v19, v4

    move-object v3, v10

    move-object/from16 v1, v20

    .end local v3    # "$continuation":Lkotlin/coroutines/Continuation;
    .end local v4    # "$i$f$withLock":I
    .restart local v19    # "$i$f$withLock":I
    .restart local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    goto :goto_4fc

    .end local v19    # "$i$f$withLock":I
    .end local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    .restart local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .restart local v4    # "$i$f$withLock":I
    :catchall_4e9
    move-exception v0

    move-object/from16 v20, v1

    move/from16 v19, v4

    move-object v3, v10

    .end local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .end local v4    # "$i$f$withLock":I
    .restart local v19    # "$i$f$withLock":I
    .restart local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    goto :goto_4fc

    .end local v6    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local v10    # "$result":Ljava/lang/Object;
    .end local v19    # "$i$f$withLock":I
    .end local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    .restart local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .local v3, "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .local v8, "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    :catchall_4f0
    move-exception v0

    move-object/from16 v20, v1

    move-object v10, v3

    move/from16 p1, v4

    move-object v6, v8

    .end local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .end local v3    # "$result":Ljava/lang/Object;
    .end local v4    # "$i$f$withLock":I
    .restart local v10    # "$result":Ljava/lang/Object;
    .restart local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    .local p1, "$i$f$withLock":I
    goto :goto_4fc

    .end local v8    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    .end local v10    # "$result":Ljava/lang/Object;
    .end local v20    # "$continuation":Lkotlin/coroutines/Continuation;
    .end local p1    # "$i$f$withLock":I
    .restart local v1    # "$continuation":Lkotlin/coroutines/Continuation;
    .restart local v3    # "$result":Ljava/lang/Object;
    .restart local v4    # "$i$f$withLock":I
    .restart local v6    # "$this$withLock_u24default$iv":Lkotlinx/coroutines/sync/Mutex;
    :catchall_4f8
    move-exception v0

    move-object/from16 v20, v1

    move-object v10, v3

    :goto_4fc
    invoke-interface {v6, v5}, Lkotlinx/coroutines/sync/Mutex;->unlock(Ljava/lang/Object;)V

    throw v0

    :pswitch_data_500
    .packed-switch 0x0
        :pswitch_d7
        :pswitch_c0
        :pswitch_9b
        :pswitch_7d
        :pswitch_45
        :pswitch_36
    .end packed-switch
.end method
