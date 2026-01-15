package ru.devinvader.blogapp.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import ru.devinvader.blogapp.repository.ImagesRepository;

@Service
@RequiredArgsConstructor
public class AttachmentService {

	private final ImagesRepository imagesRepository;

	/**
	 * Сохраняет изображение в базу данных
	 * @param postId идентификатор поста
	 * @param file изображение
	 */
	@SneakyThrows
	public void update(Long postId, MultipartFile file) {
		imagesRepository.save(postId, file.getBytes());
	}

	/**
	 * Получает изображение по идентификатору поста
	 * @param postId идентификатор поста
	 * @return массим байт изображения
	 */
	public byte[] getPostImage(Long postId) {
		return imagesRepository.findByPostId(postId);
	}
}
