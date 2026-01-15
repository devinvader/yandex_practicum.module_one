package ru.devinvader.blogapp.domain;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Post {
	private Long id;
	private String title;
	private String text;
	private List<Tag> tags;
	private int likesCount;
	private int commentsCount;

	public Post withId(Long id) {
		return new Post(id, this.title, this.text, this.tags, this.likesCount, this.commentsCount);
	}
}
