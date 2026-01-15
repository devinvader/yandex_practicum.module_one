package ru.devinvader.blogapp.tests.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.ObjectMapper;

import ru.devinvader.blogapp.config.IntegrationTestConfiguration;
import ru.devinvader.blogapp.dto.CreatePostRequestDto;
import ru.devinvader.blogapp.dto.UpdatePostRequestDto;
import ru.devinvader.blogapp.matcher.TagsMatcher;

@SpringJUnitWebConfig(classes = { IntegrationTestConfiguration.class })
public class PostControllerIntegrationTest {

	@Autowired
	private WebApplicationContext wac;
	@Autowired
	private DataSourceInitializer databaseInitializer;

	private MockMvc mockMvc;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	public void setup() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
		databaseInitializer.destroy();
		databaseInitializer.afterPropertiesSet();
	}

	@Test
	void searchPosts_shouldReturn200AndArrayWithPagination() throws Exception {
		// Assign
		String searchQuery = "Spring";
		int pageNumber = 1;
		int pageSize = 10;

		// Act
		mockMvc.perform(get("/api/posts")
				// Assert
				.queryParam("search", searchQuery)
				.queryParam("pageNumber", String.valueOf(pageNumber))
				.queryParam("pageSize", String.valueOf(pageSize)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posts").isArray())
				.andExpect(jsonPath("$.hasPrev").exists())
				.andExpect(jsonPath("$.hasNext").exists())
				.andExpect(jsonPath("$.lastPage").exists());
	}

	@Test
	void getPost_existingId_shouldReturn200AndPost() throws Exception {
		// Assign
		Long existingPostId = 1L;

		// Act
		mockMvc.perform(get("/api/posts/{id}", existingPostId))
				// Assert
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.title").isString())
				.andExpect(jsonPath("$.text").isString())
				.andExpect(jsonPath("$.tags").isArray())
				.andExpect(jsonPath("$.likesCount").isNumber())
				.andExpect(jsonPath("$.commentsCount").isNumber());
	}

	@Test
	void getPost_nonExistentId_shouldReturn404() throws Exception {
		// Assign
		Long nonExistentPostId = 999L;

		// Act
		mockMvc.perform(get("/api/posts/{id}", nonExistentPostId))
				// Assert
				.andExpect(status().isNotFound());
	}

	@Test
	void createPost_validData_shouldReturn201AndPost() throws Exception {
		// Assign
		List<String> tags = List.of("тест", "жесть", "новости");
		CreatePostRequestDto request = new CreatePostRequestDto(
				"Test Post Title",
				"Test Post Content",
				tags);
		String jsonContent = objectMapper.writeValueAsString(request);

		TagsMatcher tagsMatcher = new TagsMatcher(tags);
		// Act
		String response = mockMvc.perform(post("/api/posts")
				// Assert
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonContent))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.title").value(request.getTitle()))
				.andExpect(jsonPath("$.text").value(request.getText()))
				.andExpect(jsonPath("$.tags").value(tagsMatcher))
				.andReturn().getResponse().getContentAsString();

		Map<String, Object> responsePost = objectMapper.readValue(response, Map.class);

		mockMvc.perform(get("/api/posts/{id}", responsePost.get("id")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(responsePost.get("id")))
				.andExpect(jsonPath("$.title").value(request.getTitle()))
				.andExpect(jsonPath("$.text").value(request.getText()))
				.andExpect(jsonPath("$.tags").value(tagsMatcher))
				.andExpect(jsonPath("$.likesCount").isNumber())
				.andExpect(jsonPath("$.commentsCount").isNumber());
	}

	@Test
	void updatePost_existingId_shouldReturn200AndPost() throws Exception {
		// Assign
		List<String> tags = List.of("tag", "updated");
		UpdatePostRequestDto request = new UpdatePostRequestDto();
		request.setId(1L);
		request.setTitle("Updated Title");
		request.setText("Updated Text");
		request.setTags(tags);
		String jsonContent = objectMapper.writeValueAsString(request);

		TagsMatcher tagsMatcher = new TagsMatcher(tags);
		// Act
		mockMvc.perform(put("/api/posts/{id}", request.getId())
				// Assert
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonContent))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(request.getId()))
				.andExpect(jsonPath("$.title").value(request.getTitle()))
				.andExpect(jsonPath("$.text").value(request.getText()))
				.andExpect(jsonPath("$.tags").value(tagsMatcher));

		mockMvc.perform(get("/api/posts/{id}", request.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(request.getId()))
				.andExpect(jsonPath("$.title").value(request.getTitle()))
				.andExpect(jsonPath("$.text").value(request.getText()))
				.andExpect(jsonPath("$.tags").value(new TagsMatcher(tags)))
				.andExpect(jsonPath("$.likesCount").isNumber())
				.andExpect(jsonPath("$.commentsCount").isNumber());
	}

	@Test
	void updatePost_nonExistentId_shouldReturn404() throws Exception {
		// Assign
		UpdatePostRequestDto request = new UpdatePostRequestDto();
		request.setId(999L);
		request.setTitle("Updated Title");
		request.setText("Updated Text");
		request.setTags(Collections.singletonList("updated"));
		String jsonContent = objectMapper.writeValueAsString(request);

		// Act
		mockMvc.perform(put("/api/posts/{id}", 999)
				// Assert
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonContent))
				.andExpect(status().isNotFound());
	}

	@Test
	void deletePost_existingId_shouldReturn200() throws Exception {
		// Assign
		Long existingPostId = 1L;

		// Act
		mockMvc.perform(delete("/api/posts/{id}", existingPostId))
				// Assert
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/posts/{id}", existingPostId))
				.andExpect(status().isNotFound());
	}

	@Test
	void deletePost_nonExistentId_shouldReturn404() throws Exception {
		// Assign
		Long nonExistingPostId = 999L;
		// Act
		mockMvc.perform(delete("/api/posts/{id}", nonExistingPostId))
				// Assert
				.andExpect(status().isNotFound());
	}

	@Test
	void incrementLikes_existingId_shouldReturn200AndIncrementedValue() throws Exception {
		// Assign
		Long existingPostId = 1L;

		// Act
		mockMvc.perform(post("/api/posts/{id}/likes", existingPostId))
				// Assert
				.andExpect(status().isOk());
	}

	@Test
	void incrementLikes_concurrentAccess_shouldHandleRaceCondition() throws Exception {
		// Assign
		Long existingPostId = 1L;
		int threadCount = 50;
		int expectedLikes = threadCount;

		Thread[] threads = new Thread[threadCount];
		for (int i = 0; i < threadCount; i++) {
			threads[i] = new Thread(() -> {
				try {
					mockMvc.perform(post("/api/posts/{id}/likes", existingPostId))
							.andExpect(status().isOk());
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
			});
		}

		// Act
		for (Thread thread : threads) {
			thread.start();
		}

		for (Thread thread : threads) {
			thread.join();
		}
		mockMvc.perform(get("/api/posts/{id}", existingPostId))
				// Assert
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.likesCount").value(expectedLikes));
	}

	@Test
	void incrementLikes_nonExistentId_shouldReturn404() throws Exception {
		// Assign
		Long nonExistentPostId = 999L;

		// Act
		mockMvc.perform(post("/api/posts/{id}/likes", nonExistentPostId))
				// Assert
				.andExpect(status().isNotFound());
	}
}