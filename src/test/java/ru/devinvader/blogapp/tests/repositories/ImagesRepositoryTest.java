package ru.devinvader.blogapp.tests.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.jdbc.Sql;
import ru.devinvader.blogapp.exceptions.ImageNotFoundException;
import ru.devinvader.blogapp.repository.ImagesRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = {Repository.class}))
@Sql(scripts = "classpath:db/test/test_data.sql")
class ImagesRepositoryTest {

    @Autowired
    private ImagesRepository imagesRepository;

    @Test
    void findByPostId_existingPostWithImage_shouldReturnImageData() {
        // Arrange
        Long postId = 1L;
        byte[] expectedImageData = new byte[]{(byte) 0xFF, (byte) 0xD8};

        // Act
        byte[] imageData = imagesRepository.findByPostId(postId);

        // Assert
        assertNotNull(imageData);
        assertThat(imageData).isEqualTo(expectedImageData);
    }

    @Test
    void findByPostId_existingPostWithoutImage_shouldThrowImageNotFoundException() {
        // Arrange
        Long postId = 2L;

        // Act & Assert
        ImageNotFoundException exception = assertThrows(
                ImageNotFoundException.class,
                () -> imagesRepository.findByPostId(postId)
        );
        assertThat(exception.getMessage()).contains(postId.toString());
    }

    @Test
    void findByPostId_nonExistingPost_shouldThrowImageNotFoundException() {
        // Arrange
        Long nonExistingPostId = 999L;

        // Act & Assert
        assertThrows(
                ImageNotFoundException.class,
                () -> imagesRepository.findByPostId(nonExistingPostId)
        );
    }

    @Test
    void save_existingPostImage_shouldUpdateImage() {
        // Arrange
        Long postId = 1L; // Post with existing image
        byte[] updatedImageData = new byte[]{(byte) 0xDF, (byte) 0xD8};

        // Act
        imagesRepository.save(postId, updatedImageData);

        // Assert
        byte[] retrievedImageData = imagesRepository.findByPostId(postId);
        assertThat(retrievedImageData).isEqualTo(updatedImageData);
        assertThat(retrievedImageData).isNotEqualTo(new byte[]{(byte) 0xFF, (byte) 0xD8});
    }

    @Test
    void save_emptyImageData_shouldSaveEmptyArray() {
        // Arrange
        Long postId = 5L;
        byte[] emptyImageData = new byte[0];

        // Act
        imagesRepository.save(postId, emptyImageData);

        // Assert
        byte[] retrievedImageData = imagesRepository.findByPostId(postId);
        assertThat(retrievedImageData).isEmpty();
    }
}