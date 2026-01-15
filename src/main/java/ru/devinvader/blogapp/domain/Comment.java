package ru.devinvader.blogapp.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Comment {
	private Long id;
	private Long postId;
	private String text;

	public Comment withId(Long id) {
		return new Comment(id, this.postId, this.text);
	}
}
