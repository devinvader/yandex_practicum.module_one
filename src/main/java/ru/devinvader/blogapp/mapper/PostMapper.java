package ru.devinvader.blogapp.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.domain.Post;
import ru.devinvader.blogapp.dto.CreatePostRequestDto;
import ru.devinvader.blogapp.dto.PostDto;
import ru.devinvader.blogapp.dto.UpdatePostRequestDto;

@Component
@RequiredArgsConstructor
public class PostMapper {

	private final TagMapper tagMapper;

	public PostDto toDto(Post post) {
		return PostDto.builder()
				.id(post.getId())
				.title(post.getTitle())
				.text(post.getText())
				.tags(post.getTags().stream().map(tagMapper::toDto).toList())
				.likesCount(post.getLikesCount())
				.commentsCount(post.getCommentsCount())
				.build();
	}

	public PostDto toPreviewDto(Post post) {
		return PostDto.builder()
				.id(post.getId())
				.title(post.getTitle())
				.text(truncate(post.getText()))
				.tags(post.getTags().stream().map(tagMapper::toDto).toList())
				.likesCount(post.getLikesCount())
				.commentsCount(post.getCommentsCount())
				.build();
	}

	public PostDto toDto(Post post, Integer commentCounts) {
		return PostDto.builder()
				.id(post.getId())
				.title(post.getTitle())
				.text(post.getText())
				.tags(post.getTags().stream().map(tagMapper::toDto).toList())
				.likesCount(post.getLikesCount())
				.commentsCount(commentCounts)
				.build();
	}

	public Post toDomain(PostDto postDto) {
		return Post.builder()
				.id(postDto.getId())
				.title(postDto.getTitle())
				.text(postDto.getText())
				.tags(postDto.getTags().stream().map(tagMapper::toDomain).toList())
				.likesCount(postDto.getLikesCount())
				.commentsCount(postDto.getCommentsCount())
				.build();
	}

	public Post toDomain(CreatePostRequestDto postDto) {
		return Post.builder()
				.title(postDto.getTitle())
				.text(postDto.getText())
				.tags(postDto.getTags().stream().map(tagMapper::toDomain).toList())
				.build();
	}

	public Post toDomain(UpdatePostRequestDto postDto) {
		return Post.builder()
				.id(postDto.getId())
				.title(postDto.getTitle())
				.text(postDto.getText())
				.tags(postDto.getTags().stream().map(tagMapper::toDomain).toList())
				.build();
	}

	private String truncate(String charSequence) {
		if (charSequence.length() > 128) {
			return charSequence.subSequence(0, 128) + "…";
		}
		return charSequence.toString();
	}
}
