package ru.devinvader.blogapp.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "ru.devinvader.blogapp.mapper")
public class TestMapperConfiguration {
}