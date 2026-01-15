package ru.devinvader.blogapp.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND)
public class ImageNotFoundException extends EntityNotFoundException {

	public ImageNotFoundException(Long id) {
		super("image", id);
	}
}
