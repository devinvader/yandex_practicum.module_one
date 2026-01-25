package ru.devinvader.blogapp.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class Tag {
	private final Long id;
	private final String name;

	public Tag withId(Long id) {
		return new Tag(id, name);
	}
}