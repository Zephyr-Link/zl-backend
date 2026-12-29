package com.zl.framework.exception.service;

import com.zl.framework.exception.base.BaseServiceException;
import com.zl.framework.exception.base.ErrorCode;

import java.io.Serial;

/**
 * 限流异常：触发频率限制时抛出，全局异常处理器映射为 HTTP 429
 * @Author GuihaoLv
 */
public class RateLimitException extends BaseServiceException {

    @Serial
    private static final long serialVersionUID = 1L;

    public RateLimitException() {
        super(ErrorCode.RATE_LIMIT_ERROR);
    }

    public RateLimitException(String message) {
        super(ErrorCode.RATE_LIMIT_ERROR.getCode(), message);
    }
}