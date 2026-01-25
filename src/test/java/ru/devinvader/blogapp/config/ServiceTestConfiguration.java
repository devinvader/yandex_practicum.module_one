package ru.devinvader.blogapp.config;

import static org.mockito.Mockito.mock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import ru.devinvader.blogapp.repository.CommentsRepository;
import ru.devinvader.blogapp.repository.ImagesRepository;
import ru.devinvader.blogapp.repository.PostsRepository;
import ru.devinvader.blogapp.repository.TagRepository;

@Configuration
@Import(MapperTestConfiguration.class)
@ComponentScan("ru.devinvader.blogapp.service")
public class ServiceTestConfiguration {
	@Bean
	public CommentsRepository mockedCommentsRepository() {
		return mock(CommentsRepository.class);
	}

	@Bean
	public ImagesRepository mockedImagesRepository() {
		return mock(ImagesRepository.class);
	}

	@Bean
	public TagRepository mockedTagRepository() {
		return mock(TagRepository.class);
	}

	@Bean
	public PostsRepository mockedPostsRepository() {
		return mock(PostsRepository.class);
	}
}