package ru.devinvader.blogapp.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.service.AttachmentService;

@RestController
@RequestMapping("/api/posts/{postId}/image")
@RequiredArgsConstructor
class PostImageController {

	private final AttachmentService imageService;

	@PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "application/json")
	public ResponseEntity<Void> updateImage(
			@PathVariable("postId") Long postId,
			@RequestParam("image") MultipartFile file) {
		imageService.update(postId, file);
		return ResponseEntity.ok().build();
	}

	@GetMapping
	public ResponseEntity<byte[]> getImage(@PathVariable("postId") Long postId) {
		byte[] postImage = imageService.getPostImage(postId);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(postImage);
	}
}