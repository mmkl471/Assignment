package com.example.uav.common;

/**
 * ═══════════════════════════════════════════════════════════════
 *  全局常量定义类
 * ═══════════════════════════════════════════════════════════════
 *
 *  这个类是干什么的？
 *  → 把项目中到处都要用的"固定数值"统一放在这里
 *  → 好处：要改数值时，只改这里就行，不用到处找
 *
 *  举个例子：
 *  → 代码里写 status = 1，别人看不懂 1 是什么意思
 *  → 但如果写 status = Constants.STATUS_NORMAL，一看就懂是"正常状态"
 *
 *  为什么是 final？
 *  → final 表示这个类不能被继承，防止别人改坏它
 *
 *  为什么构造方法是 private？
 *  → 常量类不需要创建对象，直接用类名调用：Constants.STATUS_NORMAL
 * ═══════════════════════════════════════════════════════════════
 */
public final class Constants {

    /**
     * 私有构造方法 → 禁止别人 new Constants()
     * 因为常量类只需要用类名.常量名来访问，不需要创建对象
     */
    private Constants() {
        // 工具类，禁止实例化
    }

    // ──────────── 状态相关 ────────────

    /** 状态：正常（数据库里 status=1 表示正常） */
    public static final int STATUS_NORMAL = 1;

    /** 状态：停用（数据库里 status=0 表示停用） */
    public static final int STATUS_DISABLED = 0;

    // ──────────── 逻辑删除相关 ────────────

    /**
     * 逻辑删除：正常（deleted=0 表示这条数据还在）
     *
     * 什么是逻辑删除？
     * → 不是真的从数据库里删掉数据，而是把 deleted 改成 1
     * → 好处：数据可以恢复，不会真的丢失
     */
    public static final int NOT_DELETED = 0;

    /** 逻辑删除：已删除（deleted=1 表示这条数据已被"删除"） */
    public static final int DELETED = 1;

    // ──────────── AI 生成标志 ────────────

    /** AI 生成标志：手动录入（ai_generated=0 表示人工填写的） */
    public static final int AI_MANUAL = 0;

    /** AI 生成标志：AI 生成（ai_generated=1 表示由 AI 自动生成的） */
    public static final int AI_GENERATED = 1;

    // ──────────── 格式相关 ────────────

    /** 日期时间格式（用于把时间转成字符串显示给前端） */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    // 例如：2026-05-15 13:10:22
}
