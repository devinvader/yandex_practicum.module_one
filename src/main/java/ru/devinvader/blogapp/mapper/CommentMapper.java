package ru.devinvader.blogapp.mapper;

import org.springframework.stereotype.Component;

import ru.devinvader.blogapp.domain.Comment;
import ru.devinvader.blogapp.dto.CommentDto;
import ru.devinvader.blogapp.dto.CreateCommentRequestDto;
import ru.devinvader.blogapp.dto.UpdateCommentRequestDto;

@Component
public class CommentMapper {
	public CommentDto toDto(Comment comment) {
		return CommentDto.builder()
				.id(comment.getId())
				.text(comment.getText())
				.postId(comment.getPostId())
				.build();
	}

	public Comment toDomain(CommentDto commentDto) {
		return Comment.builder()
				.id(commentDto.getId())
				.text(commentDto.getText())
				.postId(commentDto.getPostId())
				.build();
	}

	public Comment toDomain(CreateCommentRequestDto commentDto) {
		return Comment.builder()
				.text(commentDto.getText())
				.postId(commentDto.getPostId())
				.build();
	}

	public Comment toDomain(UpdateCommentRequestDto commentDto) {
		return Comment.builder()
				.id(commentDto.getId())
				.text(commentDto.getText())
				.postId(commentDto.getPostId())
				.build();
	}
}
