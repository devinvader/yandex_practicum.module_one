package ru.devinvader.blogapp.service;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.domain.PageResult;
import ru.devinvader.blogapp.domain.Post;
import ru.devinvader.blogapp.dto.CreatePostRequestDto;
import ru.devinvader.blogapp.dto.PageResponseDto;
import ru.devinvader.blogapp.dto.PostDto;
import ru.devinvader.blogapp.dto.UpdatePostRequestDto;
import ru.devinvader.blogapp.exceptions.PostNotFoundException;
import ru.devinvader.blogapp.mapper.PageResponseMapper;
import ru.devinvader.blogapp.mapper.PostMapper;
import ru.devinvader.blogapp.repository.CommentsRepository;
import ru.devinvader.blogapp.repository.PostsRepository;
import ru.devinvader.blogapp.repository.search.SearchSpecification;
import ru.devinvader.blogapp.repository.search.TagSearchSpecification;
import ru.devinvader.blogapp.repository.search.TitleSearchSpecification;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

	private final PostsRepository postRepository;
	private final CommentsRepository commentsRepository;
	private final PostMapper postMapper;
	private final PageResponseMapper pageResponseMapper;

	public PostDto create(CreatePostRequestDto createPost) {
		Post post = postRepository.create(postMapper.toDomain(createPost));
		return postMapper.toDto(post);
	}

	public PageResponseDto<PostDto> search(String search, Integer pageNumber, Integer pageSize) {
		String[] words = search.trim().split("\\s+");
		List<String> tags = new ArrayList<>();
		StringBuilder titleWords = new StringBuilder();
		StringBuilder textWords = new StringBuilder();

		for (String word : words) {
			if (!word.isEmpty()) {
				if (word.startsWith("#")) {
					tags.add(word.substring(1));
				} else {
					titleWords.append(word).append(" ");
					textWords.append(word).append(" ");
				}
			}
		}

		SearchSpecification searchSpecification = SearchSpecification
				.and(List.of(
						new TagSearchSpecification(tags),
						new TitleSearchSpecification(titleWords.toString().trim())));

		PageResult<PostDto> pageResult = postRepository
				// pageNumber - 1 т.к. номер страницы начинается с 1 на фронте, а БД оперирует с нуля.
				.search(searchSpecification, pageNumber - 1, pageSize)
				.map(postMapper::toPreviewDto);
		return pageResponseMapper.toDto(pageResult);
	}

	public PostDto getPost(Long id) {
		Post post = postRepository.findById(id)
				.orElseThrow(() -> new PostNotFoundException(id));
		Integer commentsCount = commentsRepository.countByPostId(id);
		return postMapper.toDto(post, commentsCount);
	}

	public PostDto update(UpdatePostRequestDto request) {
		Post post = postRepository.update(postMapper.toDomain(request))
				.orElseThrow(() -> new PostNotFoundException(request.getId()));
		Integer commentsCount = commentsRepository.countByPostId(post.getId());
		return postMapper.toDto(post, commentsCount);
	}

	public void delete(Long id) {
		if (!isPostExists(id)) {
			throw new PostNotFoundException(id);
		}
		postRepository.delete(id);
	}

	public Integer incrementLikes(Long id) {
		return postRepository.incrementLikes(id)
				.orElseThrow(() -> new PostNotFoundException(id));
	}

	public boolean isPostExists(Long id) {
		return postRepository.isExists(id);
	}
}
