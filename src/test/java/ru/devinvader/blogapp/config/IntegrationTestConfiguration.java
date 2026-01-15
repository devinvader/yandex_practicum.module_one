package ru.devinvader.blogapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import ru.devinvader.blogapp.configuration.RestConfiguration;
import ru.devinvader.blogapp.repository.CommentsRepository;
import ru.devinvader.blogapp.repository.ImagesRepository;
import ru.devinvader.blogapp.repository.PostsRepository;
import ru.devinvader.blogapp.repository.TagRepository;
import ru.devinvader.blogapp.repository.impl.JdbcH2CommentRepository;
import ru.devinvader.blogapp.repository.impl.JdbcH2ImageRepository;
import ru.devinvader.blogapp.repository.impl.JdbcH2PostRepository;
import ru.devinvader.blogapp.repository.impl.JdbcH2TagRepository;

@Configuration
@EnableWebMvc
@Import({
		TestDataSourceConfiguration.class,
		RestConfiguration.class,
		MapperTestConfiguration.class
})
@ComponentScan({
		"ru.devinvader.blogapp.controller",
		"ru.devinvader.blogapp.service",
		"ru.devinvader.blogapp.advice"
})
public class IntegrationTestConfiguration {

	@Bean
	@Primary
	public PostsRepository postsRepository(NamedParameterJdbcTemplate jdbcTemplate, CommentsRepository commentsRepository, TagRepository tagRepository) {
		return new JdbcH2PostRepository(jdbcTemplate, commentsRepository, tagRepository);
	}

	@Bean
	@Primary
	public CommentsRepository commentRepository(NamedParameterJdbcTemplate jdbcTemplate) {
		return new JdbcH2CommentRepository(jdbcTemplate);
	}

	@Bean
	@Primary
	public ImagesRepository imagesRepository(NamedParameterJdbcTemplate jdbcTemplate) {
		return new JdbcH2ImageRepository(jdbcTemplate);
	}

	@Bean
	@Primary
	public TagRepository tagRepository(NamedParameterJdbcTemplate jdbcTemplate) {
		return new JdbcH2TagRepository(jdbcTemplate);
	}
}