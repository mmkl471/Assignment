package com.example.uav.common;

import lombok.Getter;

/**
 * ═══════════════════════════════════════════════════════════════
 *  统一 API 响应封装类
 * ═══════════════════════════════════════════════════════════════
 *
 *  这个类是干什么的？
 *  → 所有返回给前端的 JSON 数据，都用这个类包装成统一格式
 *
 *  返回格式长这样：
 *  {
 *      "code": 200,        ← 状态码（200=成功，其他=失败）
 *      "msg": "操作成功",   ← 提示消息
 *      "data": { ... }     ← 实际数据（可以是任意类型）
 *  }
 *
 *  为什么要统一格式？
 *  → 前端只需要一套解析逻辑，不管成功还是失败，格式都一样
 *
 *  怎么用？
 *  → 成功：R.ok(data)       → {"code":200, "msg":"操作成功", "data":...}
 *  → 失败：R.fail("出错了")  → {"code":500, "msg":"出错了",   "data":null}
 *
 *  <T> 是什么？
 *  → 泛型，表示 data 可以是任意类型
 *  → 比如 R<UavDTO> 表示 data 里装的是无人机数据
 *  → 比如 R<PageResult> 表示 data 里装的是分页数据
 *
 *  @Getter 是什么？
 *  → Lombok 注解，自动生成 getter 方法（getCode(), getMsg(), getData()）
 * ═══════════════════════════════════════════════════════════════
 *
 * @param <T> 响应数据的类型（可以是任意类型）
 */
@Getter
public class R<T> {

    /** 状态码：200 表示成功，其他表示失败 */
    private final int code;

    /** 提示消息：告诉前端"操作成功"或"xxx错误" */
    private final T data;

    /** 响应数据：实际返回的数据，失败时为 null */
    private final String msg;

    /**
     * 私有构造方法 → 只能通过下面的 ok() / fail() 方法创建对象
     * 这样别人就不能随便乱造 R 对象了
     */
    private R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // ──────────── 成功的返回方式 ────────────

    /**
     * 返回成功（不带数据）。
     * 用法：return R.ok();
     * 结果：{"code": 200, "msg": "操作成功", "data": null}
     */
    public static <T> R<T> ok() {
        return new R<>(200, "操作成功", null);
    }

    /**
     * 返回成功（携带数据）。
     * 用法：return R.ok(uavDTO);
     * 结果：{"code": 200, "msg": "操作成功", "data": {id:1, model:"DJI"...}}
     *
     * @param data 要返回给前端的数据
     */
    public static <T> R<T> ok(T data) {
        return new R<>(200, "操作成功", data);
    }

    /**
     * 返回成功（自定义消息 + 数据）。
     * 用法：return R.ok("新增成功", null);
     * 结果：{"code": 200, "msg": "新增成功", "data": null}
     *
     * @param msg  自定义提示消息
     * @param data 要返回的数据
     */
    public static <T> R<T> ok(String msg, T data) {
        return new R<>(200, msg, data);
    }

    // ──────────── 失败的返回方式 ────────────

    /**
     * 返回失败（默认 500 错误码）。
     * 用法：return R.fail("注册编号已存在");
     * 结果：{"code": 500, "msg": "注册编号已存在", "data": null}
     *
     * @param msg 错误消息
     */
    public static <T> R<T> fail(String msg) {
        return new R<>(500, msg, null);
    }

    /**
     * 返回失败（自定义错误码）。
     * 用法：return R.fail(404, "无人机不存在");
     * 结果：{"code": 404, "msg": "无人机不存在", "data": null}
     *
     * @param code 自定义错误码（如 400=参数错误, 404=不存在, 500=服务器错误）
     * @param msg  错误消息
     */
    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg, null);
    }
}
