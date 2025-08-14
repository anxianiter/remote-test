package com.example.ems.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.example.ems.mapper")
public class MybatisPlusConfig {
}