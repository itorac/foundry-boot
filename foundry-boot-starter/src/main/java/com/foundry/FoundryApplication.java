package com.foundry;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动程序
 * 
 * @author itorac
 */
@Slf4j
@SpringBootApplication
public class FoundryApplication
{

    public static void main(String[] args)
    {
        SpringApplication.run(FoundryApplication.class, args);
        log.info("============================================");
        log.info("FoundryBoot管理系统启动成功");
        log.info("============================================");
    }
}