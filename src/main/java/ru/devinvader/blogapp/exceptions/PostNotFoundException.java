package ru.devinvader.blogapp.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND)
public class PostNotFoundException extends EntityNotFoundException{

	public PostNotFoundException(Long id) {
		super("post", id);
	}
}
