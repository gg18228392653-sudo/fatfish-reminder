.class final Lcom/dayu/xueyetixing/MainActivity$App$3$6$1$19;
.super Lkotlin/jvm/internal/Lambda;
.source "MainActivity.kt"

# interfaces
.implements Lkotlin/jvm/functions/Function3;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lcom/dayu/xueyetixing/MainActivity$App$3;->invoke(Landroidx/compose/runtime/Composer;I)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x18
    name = null
.end annotation

.annotation system Ldalvik/annotation/Signature;
    value = {
        "Lkotlin/jvm/internal/Lambda;",
        "Lkotlin/jvm/functions/Function3<",
        "Landroidx/compose/foundation/layout/ColumnScope;",
        "Landroidx/compose/runtime/Composer;",
        "Ljava/lang/Integer;",
        "Lkotlin/Unit;",
        ">;"
    }
.end annotation

.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nMainActivity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MainActivity.kt\ncom/dayu/xueyetixing/MainActivity$App$3$6$1$19\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,285:1\n1855#2,2:286\n*S KotlinDebug\n*F\n+ 1 MainActivity.kt\ncom/dayu/xueyetixing/MainActivity$App$3$6$1$19\n*L\n216#1:286,2\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\u000b\u00a2\u0006\u0004\u0008\u0003\u0010\u0004"
    }
    d2 = {
        "<anonymous>",
        "",
        "Landroidx/compose/foundation/layout/ColumnScope;",
        "invoke",
        "(Landroidx/compose/foundation/layout/ColumnScope;Landroidx/compose/runtime/Composer;I)V"
    }
    k = 0x3
    mv = {
        0x1,
        0x9,
        0x0
    }
    xi = 0x30
.end annotation


# instance fields
.field final synthetic this$0:Lcom/dayu/xueyetixing/MainActivity;


# direct methods
.method constructor <init>(Lcom/dayu/xueyetixing/MainActivity;)V
    .registers 3

    iput-object p1, p0, Lcom/dayu/xueyetixing/MainActivity$App$3$6$1$19;->this$0:Lcom/dayu/xueyetixing/MainActivity;

    const/4 v0, 0x3

    invoke-direct {p0, v0}, Lkotlin/jvm/internal/Lambda;-><init>(I)V

    return-void
.end method


# virtual methods
.method public bridge synthetic invoke(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .registers 7
    .param p1, "p1"    # Ljava/lang/Object;
    .param p2, "p2"    # Ljava/lang/Object;
    .param p3, "p3"    # Ljava/lang/Object;

    .line 215
    move-object v0, p1

    check-cast v0, Landroidx/compose/foundation/layout/ColumnScope;

    move-object v1, p2

    check-cast v1, Landroidx/compose/runtime/Composer;

    move-object v2, p3

    check-cast v2, Ljava/lang/Number;

    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    move-result v2

    invoke-virtual {p0, v0, v1, v2}, Lcom/dayu/xueyetixing/MainActivity$App$3$6$1$19;->invoke(Landroidx/compose/foundation/layout/ColumnScope;Landroidx/compose/runtime/Composer;I)V

    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method public final invoke(Landroidx/compose/foundation/layout/ColumnScope;Landroidx/compose/runtime/Composer;I)V
    .locals 5
    iget-object v0, p0, Lcom/dayu/xueyetixing/MainActivity$App$3$6$1$19;->this$0:Lcom/dayu/xueyetixing/MainActivity;
    sget-object v1, Lcom/dayu/xueyetixing/ReminderType;->EVENT:Lcom/dayu/xueyetixing/ReminderType;
    new-instance v2, Lcom/dayu/xueyetixing/MainActivity$App$3$6$1$19$1$1;
    invoke-direct {v2, v0, v1}, Lcom/dayu/xueyetixing/MainActivity$App$3$6$1$19$1$1;-><init>(Lcom/dayu/xueyetixing/MainActivity;Lcom/dayu/xueyetixing/ReminderType;)V
    const-string v0, "提醒通知"
    const-string v1, "声音与振动"
    const/16 v3, 0x30
    invoke-static {v0, v1, v2, p2, v3}, Lcom/dayu/xueyetixing/MainActivityKt;->access$Setting(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Landroidx/compose/runtime/Composer;I)V
    return-void
.end method
