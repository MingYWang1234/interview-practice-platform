package com.wmy.mianshipingtai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 批量关联题库题目使用的线程池
 * <p>
 * 声明为 Bean 全局复用，避免每次请求都新建线程池。
 * 参数依据：写入数据库属于 IO 密集型，线程数可高于 CPU 核数，
 * 但必须小于数据库连接池上限（Druid max-active = 200）。
 */
@Configuration
public class ThreadPoolConfig {

    @Bean("batchAddExecutor")
    public ThreadPoolExecutor batchAddExecutor() {
        return new ThreadPoolExecutor(
                20,
                50,
                60L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(1000),
                new ThreadFactory() {
                    private final AtomicInteger seq = new AtomicInteger(1);

                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "batch-add-" + seq.getAndIncrement());
                        t.setDaemon(false);
                        return t;
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}
