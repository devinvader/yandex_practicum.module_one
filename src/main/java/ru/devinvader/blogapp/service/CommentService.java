package ru.devinvader.blogapp.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.domain.Comment;
import ru.devinvader.blogapp.dto.CommentDto;
import ru.devinvader.blogapp.dto.CreateCommentRequestDto;
import ru.devinvader.blogapp.dto.UpdateCommentRequestDto;
import ru.devinvader.blogapp.exceptions.CommentNotFoundException;
import ru.devinvader.blogapp.mapper.CommentMapper;
import ru.devinvader.blogapp.repository.CommentsRepository;

@Service
@RequiredArgsConstructor
public class CommentService {

	private final CommentsRepository commentRepository;
	private final CommentMapper commentMapper;

	public List<CommentDto> getPostComments(Long id) {
		List<Comment> comments = commentRepository.findByPostId(id);
		return comments.stream()
				.map(commentMapper::toDto)
				.toList();
	}

	public CommentDto getPostComment(Long postId, Long commentId) {
		Comment comment = commentRepository.findById(commentId)
				.orElseThrow(() -> new CommentNotFoundException(commentId));

		// Проверяем, что комментарий принадлежит указанному посту
		if (!comment.getPostId().equals(postId)) {
			throw new CommentNotFoundException(commentId);
		}

		return commentMapper.toDto(comment);
	}

	public CommentDto createComment(Long id, CreateCommentRequestDto request) {
		Comment comment = commentRepository.create(commentMapper.toDomain(request));
		return commentMapper.toDto(comment);
	}

	public CommentDto updateComment(Long postId, Long commentId, UpdateCommentRequestDto request) {
		Comment comment = commentRepository.findById(commentId)
				.orElseThrow(() -> new CommentNotFoundException(commentId));

		// Проверяем, что комментарий принадлежит указанному посту
		if (!comment.getPostId().equals(postId)) {
			throw new CommentNotFoundException(commentId);
		}

		return commentRepository.update(commentMapper.toDomain(request))
				.map(commentMapper::toDto)
				.orElseThrow(() -> new CommentNotFoundException(commentId));
	}

	public void deleteComment(Long postId, Long commentId) {
		Comment comment = commentRepository.findById(commentId)
				.orElseThrow(() -> new CommentNotFoundException(commentId));

		// Проверяем, что комментарий принадлежит указанному посту
		if (!comment.getPostId().equals(postId)) {
			throw new CommentNotFoundException(commentId);
		}

		if (!commentRepository.delete(commentId)) {
			throw new CommentNotFoundException(commentId);
		}
	}

	public Integer countPostComments(Long id) {
		return commentRepository.countByPostId(id);
	}
}
