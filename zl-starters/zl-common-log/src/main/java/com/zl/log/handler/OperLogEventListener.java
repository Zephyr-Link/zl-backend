package com.zl.log.handler;

import com.zl.common.utils.ipUtils.AddressUtil;
import com.zl.log.event.OperLogEvent;
import com.zl.log.service.SysOperLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

/**
 * 操作日志事件消费者：异步落库，不阻塞主业务流程。
 * 事件由 LogAspect 发布，本监听器在独立线程池 asyncLogExecutor 中消费。
 */
@Slf4j
@RequiredArgsConstructor
public class OperLogEventListener {

    private final SysOperLogService sysOperLogService;

    /**
     * 异步消费操作日志事件，写入数据库。
     * @param operLog 操作日志事件
     */
    @Async("asyncLogExecutor")
    @EventListener
    public void onOperLog(OperLogEvent operLog) {
        try {
            // 远程查询操作地点（失败不阻断日志落库）
            operLog.setOperLocation(AddressUtil.getRealAddressByIP(operLog.getOperIp()));
            sysOperLogService.insertOperlog(operLog);
        } catch (Exception e) {
            // 落库失败仅记录本地日志，避免异步线程因异常中断
            log.error("操作日志异步落库失败: {}", e.getMessage(), e);
        }
    }
}