package ru.devinvader.blogapp.tests.services;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ru.devinvader.blogapp.config.ServiceTestConfiguration;
import ru.devinvader.blogapp.domain.Comment;
import ru.devinvader.blogapp.dto.CommentDto;
import ru.devinvader.blogapp.dto.CreateCommentRequestDto;
import ru.devinvader.blogapp.dto.UpdateCommentRequestDto;
import ru.devinvader.blogapp.exceptions.CommentNotFoundException;
import ru.devinvader.blogapp.repository.CommentsRepository;
import ru.devinvader.blogapp.service.CommentService;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig({ ServiceTestConfiguration.class })
class CommentServiceTest {

	@Autowired
	private CommentsRepository commentRepository;

	@Autowired
	private CommentService commentService;

	@AfterEach
	void resetMocks() {
		reset(commentRepository);
	}

	@Test
	void getPostComments_shouldReturnCommentsForPost() {
		// Assign
		Long postId = 1L;
		Comment comment1 = Comment.builder().id(1L).postId(postId).text("Комментарий 1").build();
		Comment comment2 = Comment.builder().id(2L).postId(postId).text("Комментарий 2").build();
		List<Comment> comments = List.of(comment1, comment2);
		CommentDto commentDto1 = CommentDto.builder().id(1L).postId(postId).text("Комментарий 1").build();
		CommentDto commentDto2 = CommentDto.builder().id(2L).postId(postId).text("Комментарий 2").build();
		List<CommentDto> expectedCommentDtos = List.of(commentDto1, commentDto2);

		when(commentRepository.findByPostId(postId)).thenReturn(comments);

		// Act
		List<CommentDto> result = commentService.getPostComments(postId);

		// Assert
		assertEquals(expectedCommentDtos, result);
		verify(commentRepository).findByPostId(postId);
	}

	@Test
	void getPostComment_whenFoundAndBelongsToPost_shouldReturnComment() {
		// Assign
		Long postId = 1L;
		Long commentId = 1L;
		Comment comment = Comment.builder().id(commentId).postId(postId).text("Комментарий").build();
		CommentDto commentDto = CommentDto.builder().id(commentId).postId(postId).text("Комментарий").build();

		when(commentRepository.findById(commentId)).thenReturn(Optional.of(comment));

		// Act
		CommentDto result = commentService.getPostComment(postId, commentId);

		// Assert
		assertEquals(commentDto, result);
		verify(commentRepository).findById(commentId);
	}

	@Test
	void getPostComment_whenCommentNotFound_shouldThrowCommentNotFoundException() {
		// Assign
		Long postId = 1L;
		Long commentId = 1L;

		when(commentRepository.findById(commentId)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(CommentNotFoundException.class, () -> commentService.getPostComment(postId, commentId));
		verify(commentRepository).findById(commentId);
	}

	@Test
	void createComment_shouldCreateAndReturnComment() {
		// Assign
		CreateCommentRequestDto requestDto = CreateCommentRequestDto.builder()
				.text("Комментарий")
				.postId(1L)
				.build();
		Comment commentDomain = Comment.builder().postId(requestDto.getPostId()).text(requestDto.getText()).build();
		Comment createdComment = Comment.builder().id(1L).postId(requestDto.getPostId()).text(requestDto.getText())
				.build();
		CommentDto commentDto = CommentDto.builder().id(1L).postId(requestDto.getPostId()).text(requestDto.getText())
				.build();

		when(commentRepository.create(commentDomain)).thenReturn(createdComment);

		// Act
		CommentDto result = commentService.createComment(requestDto.getPostId(), requestDto);

		// Assert
		assertEquals(commentDto, result);
		verify(commentRepository).create(commentDomain);
	}

	@Test
	void updateComment_shouldUpdateAndReturnComment() {
		// Assign
		UpdateCommentRequestDto requestDto = UpdateCommentRequestDto.builder()
				.id(1L)
				.postId(1L)
				.text("Комментарий измененный")
				.build();
		Comment updatedComment = Comment.builder().id(requestDto.getId()).postId(requestDto.getPostId()).text(requestDto.getText()).build();
		CommentDto commentDto = CommentDto.builder().id(requestDto.getId()).postId(requestDto.getPostId()).text(requestDto.getText()).build();

		when(commentRepository.findById(requestDto.getId())).thenReturn(Optional.of(updatedComment));
		when(commentRepository.update(updatedComment)).thenReturn(Optional.of(updatedComment));

		// Act
		CommentDto result = commentService.updateComment(requestDto.getPostId(), requestDto.getId(), requestDto);

		// Assert
		assertEquals(commentDto, result);
		verify(commentRepository).update(updatedComment);
	}

	@Test
	void updateComment_shouldThrowCommentNotFoundExceptionWhenCommentNotFound() {
		// Assign
		Long postId = 1L;
		Long commentId = 1L;
		UpdateCommentRequestDto requestDto = UpdateCommentRequestDto.builder()
				.id(commentId)
				.postId(postId)
				.text("Комментарий измененный")
				.build();

		when(commentRepository.findById(commentId)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(CommentNotFoundException.class, () -> commentService.updateComment(postId, commentId, requestDto));
		verify(commentRepository).findById(commentId);
	}

	@Test
	void deleteComment_shouldDeleteComment() {
		// Assign
		Long postId = 1L;
		Long commentId = 1L;

		when(commentRepository.delete(commentId)).thenReturn(true);

		// Act
		commentService.deleteComment(postId, commentId);

		// Assert
		verify(commentRepository).delete(commentId);
	}

	@Test
	void deleteComment_whenCommentNotFound_shouldThrowCommentNotFoundException() {
		// Assign
		Long postId = 1L;
		Long commentId = 1L;

		when(commentRepository.delete(commentId)).thenReturn(false);

		// Act & Assert
		assertThrows(CommentNotFoundException.class, () -> commentService.deleteComment(postId, commentId));
	}

	@Test
	void countPostComments_shouldReturnCommentCount() {
		// Assign
		Long postId = 1L;
		Integer expectedCount = 5;

		when(commentRepository.countByPostId(postId)).thenReturn(expectedCount);

		// Act
		Integer result = commentService.countPostComments(postId);

		// Assert
		assertEquals(expectedCount, result);
		verify(commentRepository).countByPostId(postId);
	}
}