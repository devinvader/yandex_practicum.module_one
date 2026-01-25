package ru.devinvader.blogapp.repository.impl;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.domain.Tag;
import ru.devinvader.blogapp.repository.TagRepository;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class JdbcH2TagRepository implements TagRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;

	private final RowMapper<Tag> tagRowMapper = (rs, rowNum) -> Tag.builder()
			.id(rs.getLong("id"))
			.name(rs.getString("name"))
			.build();

	@Override
	public List<Tag> findByPostId(Long postId) {
		String sql = "SELECT t.id, t.name FROM tags t JOIN posts_tags pt ON t.id = pt.tag_id WHERE pt.post_id = :postId";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("postId", postId);

		return jdbcTemplate.query(sql, params, tagRowMapper);
	}

	@Override
	public void createPostTagRelation(Long postId, Long tagId) {
		String sql = "INSERT INTO posts_tags (post_id, tag_id) VALUES (:postId, :tagId)";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("postId", postId)
				.addValue("tagId", tagId);

		jdbcTemplate.update(sql, params);
	}

	@Override
	public void deletePostTagRelations(Long postId) {
		String sql = "DELETE FROM posts_tags WHERE post_id = :postId";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("postId", postId);

		jdbcTemplate.update(sql, params);
	}

	@Override
	public Set<Tag> findOrCreateTags(Set<Tag> tags) {
		if (tags == null || tags.isEmpty()) {
			return Set.of();
		}
		Set<String> tagNames = tags.stream().map(Tag::getName).collect(Collectors.toSet());

		String sql = "MERGE INTO tags (name) KEY(name) VALUES (:name)";
		SqlParameterSource[] batchParams = tagNames.stream()
				.map(tagName -> new MapSqlParameterSource()
						.addValue("name", tagName))
				.toArray(SqlParameterSource[]::new);
		KeyHolder keyHolder = new GeneratedKeyHolder();

		jdbcTemplate.batchUpdate(sql, batchParams, keyHolder);

		List<Map<String, Object>> keyList = keyHolder.getKeyList();
		Iterator<String> tagNameIterator = tagNames.iterator();

		return keyList.stream()
				.map(entry -> {
					String tagName = tagNameIterator.next();
					return Tag.builder()
							.name(tagName)
							.id(((Number) entry.get("ID")).longValue())
							.build();
				})
				.collect(Collectors.toSet());
	}

	@Override
	public void createPostTagRelations(Long postId, Set<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return;
		}
		String sql = "INSERT INTO posts_tags (post_id, tag_id) VALUES (:postId, :tagId)";
		SqlParameterSource[] batchParams = tagIds.stream()
				.map(tagId -> new MapSqlParameterSource()
						.addValue("postId", postId)
						.addValue("tagId", tagId))
				.toArray(SqlParameterSource[]::new);

		jdbcTemplate.batchUpdate(sql, batchParams);
	}
}