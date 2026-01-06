package ru.devinvader.blogapp.tests;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import ru.devinvader.blogapp.config.TestWebConfiguration;

@SpringJUnitWebConfig(classes = { TestWebConfiguration.class })
public class PostControllerTest {

	@Autowired
	private WebApplicationContext wac;
	private MockMvc mockMvc;

	@BeforeEach
	public void setup() {
		mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
	}

	@Test
	void searchPosts_correctParameters_shouldReturn200() throws Exception {
		mockMvc.perform(get("/api/posts").queryParam("search", "Lalala")
				.queryParam("pageNumber", "1").queryParam("pageSize", "5"))
				.andExpect(status().isOk());
	}

	@Test
	void getPost_correctParameters_shouldReturn200() throws Exception {
		mockMvc.perform(post("/api/posts/{id}", 1)).andExpect(status().isOk());
	}

	@Test
	void addPost_correctPost_shouldReturn201() throws Exception {
		String json = """
				{
					"title": "Название поста 3",
					"text": "Текст поста в формате Markdown...",
					"tags": ["tag_1", "tag_2"]
				}
				""";
		mockMvc.perform(post("/api/posts").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isCreated());
	}

	@Test
	void updatePost_correctUpdates_shouldReturn200() throws Exception {
		String json = """
				{
					"id": 3,
					"title": "Название поста 3",
					"text": "Текст поста в формате Markdown...",
					"tags": ["tag_1", "tag_2"]
				}
				""";
		mockMvc.perform(put("/api/posts/{id}", 3).contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk());
	}

	@Test
	void deletePost_correctId_shouldReturn200() throws Exception {
		mockMvc.perform(delete("/api/posts/{id}", 3)).andExpect(status().isOk());
	}

	@Test
	void incrementLike_correctPost_shouldReturn200() throws Exception {
		mockMvc.perform(post("/api/posts/{id}/likes", 3)).andExpect(status().isOk());
	}

	@Test
	void updatePostImage_correctPost_shouldReturn200() throws Exception {
		byte[] pngStub = new byte[] { (byte) 137, 80, 78, 71 };
		MockMultipartFile file = new MockMultipartFile("image", "image_name.jpg", "image/jpg", pngStub);

		mockMvc.perform(multipart("/api/posts/{id}/image", 3).file(file)).andExpect(status().isOk());
	}

	@Test
	void getPostImage_correctPost_shouldReturn200() throws Exception {
		mockMvc.perform(get("/api/posts/{id}/image", 3))
				.andExpect(status().isOk())
				.andExpect(content().contentType("application/octet-stream"));
	}

	@Test
	void getPostComments_correctPost_shouldReturn200() throws Exception {
		mockMvc.perform(get("/api/posts/{id}/comments", 1))
				.andExpect(status().isOk());
	}

	@Test
	void getPostComment_correctPost_shouldReturn200() throws Exception {
		mockMvc.perform(get("/api/posts/{id}/comments/{commentId}", 1, 1))
				.andExpect(status().isOk());
	}

	@Test
	void addPostComment_correctPost_shouldReturn200() throws Exception {
		String json = """
				{
					"postId": 1,
					"text": "Комментарий к посту 1"
				}
				""";
		mockMvc.perform(post("/api/posts/{id}/comments", 1).contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk());
	}

	@Test
	void updatePostComment_correctPost_shouldReturn200() throws Exception {
		String json = """
				{
					"id": 1,
					"postId": 1,
					"text": "Комментарий к посту 1"
				}
				""";
		mockMvc.perform(put("/api/posts/{id}/comments/{commentId}", 1, 1).contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk());
	}

	@Test
	void deletePostComment_correctPost_shouldReturn200() throws Exception {
		mockMvc.perform(delete("/api/posts/{id}/comments/{commentId}", 1, 1))
				.andExpect(status().isOk());
	}
}
