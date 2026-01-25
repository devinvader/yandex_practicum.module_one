package ru.devinvader.blogapp.repository;

import java.util.List;
import java.util.Optional;

import ru.devinvader.blogapp.domain.Comment;

/**
 * Репозиторий для работы с комментариями
 */
public interface CommentsRepository {
	/**
	 * Создает комментарий
	 * 
	 * @param comment комментарий для заполнения, id не используется
	 * @return созданный комментарий с id
	 */
	Comment create(Comment comment);

	/**
	 * Обновляет комментарий
	 * 
	 * @param comment комментарий для обновления
	 * @return обновленный комментарий, или Optional.empty(), если комментарий не
	 *         найден
	 */
	Optional<Comment> update(Comment comment);

	/**
	 * Возвращает комментарий по id
	 * 
	 * @param id id комментария
	 * @return комментарий, или Optional.empty(), если комментарий не найден
	 */
	Optional<Comment> findById(Long id);

	/**
	 * Возвращает количество комментариев по id поста
	 * 
	 * @param id id поста
	 * @return количество комментариев
	 */
	Integer countByPostId(Long id);

	/**
	 * Удаляет комментарий по id
	 * 
	 * @param id id комментария
	 * @return true, если комментарий был удален, иначе false
	 */
	boolean delete(Long id);

	/**
	 * Возвращает комментарии по id поста
	 * 
	 * @param id id поста
	 * @return список комментариев
	 */
	List<Comment> findByPostId(Long id);
}
