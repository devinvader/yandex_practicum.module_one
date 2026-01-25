package ru.devinvader.blogapp.domain;

import java.util.List;
import java.util.function.Function;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
	private List<T> content;
	private int pageNumber;
	private int pageSize;
	private long totalElements;
	private int totalPages;
	private boolean first;
	private boolean last;

	public static <T> PageResult<T> of(List<T> content, int pageNumber, int pageSize, long totalElements) {
		int totalPages = (int) Math.ceil((double) totalElements / pageSize);
		return new PageResult<>(
				content,
				pageNumber,
				pageSize,
				totalElements,
				totalPages,
				pageNumber == 0,
				pageNumber >= totalPages - 1);
	}

	public <R> PageResult<R> map(Function<T, R> mapper) {
		return new PageResult<>(
				content.stream().map(mapper).toList(),
				pageNumber,
				pageSize,
				totalElements,
				totalPages,
				first,
				last);
	}
}