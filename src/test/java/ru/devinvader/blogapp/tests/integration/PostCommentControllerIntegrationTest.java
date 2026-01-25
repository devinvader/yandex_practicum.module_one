package ru.devinvader.blogapp.tests.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.ObjectMapper;

import ru.devinvader.blogapp.config.IntegrationTestConfiguration;
import ru.devinvader.blogapp.dto.CreateCommentRequestDto;
import ru.devinvader.blogapp.dto.UpdateCommentRequestDto;
import ru.devinvader.blogapp.extension.DatabaseTestExtension;

@SpringJUnitWebConfig(classes = { IntegrationTestConfiguration.class })
@DatabaseTestExtension
public class PostCommentControllerIntegrationTest {

	@Autowired
	private WebApplicationContext wac;

	private MockMvc mockMvc;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	public void setup() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
	}

	@Test
	void getPostComments_existingPostId_shouldReturn200AndComments() throws Exception {
		// Assign
		Long existingPostId = 1L;

		// Act
		mockMvc.perform(get("/api/posts/{postId}/comments", existingPostId))
				// Assert
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());
	}

	@ParameterizedTest
	@MethodSource("provideCreateCommentsData")
	void createPostComment_existingPostId_shouldReturn200AndComment(CreateCommentRequestDto requestData,
			Long expectedPostId) throws Exception {
		// Assign
		String jsonContent = objectMapper.writeValueAsString(requestData);

		// Act
		mockMvc.perform(post("/api/posts/{postId}/comments", requestData.getPostId())
				// Assert
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonContent))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.postId").value(expectedPostId))
				.andExpect(jsonPath("$.text").value(requestData.getText()));
	}

	@ParameterizedTest
	@MethodSource("provideExistingCommentsData")
	void getPostComment_existingPostIdAndCommentId_shouldReturn200AndComment(Long postId, Long commentId,
			String expectedText) throws Exception {
		// Assign

		// Act
		mockMvc.perform(get("/api/posts/{postId}/comments/{commentId}", postId, commentId))
				// Assert
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(commentId))
				.andExpect(jsonPath("$.postId").value(postId))
				.andExpect(jsonPath("$.text").value(expectedText));
	}

	@Test
	void getPostComment_nonExistentCommentId_shouldReturn404() throws Exception {
		// Assign
		Long existingPostId = 1L;
		Long nonExistentCommentId = 999L;

		// Act
		mockMvc.perform(get("/api/posts/{postId}/comments/{commentId}", existingPostId, nonExistentCommentId))
				// Assert
				.andExpect(status().isNotFound());
	}

	@Test
	void getPostComment_nonExistentPostId_shouldReturn404() throws Exception {
		// Assign
		Long nonExistentPostId = 999L;
		Long existingCommentId = 1L;

		// Act
		mockMvc.perform(get("/api/posts/{postId}/comments/{commentId}", nonExistentPostId, existingCommentId))
				// Assert
				.andExpect(status().isNotFound());
	}

	@Test
	void createComment_validData_shouldReturn200AndComment() throws Exception {
		// Assign
		Long existingPostId = 1L;
		CreateCommentRequestDto request = new CreateCommentRequestDto();
		request.setPostId(existingPostId);
		request.setText("Test comment");
		String jsonContent = objectMapper.writeValueAsString(request);

		// Act
		mockMvc.perform(post("/api/posts/{postId}/comments", existingPostId)
				// Assert
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonContent))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.postId").value(existingPostId))
				.andExpect(jsonPath("$.text").value("Test comment"));
	}

	@Test
	void updateComment_existingComment_shouldReturn200AndComment() throws Exception {
		// Assign
		UpdateCommentRequestDto request = new UpdateCommentRequestDto();
		request.setId(2L);
		request.setPostId(1L);
		request.setText("Updated comment");
		String jsonContent = objectMapper.writeValueAsString(request);

		// Act
		mockMvc.perform(put("/api/posts/{postId}/comments/{commentId}", request.getPostId(), request.getId())
				// Assert
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonContent))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(2))
				.andExpect(jsonPath("$.postId").value(1))
				.andExpect(jsonPath("$.text").value("Updated comment"));
	}

	@Test
	void updateComment_nonExistentComment_shouldReturn404() throws Exception {
		// Assign
		UpdateCommentRequestDto request = new UpdateCommentRequestDto();
		request.setId(999L);
		request.setPostId(1L);
		request.setText("Updated comment");
		String jsonContent = objectMapper.writeValueAsString(request);

		// Act
		mockMvc.perform(put("/api/posts/{postId}/comments/{commentId}", request.getPostId(), request.getId())
				// Assert
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonContent))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteComment_existingComment_shouldReturn200() throws Exception {
		// Assign
		Long existingPostId = 1L;
		Long existingCommentId = 1L;

		// Act
		mockMvc.perform(delete("/api/posts/{postId}/comments/{commentId}", existingPostId, existingCommentId))
				// Assert
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/posts/{postId}/comments/{commentId}", existingPostId, existingCommentId))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteComment_nonExistentComment_shouldReturn404() throws Exception {
		// Assign
		Long existingPostId = 1L;
		Long nonExistentCommentId = 999L;

		// Act
		mockMvc.perform(delete("/api/posts/{postId}/comments/{commentId}", existingPostId, nonExistentCommentId))
				// Assert
				.andExpect(status().isNotFound());
	}

	// Метод-источник данных для создания комментариев
	private static Stream<Arguments> provideCreateCommentsData() {
		return Stream.of(
				Arguments.of(
						CreateCommentRequestDto.builder().text("Testing").postId(1L).build(), 1L),
				Arguments.of(
						CreateCommentRequestDto.builder().text("Fdsfs").postId(1L).build(), 1L),
				Arguments.of(
						CreateCommentRequestDto.builder().text("Testosji ji jiset jis ji").postId(2L).build(), 2L));
	}

	// Метод-источник данных для получения комментариев
	private static Stream<Arguments> provideExistingCommentsData() {
		return Stream.of(
				Arguments.of(1L, 1L,
						"Я знаю 10 фактов про тебя: 1. ты читаешь этот текст, 2. ты ревьюишь этот код...!"),
				Arguments.of(1L, 2L, "Тест"),
				Arguments.of(2L, 3L, "Ещё один коммент"));
	}
}