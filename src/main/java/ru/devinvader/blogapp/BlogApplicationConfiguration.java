package ru.devinvader.blogapp;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import ru.devinvader.blogapp.configuration.DataSourceConfiguration;
import ru.devinvader.blogapp.configuration.CorsConfiguration;

@Configuration
@EnableWebMvc
@ComponentScan("ru.devinvader.blogapp")
@Import(CorsConfiguration.class)
public class BlogApplicationConfiguration {

}
