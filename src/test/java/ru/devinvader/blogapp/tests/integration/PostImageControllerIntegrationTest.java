package ru.devinvader.blogapp.tests.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import ru.devinvader.blogapp.config.IntegrationTestConfiguration;
import ru.devinvader.blogapp.extension.DatabaseTestExtension;

@SpringJUnitWebConfig(classes = { IntegrationTestConfiguration.class })
@DatabaseTestExtension
public class PostImageControllerIntegrationTest {

	@Autowired
	private WebApplicationContext wac;

	private MockMvc mockMvc;

	@BeforeEach
	public void setup() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
	}

	@ParameterizedTest
	@CsvSource({"1", "2", "3", "4", "5"})
	void createImage_validArguments_shouldReturn200(Long existingPostId) throws Exception {
		// Assign
		byte[] imageBytes = new byte[] { 'P', 'N', 'G', 'f', 'i', 'l', 'e' };
		MockMultipartFile file = new MockMultipartFile("image", "test.png", "image/png", imageBytes);

		// Act
		mockMvc.perform(multipart(HttpMethod.PUT,  "/api/posts/{postId}/image", existingPostId)
				// Assert
				.file(file))
				.andExpect(status().isOk());
	}

	@Test
	void updateImage_validArguments_shouldReturn200() throws Exception {
		// Assign
		Long existingPostId = 1L;
		byte[] imageBytes = new byte[] { 'P', 'N', 'G', 'f', 'i', 'l', 'e' };
		MockMultipartFile file = new MockMultipartFile("image", "test.png", "image/png", imageBytes);

		// Act
		mockMvc.perform(multipart(HttpMethod.PUT, "/api/posts/{postId}/image", existingPostId)
				// Assert
				.file(file))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/posts/{postId}/image", existingPostId))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
				.andExpect(content().bytes(imageBytes));
	}

	@Test
	void getImage_existingImage_shouldReturn200AndImageData() throws Exception {
		// Assign
		Long existingPostId = 1L;

		// Act
		mockMvc.perform(get("/api/posts/{postId}/image", existingPostId))
				// Assert
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM));
	}

	@Test
	void getImage_nonExistentImage_shouldReturn404() throws Exception {
		// Assign
		Long nonExistentPostId = 999L;

		// Act
		mockMvc.perform(get("/api/posts/{postId}/image", nonExistentPostId))
				// Assert
				.andExpect(status().isNotFound());
	}
}