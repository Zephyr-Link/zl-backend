package com.zl.framework.config;

import com.zl.common.result.Result;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 统一响应增强：为 Result 回写 traceId（来自 TraceIdFilter 写入的 MDC）与时间戳
 *
 * 说明：
 * 1. Result 的静态工厂方法只填时间戳，不依赖 slf4j（保持 zl-core 零依赖）；
 * 2. 本 Advice 在 web 层统一回写 traceId，使每个 Result 响应都携带链路追踪ID；
 * 3. 兼容 Controller 直接返回 Result 与 GlobalExceptionHandler 返回的 ResponseEntity<Result>。
 *
 * @Author GuihaoLv
 */
@RestControllerAdvice
public class ResultTraceAdvice implements ResponseBodyAdvice<Result<?>> {

    /** 与 observability starter 的 TraceIdFilter 保持一致 */
    private static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    public boolean supports(MethodParameter returnType, Class converterType) {
        return Result.class.isAssignableFrom(returnType.getParameterType());
    }

    @Override
    public Result<?> beforeBodyWrite(Result<?> body, MethodParameter returnType, MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request,
            ServerHttpResponse response) {
        if (body == null) {
            return null;
        }
        if (body.getTraceId() == null) {
            body.setTraceId(MDC.get(TRACE_ID_MDC_KEY));
        }
        if (body.getTimestamp() == 0L) {
            body.setTimestamp(System.currentTimeMillis());
        }
        return body;
    }
}