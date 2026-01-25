package ru.devinvader.blogapp.tests.services;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.multipart.MultipartFile;

import ru.devinvader.blogapp.config.ServiceTestConfiguration;
import ru.devinvader.blogapp.repository.ImagesRepository;
import ru.devinvader.blogapp.service.AttachmentService;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig({ ServiceTestConfiguration.class })
class AttachmentServiceTest {

    @Autowired
    private ImagesRepository imagesRepository;

    @Autowired
    private AttachmentService attachmentService;

	@AfterEach
	void resetMocks() {
		reset(imagesRepository);
	}

    @Test
    void givenPostIdAndMultipartFile_whenUpdate_thenShouldCallRepositorySave() throws Exception {
        // Assign
        Long postId = 1L;
        byte[] fileContent = "test content".getBytes();
        MultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", fileContent);

        // Act
        attachmentService.update(postId, file);

        // Assert
        verify(imagesRepository).save(postId, fileContent);
    }

    @Test
    void givenPostId_whenGetPostImage_thenShouldReturnImageData() {
        // Assign
        Long postId = 1L;
        byte[] expectedImageData = "test image data".getBytes();
        when(imagesRepository.findByPostId(postId)).thenReturn(expectedImageData);

        // Act
        byte[] actualImageData = attachmentService.getPostImage(postId);

        // Assert
        assertEquals(expectedImageData, actualImageData);
        verify(imagesRepository).findByPostId(postId);
    }
}
