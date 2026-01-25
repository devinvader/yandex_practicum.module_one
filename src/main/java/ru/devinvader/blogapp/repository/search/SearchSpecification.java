package ru.devinvader.blogapp.repository.search;

import java.util.Map;

import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.List;

/**
 * Критерий для поиска постов в БД
 */
public interface SearchSpecification {
	/**
	 * Возвращает часть SQL-запроса (WHERE) для поиска постов в БД
	 * @return часть SQL-запроса (WHERE)
	 */
	String getWhereClause();

	/**
	 * Возвращает необходимые параметры для запроса
	 * которые будут приняты в MapSqlParameterSource#addValues
	 * @return необходимые параметры для запроса
	 */
	Map<String, Object> getParameters();

	/**
	 * Проверяет на наличие каких-либо параметров или условий
	 * @return true, если критерий пустой
	 */
	boolean isEmpty();

	/**
	 * Используется для выражений AND
	 * @param specifications список критериев, необходимых к соединению AND
	 * @return критерий с соединенёнными критериями
	 */
	static SearchSpecification and(List<SearchSpecification> specifications) {
		return new ConditionalSearchSpecification(specifications, ConditionalSearchSpecification.Operator.AND);
	}

	/**
	 * Используется для выражений OR
	 * @param specifications список критериев, необходимых к соединению OR
	 * @return критерий с соединенными критериями
	 */
	static SearchSpecification or(List<SearchSpecification> specifications) {
		return new ConditionalSearchSpecification(specifications, ConditionalSearchSpecification.Operator.OR);
	}

	@RequiredArgsConstructor
	class ConditionalSearchSpecification implements SearchSpecification {
		public enum Operator {
			AND, OR
		}

		private final List<SearchSpecification> specifications;
		private final Operator operator;

		@Override
		public String getWhereClause() {
			if (specifications == null || specifications.isEmpty()
					|| specifications.stream().allMatch(SearchSpecification::isEmpty)) {
				return "";
			}

			StringBuilder clause = new StringBuilder();
			boolean first = true;

			for (SearchSpecification spec : specifications) {
				if (!spec.isEmpty()) {
					if (!first) {
						clause.append(" ").append(operator.name()).append(" ");
					}
					clause.append("(").append(spec.getWhereClause()).append(")");
					first = false;
				}
			}

			return clause.toString();
		}

		@Override
		public Map<String, Object> getParameters() {
			Map<String, Object> params = new HashMap<>();
			if (specifications != null) {
				for (SearchSpecification spec : specifications) {
					if (!spec.isEmpty()) {
						params.putAll(spec.getParameters());
					}
				}
			}
			return params;
		}

		@Override
		public boolean isEmpty() {
			return specifications == null || specifications.isEmpty() ||
					specifications.stream().allMatch(SearchSpecification::isEmpty);
		}
	}
}