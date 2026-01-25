package ru.devinvader.blogapp.repository;

/**
 * Репозиторий для работы с изображениями
 */
public interface ImagesRepository {

	/**
	 * Сохраняет изображение
	 * 
	 * @param id    идентификатор поста
	 * @param bytes изображение
	 */
	void save(Long postId, byte[] bytes);

	/**
	 * Возвращает изображение по идентификатору поста
	 * 
	 * @param postId идентификатор поста
	 * @return изображение
	 */
	byte[] findByPostId(Long postId);

}
