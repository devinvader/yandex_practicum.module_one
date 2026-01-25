package ru.devinvader.blogapp.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND)
public class EntityNotFoundException extends RuntimeException {
	    public EntityNotFoundException(String entity, Long id) {
        super("Entity " + entity + " with id " + id + " not found");
    }
}
