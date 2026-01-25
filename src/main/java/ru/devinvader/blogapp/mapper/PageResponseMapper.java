package ru.devinvader.blogapp.mapper;

import org.springframework.stereotype.Component;

import ru.devinvader.blogapp.domain.PageResult;
import ru.devinvader.blogapp.dto.PageResponseDto;

@Component
public class PageResponseMapper {
	public <T> PageResponseDto<T> toDto(PageResult<T> pageResponse) {
		return PageResponseDto.<T>builder()
				.hasNext(!pageResponse.isLast())
				.hasPrev(!pageResponse.isFirst())
				.posts(pageResponse.getContent())
				// + 1 из-за того, что на фронте номер страницы начинается с 1
				// а в БД будет начинаться с 0
				.lastPage(pageResponse.getTotalPages())
				.build();
	}
}
