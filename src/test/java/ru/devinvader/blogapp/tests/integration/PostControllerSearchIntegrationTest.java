package ru.devinvader.blogapp.tests.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import ru.devinvader.blogapp.config.IntegrationTestConfiguration;
import ru.devinvader.blogapp.extension.DatabaseTestExtension;

@SpringJUnitWebConfig(classes = { IntegrationTestConfiguration.class })
@DatabaseTestExtension
public class PostControllerSearchIntegrationTest {

	@Autowired
	private WebApplicationContext wac;

	private MockMvc mockMvc;

	@BeforeEach
	public void setup() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
	}

	@Test
	void search_byTitle_shouldReturnMatchingPosts() throws Exception {
		// Assign
		String searchQuery = "новостями";
		int pageNumber = 1;
		int pageSize = 10;

		// Act & Assert
		mockMvc.perform(get("/api/posts")
				.queryParam("search", searchQuery)
				.queryParam("pageNumber", String.valueOf(pageNumber))
				.queryParam("pageSize", String.valueOf(pageSize)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posts").isArray())
				.andExpect(jsonPath("$.posts.length()").value(1))
				.andExpect(jsonPath("$.posts[0].id").value(1))
				.andExpect(jsonPath("$.posts[0].title").value("Пост с новостями"))
				.andExpect(jsonPath("$.hasPrev").value(false))
				.andExpect(jsonPath("$.hasNext").value(false));
	}

	@Test
	void search_byTag_shouldReturnMatchingPosts() throws Exception {
		// Assign
		String searchQuery = "#новости";
		int pageNumber = 1;
		int pageSize = 10;

		// Act & Assert
		mockMvc.perform(get("/api/posts")
				.queryParam("search", searchQuery)
				.queryParam("pageNumber", String.valueOf(pageNumber))
				.queryParam("pageSize", String.valueOf(pageSize)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posts").isArray())
				.andExpect(jsonPath("$.posts.length()").value(2))
				.andExpect(jsonPath("$.posts[0].id").value(1))
				.andExpect(jsonPath("$.posts[0].title").value("Пост с новостями"))
				.andExpect(jsonPath("$.posts[0].tags").isArray())
				.andExpect(jsonPath("$.posts[0].tags.length()").value(2))
				.andExpect(jsonPath("$.posts[1].id").value(5))
				.andExpect(jsonPath("$.posts[1].title").value("Пост с 3 тегами"))
				.andExpect(jsonPath("$.posts[1].tags").isArray())
				.andExpect(jsonPath("$.posts[1].tags.length()").value(3))
				.andExpect(jsonPath("$.hasPrev").value(false))
				.andExpect(jsonPath("$.hasNext").value(false));
	}

	@Test
	void search_byTitleAndTag_shouldReturnMatchingPosts() throws Exception {
		// Assign
		String searchQuery = "пост #подкасты";
		int pageNumber = 1;
		int pageSize = 10;

		// Act & Assert
		mockMvc.perform(get("/api/posts")
				.queryParam("search", searchQuery)
				.queryParam("pageNumber", String.valueOf(pageNumber))
				.queryParam("pageSize", String.valueOf(pageSize)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posts").isArray())
				.andExpect(jsonPath("$.posts.length()").value(2))
				.andExpect(jsonPath("$.posts[0].id").value(2))
				.andExpect(jsonPath("$.posts[1].id").value(5))
				.andExpect(jsonPath("$.posts[0].title").value("Пост с подкастом"))
				.andExpect(jsonPath("$.posts[0].tags").isArray())
				.andExpect(jsonPath("$.posts[0].tags.length()").value(1))
				.andExpect(jsonPath("$.posts[0].tags[0]").value("подкасты"))
				.andExpect(jsonPath("$.hasPrev").value(false))
				.andExpect(jsonPath("$.hasNext").value(false));
	}

	@Test
	void search_withPagination_shouldReturnCorrectPage() throws Exception {
		// Assign
		String searchQuery = "Пост";
		int pageNumber = 2;
		int pageSize = 1;

		// Act & Assert
		mockMvc.perform(get("/api/posts")
				.queryParam("search", searchQuery)
				.queryParam("pageNumber", String.valueOf(pageNumber))
				.queryParam("pageSize", String.valueOf(pageSize)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posts").isArray())
				.andExpect(jsonPath("$.posts.length()").value(1))
				.andExpect(jsonPath("$.hasPrev").value(true))
				.andExpect(jsonPath("$.hasNext").value(true));
	}

	@Test
	void search_emptyQuery_shouldReturnAllPosts() throws Exception {
		// Assign
		String searchQuery = "";
		int pageNumber = 1;
		int pageSize = 10;

		// Act & Assert
		mockMvc.perform(get("/api/posts")
				.queryParam("search", searchQuery)
				.queryParam("pageNumber", String.valueOf(pageNumber))
				.queryParam("pageSize", String.valueOf(pageSize)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posts").isArray())
				.andExpect(jsonPath("$.posts.length()").value(5));
	}

	@Test
	void search_longText_shouldReturnAllPosts() throws Exception {
		// Assign
		String searchQuery = "подкастом";
		int pageNumber = 1;
		int pageSize = 10;

		// Act
		mockMvc.perform(get("/api/posts")
				.queryParam("search", searchQuery)
				.queryParam("pageNumber", String.valueOf(pageNumber))
				.queryParam("pageSize", String.valueOf(pageSize)))
				// Assert
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posts").isArray())
				.andExpect(jsonPath("$.posts.length()").value(1))
				.andExpect(jsonPath("$.posts[0].text").value(
						"Lorem ipsum dolor sit amet, consectetuer adipiscing elit. Aenean commodo ligula eget dolor. Aenean massa. Cum sociis natoque pen…"));
	}

	@Test
	void search_nonExistentTerm_shouldReturnEmptyList() throws Exception {
		// Assign
		String searchQuery = "несуществующийзапрос";
		int pageNumber = 1;
		int pageSize = 10;

		// Act & Assert
		mockMvc.perform(get("/api/posts")
				.queryParam("search", searchQuery)
				.queryParam("pageNumber", String.valueOf(pageNumber))
				.queryParam("pageSize", String.valueOf(pageSize)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posts").isArray())
				.andExpect(jsonPath("$.posts.length()").value(0))
				.andExpect(jsonPath("$.hasPrev").value(false))
				.andExpect(jsonPath("$.hasNext").value(false));
	}
}