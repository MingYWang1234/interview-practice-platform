package com.wmy.mianshipingtai.blackfilter;

import com.alibaba.nacos.api.annotation.NacosInjected;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.alibaba.nacos.api.config.listener.Listener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//Nacos 配置监听器，动态更新 IP 黑名单
@Slf4j
@Component
public class NacosListener implements InitializingBean {

    @NacosInjected
    private ConfigService configService;

    @NacosValue("${nacos.config.data-id:mianshipingtai}")
    private String dataId;

    @NacosValue("${nacos.config.group:DEFAULT_GROUP}")
    private String group;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("nacos 监听器启动");

        try {
            String config = configService.getConfigAndSignListener(dataId, group, 3000L, new Listener() {

                // 通过线程池异步处理黑名单变化的逻辑
                @Override
                public ExecutorService getExecutor() {
                    return executorService;
                }

                // 监听后续黑名单变化
                @Override
                public void receiveConfigInfo(String configInfo) {
                    log.info("监听到配置信息变化: {}", configInfo);
                    BlackIpUtils.rebuildBlackIp(configInfo);
                }
            });

            // 初始化黑名单
            BlackIpUtils.rebuildBlackIp(config);
        } catch (Exception e) {
            log.error("nacos 监听器初始化失败，将使用空黑名单", e);
            BlackIpUtils.rebuildBlackIp(null);
        }
    }
}