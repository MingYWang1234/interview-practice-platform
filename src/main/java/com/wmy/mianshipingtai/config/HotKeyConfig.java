package com.wmy.mianshipingtai.config;

import com.jd.platform.hotkey.client.ClientStarter;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.region.Region;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

//HotKey配置
@Configuration
@Data
@ConfigurationProperties(prefix="hotkey")
public class HotKeyConfig {

   private String etcdServer="http://127.0.0.1:2379";

   private String appName="app";

   private int caffeineSize=10000;

   private long pushPeriod=1000L;


   @Bean
   public void initHotKey() {
      ClientStarter.Builder builder=new ClientStarter.Builder();
      ClientStarter starter =builder.setAppName(appName)
              .setCaffeineSize(caffeineSize)
              .setPushPeriod(pushPeriod)
              .setEtcdServer(etcdServer)
              .build();
      starter.startPipeline();
   }
}

