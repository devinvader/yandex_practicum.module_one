package ru.devinvader.blogapp.repository.impl;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.domain.PageResult;
import ru.devinvader.blogapp.domain.Post;
import ru.devinvader.blogapp.domain.Tag;
import ru.devinvader.blogapp.repository.CommentsRepository;
import ru.devinvader.blogapp.repository.PostsRepository;
import ru.devinvader.blogapp.repository.TagRepository;
import ru.devinvader.blogapp.repository.search.SearchSpecification;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class JdbcH2PostRepository implements PostsRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;
	private final CommentsRepository commentRepository;
	private final TagRepository tagRepository;

	private final RowMapper<Post> postMapper = (rs, rowNum) -> {
		return Post.builder()
				.id(rs.getLong("id"))
				.title(rs.getString("title"))
				.text(rs.getString("text"))
				.likesCount(rs.getInt("likes_count"))
				.build();
	};

	@Override
	public Post create(Post post) {
		String sql = "INSERT INTO posts (title, text, likes_count) VALUES (:title, :text, :likesCount)";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("title", post.getTitle())
				.addValue("text", post.getText())
				.addValue("likesCount", post.getLikesCount());
		KeyHolder keyHolder = new GeneratedKeyHolder();

		jdbcTemplate.update(sql,
				params,
				keyHolder,
				new String[] { "id" });

		Long postId = keyHolder.getKey().longValue();

		if (post.getTags() != null && !post.getTags().isEmpty()) {
			Set<Tag> tags = tagRepository.findOrCreateTags(new HashSet<>(post.getTags()));
			Set<Long> tagIds = tags.stream()
					.map(Tag::getId)
					.collect(Collectors.toSet());
			tagRepository.createPostTagRelations(postId, tagIds);
			post.setTags(List.copyOf(tags));
		}

		return post.withId(postId);
	}

	@Override
	public Optional<Post> update(Post post) {
		String sql = "UPDATE posts SET title = :title, text = :text WHERE id = :id";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("id", post.getId())
				.addValue("title", post.getTitle())
				.addValue("text", post.getText());

		int updated = jdbcTemplate.update(sql, params);

		if (updated > 0) {
			// Удаление старых связей, чтобы не было проблем при создании сввязей с новыми
			tagRepository.deletePostTagRelations(post.getId());

			if (post.getTags() != null && !post.getTags().isEmpty()) {
				Set<Tag> tags = tagRepository.findOrCreateTags(new HashSet<>(post.getTags()));
				Set<Long> tagIds = tags.stream().map(Tag::getId).collect(Collectors.toSet());
				tagRepository.createPostTagRelations(post.getId(), tagIds);
				post.setTags(List.copyOf(tags));
			}

			// Заново получаем пост т.к. он может быть не полным передан в параметры
			return findById(post.getId());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public PageResult<Post> search(SearchSpecification specification, int pageNumber, int pageSize) {
		// Формирование запроса
		StringBuilder sql = new StringBuilder(
				"SELECT DISTINCT p.id, p.title, p.text, p.likes_count FROM posts p");

		MapSqlParameterSource params = new MapSqlParameterSource();

		// Фильтрация по аттрибутам
		if (specification != null && !specification.isEmpty()) {
			String whereClause = specification.getWhereClause();
			if (whereClause != null && !whereClause.isEmpty()) {
				if (whereClause.contains("t.name")) {
					sql.append(" JOIN posts_tags pt ON p.id = pt.post_id");
					sql.append(" JOIN tags t ON pt.tag_id = t.id");
				}
				sql.append(" WHERE ").append(whereClause);
				params.addValues(specification.getParameters());
			}
		}

		// Пагинация
		sql.append(" LIMIT :limit OFFSET :offset");
		params.addValue("limit", pageSize);
		params.addValue("offset", pageNumber * pageSize);

		// Выполнение запроса
		List<Post> posts = jdbcTemplate.query(sql.toString(), params, (rs, rowNum) -> {
			Post post = postMapper.mapRow(rs, rowNum);
			// Получение тегов для поста
			List<Tag> postTags = tagRepository.findByPostId(post.getId());
			post.setTags(postTags);

			// Получение количества комментариев для поста
			Integer commentsCount = commentRepository.countByPostId(post.getId());
			post.setCommentsCount(commentsCount != null ? commentsCount : 0);

			return post;
		});

		// Получение общего количества постов
		StringBuilder countSql = new StringBuilder();
		countSql.append("SELECT COUNT(DISTINCT p.id) FROM posts p");

		Map<String, Object> countParams = new HashMap<>();

		// Добавление фильтрации для подсчета
		if (specification != null && !specification.isEmpty()) {
			String whereClause = specification.getWhereClause();
			if (whereClause != null && !whereClause.isEmpty()) {
				// Добавляем JOIN для тегов, если в условии есть фильтрация по тегам
				if (whereClause.contains("t.name")) {
					countSql.append(" JOIN posts_tags pt ON p.id = pt.post_id");
					countSql.append(" JOIN tags t ON pt.tag_id = t.id");
				}
				countSql.append(" WHERE ").append(whereClause);
				countParams.putAll(specification.getParameters());
			}
		}

		Integer totalCount = jdbcTemplate.queryForObject(countSql.toString(), countParams, Integer.class);

		return PageResult.of(posts, pageNumber, pageSize, totalCount != null ? totalCount : 0);
	}

	@Override
	public boolean delete(Long id) {
		String sql = "DELETE FROM posts WHERE id = :id";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("id", id);

		return jdbcTemplate.update(sql, params) > 0;
	}

	@Override
	public Optional<Post> findById(Long id) {
		String sql = "SELECT id, title, text, likes_count FROM posts WHERE id = :id";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("id", id);

		List<Post> posts = jdbcTemplate.query(sql, params, (rs, rowNum) -> {
			Post post = postMapper.mapRow(rs, rowNum);

			// Получение тегов для поста
			List<Tag> postTags = tagRepository.findByPostId(post.getId());
			post.setTags(postTags);

			// Получение количества комментариев для поста
			Integer commentsCount = commentRepository.countByPostId(post.getId());
			post.setCommentsCount(commentsCount != null ? commentsCount : 0);

			return post;
		});

		return posts.isEmpty() ? Optional.empty() : Optional.of(posts.get(0));
	}

	@Override
	@Transactional
	public Optional<Integer> incrementLikes(Long id) {
		String updateSql = "UPDATE posts SET likes_count = likes_count + 1 WHERE id = :id";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("id", id);

		int updatedRows = jdbcTemplate.update(updateSql, params);

		if (updatedRows == 0) {
			return Optional.empty();
		}

		String selectSql = "SELECT likes_count FROM posts WHERE id = :id";
		Integer likes = jdbcTemplate.queryForObject(selectSql, params, Integer.class);
		return Optional.ofNullable(likes);
	}

	@Override
	public boolean isExists(Long id) {
		String sql = "SELECT COUNT(*) FROM posts WHERE id = :id";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("id", id);

		Integer count = jdbcTemplate.queryForObject(sql, params, Integer.class);
		return count != null && count > 0;
	}
}