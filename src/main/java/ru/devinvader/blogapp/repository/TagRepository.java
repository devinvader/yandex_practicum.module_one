package ru.devinvader.blogapp.repository;

import ru.devinvader.blogapp.domain.Tag;

import java.util.List;
import java.util.Set;

/**
 * Репозиторий для работы с тегами
 */
public interface TagRepository {
	/**
	 * Находит или создает теги пакетно
	 * 
	 * @param tags множество тегов
	 * @return множество найденных или созданных тегов
	 */
	Set<Tag> findOrCreateTags(Set<Tag> tags);

	/**
	 * Получает список тегов по ID поста
	 * 
	 * @param postId ID поста
	 * @return список тегов, связанных с постом
	 */
	List<Tag> findByPostId(Long postId);

	/**
	 * Создает связь между постом и тегом
	 * 
	 * @param postId ID поста
	 * @param tagId  ID тега
	 */
	void createPostTagRelation(Long postId, Long tag);

	/**
	 * Создает связи между постом и множеством тегов пакетно
	 * 
	 * @param postId ID поста
	 * @param tagIds множество ID тегов
	 */
	void createPostTagRelations(Long postId, Set<Long> tags);

	/**
	 * Удаляет все связи тегов с постом
	 * 
	 * @param postId ID поста
	 */
	void deletePostTagRelations(Long postId);
}