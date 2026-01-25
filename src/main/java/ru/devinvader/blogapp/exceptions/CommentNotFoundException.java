package ru.devinvader.blogapp.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND)
public class CommentNotFoundException extends EntityNotFoundException {

	public CommentNotFoundException(Long id) {
		super("comment", id);
	}
}
