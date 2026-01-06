package ru.devinvader.blogapp.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PostListDto {
    private List<PostDto> posts;
    private boolean hasPrev;
    private boolean hasNext;
    private int page;
}