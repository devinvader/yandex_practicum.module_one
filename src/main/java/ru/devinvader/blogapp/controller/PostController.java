package ru.devinvader.blogapp.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.dto.CommentDto;
import ru.devinvader.blogapp.dto.CreateCommentRequestDto;
import ru.devinvader.blogapp.dto.CreatePostRequestDto;
import ru.devinvader.blogapp.dto.PostDto;
import ru.devinvader.blogapp.dto.PostListDto;
import ru.devinvader.blogapp.dto.UpdateCommentRequestDto;
import ru.devinvader.blogapp.dto.UpdatePostRequestDto;
import ru.devinvader.blogapp.service.AttachmentService;
import ru.devinvader.blogapp.service.CommentService;
import ru.devinvader.blogapp.service.PostService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

	@GetMapping
	public ResponseEntity<PostListDto> search(
			@RequestParam("search") String search,
			@RequestParam("pageNumber") Integer pageNumber,
			@RequestParam("pageSize") Integer pageSize) {
		return ResponseEntity.ok(PostListDto.builder().build());
	}

	@PostMapping("/{id}")
	public ResponseEntity<PostDto> getPost(
			@PathVariable("id") Long id) {
		return ResponseEntity.ok(PostDto.builder().build());
	}

	@PostMapping
	public ResponseEntity<PostDto> createPost(
			@RequestBody CreatePostRequestDto request) {
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@PutMapping("/{id}")
	public ResponseEntity<PostDto> updatePost(
			@PathVariable("id") Long id,
			@RequestBody UpdatePostRequestDto request) {
		return ResponseEntity.ok().build();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePost(
			@PathVariable("id") Long id) {
		return ResponseEntity.ok().build();
	}

	@PostMapping("/{id}/likes")
	public ResponseEntity<Integer> incrementEntity(
			@PathVariable("id") Long id) {
		return ResponseEntity.ok().body(1);
	}

	@PostMapping(path = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "application/json")
	public ResponseEntity<Void> updateImage(
			@PathVariable("id") Long id,
			@RequestParam("image") MultipartFile file) {
		return ResponseEntity.ok().build();
	}

	@GetMapping("/{id}/image")
	public ResponseEntity<byte[]> getImage(
			@PathVariable("id") Long id) {
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).build();
	}

	@GetMapping("/{id}/comments")
	public ResponseEntity<List<CommentDto>> getPostComments(
		@PathVariable("id") Long id
	) {
		return ResponseEntity.ok().build();
	}

	@GetMapping("/{id}/comments/{commentId}")
	public ResponseEntity<CommentDto> getPostComment(
		@PathVariable("id") Long id,
		@PathVariable("commentId") Long commentId) {
		return ResponseEntity.ok().build();
	}

	@PostMapping("/{id}/comments")
	public ResponseEntity<CommentDto> createComment(
		@PathVariable("id") Long id,
		@RequestBody CreateCommentRequestDto request) {
		return ResponseEntity.ok().build();
	}

	@PutMapping("/{id}/comments/{commentId}")
	public ResponseEntity<CommentDto> updateComment(
		@PathVariable("id") Long id,
		@PathVariable("commentId") Long commentId,
		@RequestBody UpdateCommentRequestDto request) {
		return ResponseEntity.ok().build();
	}

	@DeleteMapping("{id}/comments/{commentId}")
	public ResponseEntity<Void> deleteComment(
		@PathVariable("id") Long id,
		@PathVariable("commentId") Long commentId) {
		return ResponseEntity.ok().build();
	}
}
