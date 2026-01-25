package ru.devinvader.blogapp.repository.impl;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.exceptions.ImageNotFoundException;
import ru.devinvader.blogapp.repository.ImagesRepository;

import java.util.HashMap;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class JdbcH2ImageRepository implements ImagesRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public void save(Long postId, byte[] bytes) {
		String sql = "MERGE INTO images (post_id, image_data) KEY(post_id) VALUES (:postId, :imageData)";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("postId", postId)
				.addValue("imageData", bytes);

		jdbcTemplate.update(sql, params);
	}

	@Override
	public byte[] findByPostId(Long postId) {
		String sql = "SELECT image_data FROM images WHERE post_id = :postId";
		Map<String, Object> params = new HashMap<>();
		params.put("postId", postId);
		try {
			return jdbcTemplate.queryForObject(sql, params, (rs, rowNum) -> rs.getBytes("image_data"));
		} catch (EmptyResultDataAccessException e) {
			throw new ImageNotFoundException(postId);
		}
	}
}