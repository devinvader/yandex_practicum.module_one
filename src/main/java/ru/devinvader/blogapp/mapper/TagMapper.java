package ru.devinvader.blogapp.mapper;

import org.springframework.stereotype.Component;

import ru.devinvader.blogapp.domain.Tag;

@Component
public class TagMapper {
	public Tag toDomain(String tagDto) {
		return Tag.builder()
				.id(null)
				.name(tagDto)
				.build();
	}

	public String toDto(Tag tag) {
		return tag.getName();
	}
}
