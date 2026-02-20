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

        // Для каждого тега создаем EXISTS подзапрос
        StringBuilder whereClause = new StringBuilder();
        for (int i = 0; i < tags.size(); i++) {
            if (i > 0) {
                whereClause.append(" AND ");
            }
            whereClause.append("EXISTS (SELECT 1 FROM posts_tags pt JOIN tags t ON pt.tag_id = t.id WHERE pt.post_id = p.id AND LOWER(t.name) = :tag").append(i).append(")");
        }
        return whereClause.toString();
    }

    @Override
    public Map<String, Object> getParameters() {
        if (tags == null || tags.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Object> params = new HashMap<>();
        for (int i = 0; i < tags.size(); i++) {
            params.put("tag" + i, tags.get(i).toLowerCase());
        }
        return params;
    }

    @Override
    public boolean isEmpty() {
        return tags == null || tags.isEmpty();
    }
}
