package com.chen.chenojbackendjudgeservice;

import com.chen.chenojbackendjudgeservice.rabbitmq.InitRabbitMq;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 主类（项目启动入口）
 */
// todo 如需开启 Redis，须移除 exclude 中的内容
//@SpringBootApplication(exclude = {RedisAutoConfiguration.class})
@SpringBootApplication
@EnableScheduling
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
@ComponentScan("com.chen")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.chen.chenojbackendserviceclient.service"})
public class ChenBackendJudgeServiceApplication {

    public static void main(String[] args) {
        //启动消息队列
        InitRabbitMq.doInit();
        SpringApplication.run(ChenBackendJudgeServiceApplication.class, args);
    }
}
