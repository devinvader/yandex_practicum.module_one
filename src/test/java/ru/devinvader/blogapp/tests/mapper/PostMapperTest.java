package ru.devinvader.blogapp.tests.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ru.devinvader.blogapp.config.MapperTestConfiguration;
import ru.devinvader.blogapp.domain.Post;
import ru.devinvader.blogapp.domain.Tag;
import ru.devinvader.blogapp.dto.CreatePostRequestDto;
import ru.devinvader.blogapp.dto.PostDto;
import ru.devinvader.blogapp.dto.UpdatePostRequestDto;
import ru.devinvader.blogapp.mapper.PostMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = MapperTestConfiguration.class)
class PostMapperTest {

    @Autowired
    private PostMapper postMapper;

    @Test
    void toDto_shouldConvertPostToPostDto() {
        // Assign
        Tag tag = Tag.builder().id(1L).name("тест").build();
        Post post = Post.builder()
                .id(1L)
                .title("Тестовый пост")
                .text("Текст тестового поста")
                .tags(List.of(tag))
                .likesCount(10)
                .commentsCount(5)
                .build();

        // Act
        PostDto postDto = postMapper.toDto(post);

        // Assert
        assertNotNull(postDto);
        assertEquals(post.getId(), postDto.getId());
        assertEquals(post.getTitle(), postDto.getTitle());
        assertEquals(post.getText(), postDto.getText());
        assertEquals(post.getTags().size(), postDto.getTags().size());
        assertEquals(post.getLikesCount(), postDto.getLikesCount());
        assertEquals(post.getCommentsCount(), postDto.getCommentsCount());
    }

    @Test
    void toPreviewDto_shouldConvertPostToPreviewPostDto() {
        // Assign
        Tag tag = Tag.builder().id(1L).name("тест").build();
        String longText = "a".repeat(150);
        Post post = Post.builder()
                .id(1L)
                .title("Тестовый пост")
                .text(longText)
                .tags(List.of(tag))
                .likesCount(10)
                .commentsCount(5)
                .build();

        // Act
        PostDto postDto = postMapper.toPreviewDto(post);

        // Assert
        assertNotNull(postDto);
        assertEquals(post.getId(), postDto.getId());
        assertEquals(post.getTitle(), postDto.getTitle());
        assertTrue(postDto.getText().endsWith("…"));
        assertEquals(129, postDto.getText().length());
        assertEquals(post.getTags().size(), postDto.getTags().size());
        assertEquals(post.getLikesCount(), postDto.getLikesCount());
        assertEquals(post.getCommentsCount(), postDto.getCommentsCount());
    }

    @Test
    void toDto_withCommentCount_shouldConvertPostToPostDtoWithSpecifiedCommentCount() {
        // Assign
        Tag tag = Tag.builder().id(1L).name("тест").build();
        Post post = Post.builder()
                .id(1L)
                .title("Тестовый пост")
                .text("Текст тестового поста")
                .tags(List.of(tag))
                .likesCount(10)
                .commentsCount(5)
                .build();
        Integer commentCount = 7;

        // Act
        PostDto postDto = postMapper.toDto(post, commentCount);

        // Assert
        assertNotNull(postDto);
        assertEquals(post.getId(), postDto.getId());
        assertEquals(post.getTitle(), postDto.getTitle());
        assertEquals(post.getText(), postDto.getText());
        assertEquals(post.getTags().size(), postDto.getTags().size());
        assertEquals(post.getLikesCount(), postDto.getLikesCount());
        assertEquals(commentCount, postDto.getCommentsCount());
    }

    @Test
    void toDomain_fromPostDto_shouldConvertPostDtoToPost() {
        // Assign
        String tagName = "тест";
        PostDto postDto = PostDto.builder()
                .id(1L)
                .title("Тестовый пост")
                .text("Текст тестового поста")
                .tags(List.of(tagName))
                .likesCount(10)
                .commentsCount(5)
                .build();

        // Act
        Post post = postMapper.toDomain(postDto);

        // Assert
        assertNotNull(post);
        assertEquals(postDto.getId(), post.getId());
        assertEquals(postDto.getTitle(), post.getTitle());
        assertEquals(postDto.getText(), post.getText());
        assertEquals(postDto.getTags().size(), post.getTags().size());
        assertEquals(postDto.getLikesCount(), post.getLikesCount());
        assertEquals(postDto.getCommentsCount(), post.getCommentsCount());
    }

    @Test
    void toDomain_fromCreatePostRequestDto_shouldConvertCreatePostRequestDtoToPost() {
        // Assign
        String tagName = "тест";
        CreatePostRequestDto createPostRequestDto = new CreatePostRequestDto();
        createPostRequestDto.setTitle("Тестовый пост");
        createPostRequestDto.setText("Текст тестового поста");
        createPostRequestDto.setTags(List.of(tagName));

        // Act
        Post post = postMapper.toDomain(createPostRequestDto);

        // Assert
        assertNotNull(post);
        assertEquals(createPostRequestDto.getTitle(), post.getTitle());
        assertEquals(createPostRequestDto.getText(), post.getText());
        assertEquals(createPostRequestDto.getTags().size(), post.getTags().size());
    }

    @Test
    void toDomain_fromUpdatePostRequestDto_shouldConvertUpdatePostRequestDtoToPost() {
        // Assign
        String tagName = "тест";
        UpdatePostRequestDto updatePostRequestDto = new UpdatePostRequestDto();
        updatePostRequestDto.setId(1L);
        updatePostRequestDto.setTitle("Обновленный пост");
        updatePostRequestDto.setText("Текст обновленного поста");
        updatePostRequestDto.setTags(List.of(tagName));

        // Act
        Post post = postMapper.toDomain(updatePostRequestDto);

        // Assert
        assertNotNull(post);
        assertEquals(updatePostRequestDto.getId(), post.getId());
        assertEquals(updatePostRequestDto.getTitle(), post.getTitle());
        assertEquals(updatePostRequestDto.getText(), post.getText());
        assertEquals(updatePostRequestDto.getTags().size(), post.getTags().size());
    }
}