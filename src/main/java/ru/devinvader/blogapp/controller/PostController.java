package ru.devinvader.blogapp.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.dto.CreatePostRequestDto;
import ru.devinvader.blogapp.dto.PageResponseDto;
import ru.devinvader.blogapp.dto.PostDto;
import ru.devinvader.blogapp.dto.UpdatePostRequestDto;
import ru.devinvader.blogapp.service.PostService;

import org.springframework.http.HttpStatus;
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

	private final PostService postService;

	@GetMapping
	public ResponseEntity<PageResponseDto<PostDto>> search(
			@RequestParam("search") String search,
			@RequestParam("pageNumber") Integer pageNumber,
			@RequestParam("pageSize") Integer pageSize) {
		PageResponseDto<PostDto> searchedPage = postService.search(search, pageNumber, pageSize);
		return ResponseEntity.ok(searchedPage);
	}

	@GetMapping("/{id}")
	public ResponseEntity<PostDto> getPost(
			@PathVariable("id") Long id) {
		PostDto post = postService.getPost(id);
		return ResponseEntity.ok(post);
	}

	@PostMapping
	public ResponseEntity<PostDto> createPost(
			@RequestBody CreatePostRequestDto request) {
		PostDto post = postService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(post);
	}

	@PutMapping("/{id}")
	public ResponseEntity<PostDto> updatePost(
			@PathVariable("id") Long id,
			@RequestBody UpdatePostRequestDto request) {
		PostDto updatedPost = postService.update(request);
		return ResponseEntity.ok(updatedPost);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePost(
			@PathVariable("id") Long id) {
		postService.delete(id);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/{id}/likes")
	public ResponseEntity<Integer> incrementEntity(
			@PathVariable("id") Long id) {
		return ResponseEntity.ok().body(postService.incrementLikes(id));
	}
}
