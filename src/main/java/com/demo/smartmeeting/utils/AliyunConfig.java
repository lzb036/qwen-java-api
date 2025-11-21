package com.demo.smartmeeting.utils;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

//阿里云语音实时识别配置类
@Configuration
public class AliyunConfig {

    @Value("${aliyun.app-key}")
    private String appKey;

    @Value("${aliyun.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.gateway-url}")
    private String gatewayUrl;

    public String getAppKey() {
        return appKey;
    }

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public String getAccessKeySecret() {
        return accessKeySecret;
    }

    public String getGatewayUrl() {
        return gatewayUrl;
    }
}

