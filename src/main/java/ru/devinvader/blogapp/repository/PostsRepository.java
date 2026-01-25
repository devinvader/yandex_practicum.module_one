package ru.devinvader.blogapp.repository;

import java.util.Optional;

import ru.devinvader.blogapp.domain.PageResult;
import ru.devinvader.blogapp.domain.Post;
import ru.devinvader.blogapp.repository.search.SearchSpecification;

/**
 * Репозиторий для работы с постами
 */
public interface PostsRepository {
	/**
	 * Создает пост
	 * 
	 * @param post пост для создания, id не используется
	 * @return созданный пост с id
	 */
	Post create(Post post);

	/**
	 * Обновляет пост
	 * 
	 * @param post пост для обновления
	 * @return обновленный пост
	 */
	Optional<Post> update(Post post);

	/**
	 * Поиск постов
	 * 
	 * @param specification спецификация поиска
	 * @param pageNumber    номер страницы
	 * @param pageSize      размер страницы
	 * @return результат поиска
	 */
	PageResult<Post> search(SearchSpecification specification, int pageNumber, int pageSize);

	/**
	 * Удаляет пост по id
	 * 
	 * @param id id поста
	 * @return true, если пост был удален, иначе false
	 */
	boolean delete(Long id);

	/**
	 * Получает пост по id
	 * 
	 * @param id id поста
	 * @return пост по id, или Optional.empty(), если пост не найден
	 */
	Optional<Post> findById(Long id);

	/**
	 * Увеличивает количество лайков поста
	 * 
	 * @param id id поста
	 * @return количество лайков поста после увеличения
	 */
	Optional<Integer> incrementLikes(Long id);

	/**
	 * Проверяет, существует ли пост по id
	 * 
	 * @param id id поста
	 * @return true, если пост существует, иначе false
	 */
	boolean isExists(Long id);
}
