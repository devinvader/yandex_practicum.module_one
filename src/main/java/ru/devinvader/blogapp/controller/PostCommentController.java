package ru.devinvader.blogapp.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.dto.CommentDto;
import ru.devinvader.blogapp.dto.CreateCommentRequestDto;
import ru.devinvader.blogapp.dto.UpdateCommentRequestDto;
import ru.devinvader.blogapp.service.CommentService;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class PostCommentController {

	private final CommentService commentService;

	@GetMapping
	public ResponseEntity<List<CommentDto>> getPostComments(@PathVariable("postId") Long postId) {
		List<CommentDto> comments = commentService.getPostComments(postId);
		return ResponseEntity.ok(comments);
	}

	@GetMapping("/{commentId}")
	public ResponseEntity<CommentDto> getPostComment(
			@PathVariable("postId") Long postId,
			@PathVariable("commentId") Long commentId) {
		CommentDto comment = commentService.getPostComment(postId, commentId);
		return ResponseEntity.ok(comment);
	}

	@PostMapping
	public ResponseEntity<CommentDto> createComment(
			@PathVariable("postId") Long postId,
			@RequestBody CreateCommentRequestDto request) {
		CommentDto comment = commentService.createComment(postId, request);
		return ResponseEntity.ok(comment);
	}

	@PutMapping("/{commentId}")
	public ResponseEntity<CommentDto> updateComment(
			@PathVariable("postId") Long postId,
			@PathVariable("commentId") Long commentId,
			@RequestBody UpdateCommentRequestDto request) {
		CommentDto comment = commentService.updateComment(postId, commentId, request);
		return ResponseEntity.ok(comment);
	}

	@DeleteMapping("/{commentId}")
	public ResponseEntity<Void> deleteComment(
			@PathVariable("postId") Long postId,
			@PathVariable("commentId") Long commentId) {
		commentService.deleteComment(postId, commentId);
		return ResponseEntity.ok().build();
	}
}