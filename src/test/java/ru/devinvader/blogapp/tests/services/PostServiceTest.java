package ru.devinvader.blogapp.tests.services;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ru.devinvader.blogapp.config.ServiceTestConfiguration;
import ru.devinvader.blogapp.domain.PageResult;
import ru.devinvader.blogapp.domain.Post;
import ru.devinvader.blogapp.dto.CreatePostRequestDto;
import ru.devinvader.blogapp.dto.PageResponseDto;
import ru.devinvader.blogapp.dto.PostDto;
import ru.devinvader.blogapp.dto.UpdatePostRequestDto;
import ru.devinvader.blogapp.exceptions.PostNotFoundException;
import ru.devinvader.blogapp.repository.PostsRepository;
import ru.devinvader.blogapp.repository.search.SearchSpecification;
import ru.devinvader.blogapp.service.PostService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig({ ServiceTestConfiguration.class })
class PostServiceTest {

	@Autowired
	private PostsRepository postRepository;

	@Autowired
	private PostService postService;

	@AfterEach
	void resetMocks() {
		reset(postRepository);
	}

	@Test
	void givenCreatePostDto_whenCreate_thenShouldCallRepositoryAndMapper() {
		// Assign
		CreatePostRequestDto createPostDto = CreatePostRequestDto.builder()
				.title("Test Title")
				.text("Test Text")
				.tags(new ArrayList<>())
				.build();
		Post postDomain = Post.builder()
				.title("Test Title")
				.text("Test Text")
				.tags(new ArrayList<>())
				.build();
		Post createdPost = Post.builder()
				.id(1L)
				.title("Test Title")
				.text("Test Text")
				.tags(new ArrayList<>())
				.build();
		PostDto postDto = PostDto.builder()
				.id(1L)
				.title("Test Title")
				.text("Test Text")
				.tags(new ArrayList<>())
				.likesCount(0)
				.commentsCount(0)
				.build();

		when(postRepository.create(postDomain)).thenReturn(createdPost);

		// Act
		PostDto result = postService.create(createPostDto);

		// Assert
		assertEquals(postDto, result);
		verify(postRepository).create(postDomain);
	}

	@Test
	void givenPostId_whenGetPost_thenShouldReturnPostDto() {
		// Assign
		Long postId = 1L;
		Post post = Post.builder()
				.id(postId)
				.title("Test Title")
				.text("Test Text")
				.tags(new ArrayList<>())
				.commentsCount(0)
				.likesCount(0)
				.build();
		PostDto postDto = PostDto.builder()
				.id(postId)
				.title("Test Title")
				.text("Test Text")
				.tags(new ArrayList<>())
				.likesCount(0)
				.commentsCount(0)
				.build();

		when(postRepository.findById(postId)).thenReturn(Optional.of(post));

		// Act
		PostDto result = postService.getPost(postId);

		// Assert
		assertEquals(postDto, result);
		verify(postRepository).findById(postId);
	}

	@Test
	void givenNonExistentPostId_whenGetPost_thenShouldThrowPostNotFoundException() {
		// Assign
		Long postId = 1L;

		when(postRepository.findById(postId)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(PostNotFoundException.class, () -> postService.getPost(postId));
		verify(postRepository).findById(postId);
	}

	@Test
	void givenNonExistentUpdatePostDto_whenUpdate_thenShouldThrowPostNotFoundException() {
		// Assign
		UpdatePostRequestDto updatePostDto = UpdatePostRequestDto.builder()
				.id(1L)
				.title("Updated Title")
				.text("Updated Text")
				.tags(new ArrayList<>())
				.build();
		Post postDomain = Post.builder()
				.id(updatePostDto.getId())
				.title(updatePostDto.getTitle())
				.text(updatePostDto.getText())
				.tags(new ArrayList<>())
				.build();

		when(postRepository.update(postDomain)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(PostNotFoundException.class, () -> postService.update(updatePostDto));
		verify(postRepository).update(postDomain);
	}

	@Test
	void givenPostId_whenDelete_thenShouldCallRepositoryDelete() {
		// Assign
		Long postId = 1L;

		when(postRepository.delete(postId)).thenReturn(true);

		// Act
		postService.delete(postId);

		// Assert
		verify(postRepository).delete(postId);
	}

	@Test
	void givenPostId_whenIncrementLikes_thenShouldReturnUpdatedLikesCount() {
		// Assign
		Long postId = 1L;
		Integer likesCount = 10;

		when(postRepository.incrementLikes(postId)).thenReturn(Optional.of(likesCount));

		// Act
		Integer result = postService.incrementLikes(postId);

		// Assert
		assertEquals(likesCount, result);
		verify(postRepository).incrementLikes(postId);
	}

	@Test
	void givenNonExistentPostId_whenIncrementLikes_thenShouldThrowPostNotFoundException() {
		// Assign
		Long postId = 1L;

		when(postRepository.incrementLikes(postId)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(PostNotFoundException.class, () -> postService.incrementLikes(postId));
		verify(postRepository).incrementLikes(postId);
	}

	@Test
	void givenExistentPostId_whenIsPostExists_thenShouldReturnTrue() {
		// Assign
		Long postId = 1L;

		when(postRepository.isExists(postId)).thenReturn(true);

		// Act
		boolean result = postService.isPostExists(postId);

		// Assert
		assertTrue(result);
		verify(postRepository).isExists(postId);
	}

	@Test
	void givenNonExistentPostId_whenIsPostExists_thenShouldReturnFalse() {
		// Assign
		Long postId = 1L;

		when(postRepository.isExists(postId)).thenReturn(false);

		// Act
		boolean result = postService.isPostExists(postId);

		// Assert
		assertFalse(result);
		verify(postRepository).isExists(postId);
	}

	@Test
	void givenUpdatePostDto_whenUpdate_thenShouldReturnUpdatedPostDto() {
		// Assign
		UpdatePostRequestDto updatePostDto = UpdatePostRequestDto.builder()
				.id(1L)
				.title("Updated Title")
				.text("Updated Text")
				.tags(new ArrayList<>())
				.build();
		Post postDomain = Post.builder()
				.id(updatePostDto.getId())
				.title(updatePostDto.getTitle())
				.text(updatePostDto.getText())
				.tags(new ArrayList<>())
				.build();
		Post updatedPost = Post.builder()
				.id(1L)
				.title("Updated Title")
				.text("Updated Text")
				.tags(new ArrayList<>())
				.commentsCount(0)
				.likesCount(0)
				.build();
		PostDto postDto = PostDto.builder()
				.id(1L)
				.title("Updated Title")
				.text("Updated Text")
				.tags(new ArrayList<>())
				.likesCount(0)
				.commentsCount(0)
				.build();

		when(postRepository.update(postDomain)).thenReturn(Optional.of(updatedPost));

		// Act
		PostDto result = postService.update(updatePostDto);

		// Assert
		assertEquals(postDto, result);
		verify(postRepository).update(postDomain);
	}
}