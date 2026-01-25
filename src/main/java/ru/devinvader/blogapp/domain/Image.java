package ru.devinvader.blogapp.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Image {
	private Long id;
	private Long postId;
	private byte[] imageData;
}
