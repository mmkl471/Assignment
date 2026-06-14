package com.example.uav.exception;

import com.example.uav.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 *
 * 作用：统一捕获系统中所有异常，转换成统一格式返回给前端
 * 位置：Controller 层抛出的异常都会被这里捕获
 *
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody
 *   → 表示这是一个全局异常处理类
 *   → 返回值自动转成 JSON
 *
 * @ExceptionHandler 指定处理哪种类型的异常
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常（自己抛出的 BusinessException）
     */
    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常：{}", e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@RequestBody + @Valid）
     * 场景：前端提交 JSON 数据，字段校验失败时触发
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String errorMsg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败：{}", errorMsg);
        return R.fail(400, errorMsg);
    }

    /**
     * 处理表单参数绑定异常（@ModelAttribute + @Valid）
     * 场景：前端提交表单数据，字段校验失败时触发
     */
    @ExceptionHandler(BindException.class)
    public R<Void> handleBindException(BindException e) {
        String errorMsg = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数绑定失败：{}", errorMsg);
        return R.fail(400, errorMsg);
    }

    /**
     * 处理所有其他未捕获的异常
     * 作用：兜底，防止异常信息直接暴露给前端
     */
    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e) {
        log.error("系统异常：", e);
        return R.fail("系统异常，请联系管理员");
    }
}
