package ru.devinvader.blogapp.repository.impl;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import ru.devinvader.blogapp.domain.Comment;
import ru.devinvader.blogapp.repository.CommentsRepository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JdbcH2CommentRepository implements CommentsRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;

	private final RowMapper<Comment> commentMapper = (rs, rowNum) -> Comment.builder()
			.id(rs.getLong("id"))
			.postId(rs.getLong("post_id"))
			.text(rs.getString("text"))
			.build();

	@Override
	public Comment create(Comment comment) {
		String sql = "INSERT INTO comments (post_id, text) VALUES (:postId, :text)";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("postId", comment.getPostId())
				.addValue("text", comment.getText());
		KeyHolder keyHolder = new GeneratedKeyHolder();

		jdbcTemplate.update(sql,
				params,
				keyHolder,
				new String[] { "id" });

		Long commentId = keyHolder.getKey().longValue();
		return comment.withId(commentId);
	}

	@Override
	public Optional<Comment> update(Comment comment) {
		String sql = "UPDATE comments SET text = :text WHERE id = :id";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("id", comment.getId())
				.addValue("text", comment.getText());

		int updated = jdbcTemplate.update(sql, params);
		return updated > 0 ? Optional.of(comment) : Optional.empty();
	}

	@Override
	public Optional<Comment> findById(Long id) {
		String sql = "SELECT id, post_id, text FROM comments WHERE id = :id";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("id", id);

		List<Comment> comments = jdbcTemplate.query(sql, params, commentMapper);
		return comments.isEmpty() ? Optional.empty() : Optional.of(comments.get(0));
	}

	@Override
	public boolean delete(Long id) {
		String sql = "DELETE FROM comments WHERE id = :id";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("id", id);

		return jdbcTemplate.update(sql, params) > 0;
	}

	@Override
	public List<Comment> findByPostId(Long id) {
		String sql = "SELECT id, post_id, text FROM comments WHERE post_id = :postId";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("postId", id);

		return jdbcTemplate.query(sql, params, commentMapper);
	}

	@Override
	public Integer countByPostId(Long id) {
		String sql = "SELECT COUNT(*) FROM comments WHERE post_id = :postId";
		SqlParameterSource params = new MapSqlParameterSource()
				.addValue("postId", id);

		return jdbcTemplate.queryForObject(sql, params, Integer.class);
	}
}