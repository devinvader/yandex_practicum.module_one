package ru.devinvader.blogapp.repository.search;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;

/**
 * Критерий для поиска постов по заголовку
 * Ищет подстроку в title инорируя case
 */
@RequiredArgsConstructor
public class TitleSearchSpecification implements SearchSpecification {
	private final String titleSubstring;

	@Override
	public String getWhereClause() {
		if (titleSubstring == null || titleSubstring.isEmpty()) {
			return "";
		}
		return "LOWER(p.title) LIKE LOWER(CONCAT('%', :title, '%'))";
	}

	@Override
	public Map<String, Object> getParameters() {
		if (titleSubstring == null || titleSubstring.isEmpty()) {
			return Collections.emptyMap();
		}
		Map<String, Object> params = new HashMap<>();
		params.put("title", titleSubstring.trim());
		return params;
	}

	@Override
	public boolean isEmpty() {
		return titleSubstring == null || titleSubstring.isEmpty();
	}
}