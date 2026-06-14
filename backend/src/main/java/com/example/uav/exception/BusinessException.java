package com.example.uav.exception;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 【业务异常类（Business Exception）】
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 这个类是干什么的？
 *   → 它是一个"自定义异常类"，用来表示业务中可以预见的错误
 *   → 比如：注册编号重复、无人机不存在、参数不合法等
 *   → 这些错误不是"程序 bug"，而是"业务规则不允许"
 *
 * 为什么要用它？
 *   → Java 自带的 Exception 太笼统，无法区分"业务错误"和"系统故障"
 *   → 用自定义异常可以携带错误码（code），方便前端根据错误码显示不同的提示
 *   → 就像医院里分科室，不同类型的错误走不同的处理流程
 *
 * 怎么用？
 *   → 在 Service 层的业务逻辑中，遇到问题时直接 throw 出去：
 *     throw new BusinessException("注册编号已存在");
 *     throw new BusinessException(404, "无人机不存在");
 *   → 异常会被 GlobalExceptionHandler 统一捕获并返回给前端
 *
 * 和 RuntimeException 的关系：
 *   → BusinessException 继承自 RuntimeException（运行时异常）
 *   → 运行时异常不需要在方法签名上声明 throws，代码更简洁
 *   → Spring 的事务管理默认只对 RuntimeException 回滚
 *
 * ═══════════════════════════════════════════════════════════════════════════════
 */
public class BusinessException extends RuntimeException { // → 继承 RuntimeException，表示这是一个运行时异常

    // → 错误码，用来告诉前端具体是什么类型的错误
    //   比如 404 表示"找不到"，400 表示"参数错误"，500 表示"服务器内部错误"
    private final int code;

    /**
     * 构造业务异常（使用默认状态码 500）。
     * → 500 是最通用的错误码，表示"服务器内部错误"
     * → 当你不确定用什么错误码时，用这个就行
     *
     * @param message 错误消息 → 就是给用户看的提示文字，比如 "注册编号已存在"
     */
    public BusinessException(String message) {
        super(message); // → 调用父类 RuntimeException 的构造方法，设置异常消息
        this.code = 500; // → 默认错误码 500
    }

    /**
     * 构造业务异常（自定义状态码）。
     * → 当你需要更精确的错误码时用这个
     * → 比如 404 表示"资源不存在"，400 表示"参数错误"
     *
     * @param code    状态码 → HTTP 风格的状态码
     * @param message 错误消息 → 给用户看的提示文字
     */
    public BusinessException(int code, String message) {
        super(message); // → 设置异常消息
        this.code = code; // → 设置自定义错误码
    }

    /**
     * 获取业务状态码。
     * → GlobalExceptionHandler 会调用这个方法获取错误码，然后返回给前端
     *
     * @return 状态码（比如 400、404、500）
     */
    public int getCode() {
        return code;
    }
}
