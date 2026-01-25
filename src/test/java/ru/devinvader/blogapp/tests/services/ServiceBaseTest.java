package ru.devinvader.blogapp.tests.services;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.devinvader.blogapp.repository.CommentsRepository;
import ru.devinvader.blogapp.repository.ImagesRepository;
import ru.devinvader.blogapp.repository.PostsRepository;
import ru.devinvader.blogapp.repository.TagRepository;

@SpringBootTest
public class ServiceBaseTest {

    @MockitoBean
    private CommentsRepository commentsRepository;
    @MockitoBean
    private ImagesRepository imagesRepository;
    @MockitoBean
    private TagRepository tagRepository;
    @MockitoBean
    private PostsRepository postsRepository;
}
