package ru.devinvader.blogapp.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PageResponseDto<T> {
	private List<T> posts;
    private boolean hasPrev;
    private boolean hasNext;
    private int lastPage;
}
