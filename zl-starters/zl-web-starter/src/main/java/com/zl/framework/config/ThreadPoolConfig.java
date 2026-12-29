package com.zl.framework.config;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import com.zl.common.utils.jucUtils.Threads;
import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
* 自定义线程池配置
* - 统一 TaskDecorator 传递 MDC（traceId 等）到异步线程
* - 优雅停机（等待队列任务完成）
* @Author GuihaoLv
**/
@AutoConfiguration
@EnableAsync
public class ThreadPoolConfig
{
    // 核心线程数 = cpu 核心数 + 1
    private final int corePoolSize = Runtime.getRuntime().availableProcessors() + 1;

    // 队列最大长度
    private int queueCapacity = 1000;

    // 线程池维护线程所允许的空闲时间
    private int keepAliveSeconds = 300;

    // 优雅停机：最多等待队列中任务完成的秒数
    private int awaitTerminationSeconds = 30;

    /**
     * 任务装饰器：将主线程的 MDC 上下文（traceId 等）复制到工作线程，
     * 任务执行完毕后清理，避免线程复用导致的上下文串号。
     */
    @Bean
    public TaskDecorator mdcTaskDecorator() {
        return runnable -> {
            Map<String, String> contextMap = MDC.getCopyOfContextMap();
            return () -> {
                try {
                    if (contextMap != null) {
                        MDC.setContextMap(contextMap);
                    }
                    runnable.run();
                } finally {
                    MDC.clear();
                }
            };
        };
    }

    /**
     * 通用任务线程池
     * @return
     */
    @Bean(name = "threadPoolTaskExecutor")
    public ThreadPoolTaskExecutor threadPoolTaskExecutor(TaskDecorator mdcTaskDecorator)
    {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setMaxPoolSize(corePoolSize*2);
        executor.setCorePoolSize(corePoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix("task-pool-");
        executor.setTaskDecorator(mdcTaskDecorator);
        // 优雅停机：等待队列中任务执行完毕，避免异步任务丢失
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitTerminationSeconds);
        // 线程池对拒绝任务(无线程可用)的处理策略
        //当线程池满了，新任务无法加入时，CallerRunsPolicy 让提交任务的线程（即调用方线程）直接执行该任务，
        // 而不是丢弃或抛出异常，从而保证任务不会丢失。
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return executor;
    }

    /**
     * 异步日志专用线程池：有界队列 + 调用方兜底，隔离日志落库对业务线程池的影响
     */
    @Bean(name = "asyncLogExecutor")
    public ThreadPoolTaskExecutor asyncLogExecutor(TaskDecorator mdcTaskDecorator) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix("async-log-");
        executor.setTaskDecorator(mdcTaskDecorator);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitTerminationSeconds);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return executor;
    }

    /**
     * 执行周期性或定时任务
     */
    @Bean(name = "scheduledExecutorService")
    protected ScheduledExecutorService scheduledExecutorService()
    {
        //这里没有最大线程数的概念，所有线程都属于核心线程。
        return new ScheduledThreadPoolExecutor(corePoolSize,
                new BasicThreadFactory.Builder().namingPattern("schedule-pool-%d") //设置线程名称，方便排查日志。
                        .daemon(true).build(), //daemon(true) 使线程池中的线程成为 守护线程，即 JVM 退出时不会阻止进程终止。
                new ThreadPoolExecutor.CallerRunsPolicy()) //使用 CallerRunsPolicy，避免任务丢失。会让提交任务的线程（调用方线程）直接执行该任务，避免任务丢失。
        {
            //任务执行完毕后，调用 Threads.printException(r, t)，捕获并记录异常，确保线程池不会因为未捕获的异常而崩溃。
            @Override
            protected void afterExecute(Runnable r, Throwable t)
            {
                super.afterExecute(r, t);
                Threads.printException(r, t);
            }
        };
    }
}