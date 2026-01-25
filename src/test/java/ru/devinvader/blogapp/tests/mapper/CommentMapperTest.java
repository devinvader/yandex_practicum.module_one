package ru.devinvader.blogapp.tests.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ru.devinvader.blogapp.config.MapperTestConfiguration;
import ru.devinvader.blogapp.domain.Comment;
import ru.devinvader.blogapp.dto.CommentDto;
import ru.devinvader.blogapp.dto.CreateCommentRequestDto;
import ru.devinvader.blogapp.dto.UpdateCommentRequestDto;
import ru.devinvader.blogapp.mapper.CommentMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = MapperTestConfiguration.class)
class CommentMapperTest {

    @Autowired
    private CommentMapper commentMapper;

    @Test
    void toDto_shouldConvertCommentToCommentDto() {
        // Assign
        Comment comment = Comment.builder()
                .id(1L)
                .text("Тестовый комментарий")
                .postId(1L)
                .build();

        // Act
        CommentDto commentDto = commentMapper.toDto(comment);

        // Assert
        assertNotNull(commentDto);
        assertEquals(comment.getId(), commentDto.getId());
        assertEquals(comment.getText(), commentDto.getText());
        assertEquals(comment.getPostId(), commentDto.getPostId());
    }

    @Test
    void toDomain_fromCommentDto_shouldConvertCommentDtoToComment() {
        // Assign
        CommentDto commentDto = CommentDto.builder()
                .id(1L)
                .text("Тестовый комментарий")
                .postId(1L)
                .build();

        // Act
        Comment comment = commentMapper.toDomain(commentDto);

        // Assert
        assertNotNull(comment);
        assertEquals(commentDto.getId(), comment.getId());
        assertEquals(commentDto.getText(), comment.getText());
        assertEquals(commentDto.getPostId(), comment.getPostId());
    }

    @Test
    void toDomain_fromCreateCommentRequestDto_shouldConvertCreateCommentRequestDtoToComment() {
        // Assign
        CreateCommentRequestDto createCommentRequestDto = new CreateCommentRequestDto();
        createCommentRequestDto.setText("Тестовый комментарий");
        createCommentRequestDto.setPostId(1L);

        // Act
        Comment comment = commentMapper.toDomain(createCommentRequestDto);

        // Assert
        assertNotNull(comment);
        assertEquals(createCommentRequestDto.getText(), comment.getText());
        assertEquals(createCommentRequestDto.getPostId(), comment.getPostId());
    }

    @Test
    void toDomain_fromUpdateCommentRequestDto_shouldConvertUpdateCommentRequestDtoToComment() {
        // Assign
        UpdateCommentRequestDto updateCommentRequestDto = new UpdateCommentRequestDto();
        updateCommentRequestDto.setId(1L);
        updateCommentRequestDto.setText("Обновленный комментарий");
        updateCommentRequestDto.setPostId(1L);

        // Act
        Comment comment = commentMapper.toDomain(updateCommentRequestDto);

        // Assert
        assertNotNull(comment);
        assertEquals(updateCommentRequestDto.getId(), comment.getId());
        assertEquals(updateCommentRequestDto.getText(), comment.getText());
        assertEquals(updateCommentRequestDto.getPostId(), comment.getPostId());
    }
}