package ru.devinvader.blogapp.repository.search;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;

/**
 * Критерий для поиска постов по тегам
 * Проверяет наличие всех тегов в посте, игнорируя case
 */
@RequiredArgsConstructor
public class TagSearchSpecification implements SearchSpecification {
	private final List<String> tags;

	@Override
	public String getWhereClause() {
		if (tags == null || tags.isEmpty()) {
			return "";
		}
		return "LOWER(t.name) IN (:tags)";
	}

	@Override
	public Map<String, Object> getParameters() {
		if (tags == null || tags.isEmpty()) {
			return Collections.emptyMap();
		}
		Map<String, Object> params = new HashMap<>();
		params.put("tags", tags.stream().map(String::toLowerCase).toList());
		return params;
	}

	@Override
	public boolean isEmpty() {
		return tags == null || tags.isEmpty();
	}
}
