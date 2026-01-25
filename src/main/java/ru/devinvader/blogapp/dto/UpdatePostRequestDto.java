package ru.devinvader.blogapp.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePostRequestDto {
	private Long id;
	private String title;
	private String text;
	private List<String> tags;
}
