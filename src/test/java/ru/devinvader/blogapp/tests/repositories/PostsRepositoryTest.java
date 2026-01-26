package ru.devinvader.blogapp.tests.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import ru.devinvader.blogapp.domain.PageResult;
import ru.devinvader.blogapp.domain.Post;
import ru.devinvader.blogapp.domain.Tag;
import ru.devinvader.blogapp.repository.CommentsRepository;
import ru.devinvader.blogapp.repository.PostsRepository;
import ru.devinvader.blogapp.repository.TagRepository;
import ru.devinvader.blogapp.repository.search.SearchSpecification;
import ru.devinvader.blogapp.repository.search.TagSearchSpecification;
import ru.devinvader.blogapp.repository.search.TitleSearchSpecification;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@DataJdbcTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = {Repository.class}))
@Sql(scripts = "classpath:db/test/test_data.sql")
class PostsRepositoryTest {
    @MockitoBean
    private TagRepository tagRepository;
    @MockitoBean
    private CommentsRepository commentsRepository;
    @Autowired
    private PostsRepository postRepository;

    @Test
    void create_shouldCallTagRepositoryAndReturnPostWithId() {
        // Arrange
        List<Tag> tags = List.of(
                Tag.builder().name("тест").build(),
                Tag.builder().name("новости").build()
        );
        Set<Tag> expectedTags = Set.of(
                Tag.builder().id(5L).name("тест").build(),
                Tag.builder().id(1L).name("новости").build()
        );
        Post post = Post.builder()
                .title("Test Post")
                .text("Test Content")
                .tags(tags)
                .build();

        when(tagRepository.findOrCreateTags(new HashSet<>(tags))).thenReturn(expectedTags);

        // Act
        Post createdPost = postRepository.create(post);

        // Assert
        assertNotNull(createdPost.getId());
        assertEquals(6L, createdPost.getId());
        assertEquals("Test Post", createdPost.getTitle());
        assertEquals("Test Content", createdPost.getText());
        assertThat(createdPost.getTags()).hasSize(2);

        verify(tagRepository).findOrCreateTags(new HashSet<>(tags));
        verify(tagRepository).createPostTagRelations(6L, Set.of(5L, 1L));
    }

    @Test
    void create_withoutTags_shouldNotCallTagRepository() {
        // Arrange
        Post post = Post.builder()
                .title("Test Post Without Tags")
                .text("Test Content")
                .build();

        // Act
        Post createdPost = postRepository.create(post);

        // Assert
        assertNotNull(createdPost.getId());
        assertEquals("Test Post Without Tags", createdPost.getTitle());
        assertEquals("Test Content", createdPost.getText());
        assertThat(createdPost.getTags()).isNull();

        verify(tagRepository, never()).findOrCreateTags(any());
        verify(tagRepository, never()).createPostTagRelations(anyLong(), any());
    }

    @Test
    void update_existingPostWithTags_shouldUpdateAndReturnPost() {
        // Arrange
        Long postId = 1L;
        List<Tag> newTags = List.of(Tag.builder().name("обновленный").build());
        Set<Tag> expectedTags = Set.of(Tag.builder().id(5L).name("обновленный").build());

        Post post = Post.builder()
                .id(postId)
                .title("Updated Title")
                .text("Updated Text")
                .tags(newTags)
                .build();

        when(tagRepository.findOrCreateTags(new HashSet<>(newTags))).thenReturn(expectedTags);
        when(tagRepository.findByPostId(postId)).thenReturn(List.copyOf(expectedTags));
        when(commentsRepository.countByPostId(postId)).thenReturn(2);

        // Act
        Optional<Post> updatedPost = postRepository.update(post);

        // Assert
        assertTrue(updatedPost.isPresent());
        assertEquals("Updated Title", updatedPost.get().getTitle());
        assertEquals("Updated Text", updatedPost.get().getText());
        assertThat(updatedPost.get().getTags()).hasSize(1);

        verify(tagRepository).deletePostTagRelations(postId);
        verify(tagRepository).findOrCreateTags(new HashSet<>(newTags));
        verify(tagRepository).createPostTagRelations(postId, Set.of(5L));
    }

    @Test
    void update_existingPostWithoutTags_shouldRemoveExistingTags() {
        // Arrange
        Long postId = 1L;
        Post post = Post.builder()
                .id(postId)
                .title("Updated Title Without Tags")
                .text("Updated Text")
                .build();

        when(tagRepository.findByPostId(postId)).thenReturn(List.of());
        when(commentsRepository.countByPostId(postId)).thenReturn(2);

        // Act
        Optional<Post> updatedPost = postRepository.update(post);

        // Assert
        assertTrue(updatedPost.isPresent());
        assertThat(updatedPost.get().getTags()).isEmpty();

        verify(tagRepository).deletePostTagRelations(postId);
        verify(tagRepository, never()).findOrCreateTags(any());
        verify(tagRepository, never()).createPostTagRelations(anyLong(), any());
    }

    @Test
    void update_nonExistingPost_shouldReturnEmptyOptional() {
        // Arrange
        Post post = Post.builder()
                .id(999L)
                .title("Updated Title")
                .text("Updated Text")
                .build();

        // Act
        Optional<Post> updatedPost = postRepository.update(post);

        // Assert
        assertTrue(updatedPost.isEmpty());
        verify(tagRepository, never()).deletePostTagRelations(anyLong());
    }

    @Test
    void findById_existingPost_shouldReturnPostWithTagsAndCommentsCount() {
        // Arrange
        Long postId = 1L;
        List<Tag> mockTags = List.of(
                Tag.builder().id(1L).name("новости").build(),
                Tag.builder().id(3L).name("игры").build()
        );
        Integer mockCommentsCount = 2;

        when(tagRepository.findByPostId(postId)).thenReturn(mockTags);
        when(commentsRepository.countByPostId(postId)).thenReturn(mockCommentsCount);

        // Act
        Optional<Post> foundPost = postRepository.findById(postId);

        // Assert
        assertTrue(foundPost.isPresent());
        Post post = foundPost.get();

        assertEquals(postId, post.getId());
        assertEquals("Пост с новостями", post.getTitle());
        assertEquals("Очень короткий текст", post.getText());
        assertEquals(0, post.getLikesCount());
        assertEquals(mockCommentsCount, post.getCommentsCount());
        assertThat(post.getTags()).hasSize(2);

        verify(tagRepository).findByPostId(postId);
        verify(commentsRepository).countByPostId(postId);
    }

    @Test
    void findById_nonExistingPost_shouldReturnEmptyOptional() {
        // Arrange
        Long nonExistingPostId = 999L;

        // Act
        Optional<Post> foundPost = postRepository.findById(nonExistingPostId);

        // Assert
        assertTrue(foundPost.isEmpty());
        verify(tagRepository, never()).findByPostId(anyLong());
        verify(commentsRepository, never()).countByPostId(anyLong());
    }

    @Test
    void delete_existingPost_shouldReturnTrue() {
        // Arrange
        Long existingPostId = 1L;

        // Act
        boolean isDeleted = postRepository.delete(existingPostId);

        // Assert
        assertTrue(isDeleted);

        Optional<Post> postAfterDeletion = postRepository.findById(existingPostId);
        assertTrue(postAfterDeletion.isEmpty());
    }

    @Test
    void delete_nonExistingPost_shouldReturnFalse() {
        // Arrange
        Long nonExistingPostId = 999L;

        // Act
        boolean isDeleted = postRepository.delete(nonExistingPostId);

        // Assert
        assertFalse(isDeleted);
    }

    @Test
    void incrementLikes_existingPost_shouldReturnUpdatedLikesCount() {
        // Arrange
        Long postId = 1L;
        int initialLikes = 0;
        int expectedLikes = initialLikes + 1;

        // Act
        Optional<Integer> updatedLikes = postRepository.incrementLikes(postId);

        // Assert
        assertTrue(updatedLikes.isPresent());
        assertEquals(expectedLikes, updatedLikes.get());

        Optional<Post> postAfterIncrement = postRepository.findById(postId);
        assertTrue(postAfterIncrement.isPresent());
        assertEquals(expectedLikes, postAfterIncrement.get().getLikesCount());
    }

    @Test
    void incrementLikes_nonExistingPost_shouldReturnEmptyOptional() {
        // Arrange
        Long nonExistingPostId = 999L;

        // Act
        Optional<Integer> updatedLikes = postRepository.incrementLikes(nonExistingPostId);

        // Assert
        assertTrue(updatedLikes.isEmpty());
    }

    @Test
    void isExists_existingPost_shouldReturnTrue() {
        // Arrange
        Long existingPostId = 1L;

        // Act
        boolean exists = postRepository.isExists(existingPostId);

        // Assert
        assertTrue(exists);
    }

    @Test
    void isExists_nonExistingPost_shouldReturnFalse() {
        // Arrange
        Long nonExistingPostId = 999L;

        // Act
        boolean exists = postRepository.isExists(nonExistingPostId);

        // Assert
        assertFalse(exists);
    }

    @Test
    void search_withoutSpecification_shouldReturnAllPostsPaginated() {
        // Arrange
        int pageNumber = 0;
        int pageSize = 10;

        when(tagRepository.findByPostId(1L)).thenReturn(List.of(
                Tag.builder().id(1L).name("новости").build(),
                Tag.builder().id(3L).name("игры").build()
        ));
        when(tagRepository.findByPostId(2L)).thenReturn(List.of(
                Tag.builder().id(2L).name("подкасты").build()
        ));
        when(tagRepository.findByPostId(3L)).thenReturn(List.of());
        when(tagRepository.findByPostId(4L)).thenReturn(List.of(
                Tag.builder().id(2L).name("подкасты").build(),
                Tag.builder().id(3L).name("игры").build()
        ));
        when(tagRepository.findByPostId(5L)).thenReturn(List.of(
                Tag.builder().id(1L).name("новости").build(),
                Tag.builder().id(2L).name("подкасты").build(),
                Tag.builder().id(3L).name("игры").build()
        ));

        when(commentsRepository.countByPostId(1L)).thenReturn(2);
        when(commentsRepository.countByPostId(2L)).thenReturn(1);
        when(commentsRepository.countByPostId(3L)).thenReturn(0);
        when(commentsRepository.countByPostId(4L)).thenReturn(0);
        when(commentsRepository.countByPostId(5L)).thenReturn(0);

        // Act
        PageResult<Post> result = postRepository.search(null, pageNumber, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(5, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isFirst());
        assertTrue(result.isLast());
        assertThat(result.getContent()).hasSize(5);

        // Verify all posts have correct data
        Post firstPost = result.getContent().stream()
                .filter(p -> p.getId().equals(1L))
                .findFirst()
                .orElseThrow();
        assertEquals("Пост с новостями", firstPost.getTitle());
        assertEquals(2, firstPost.getTags().size());
        assertEquals(2, firstPost.getCommentsCount());
    }

    @Test
    void search_withEmptySpecification_shouldReturnAllPosts() {
        // Arrange
        int pageNumber = 0;
        int pageSize = 10;
        SearchSpecification emptySpecification = SearchSpecification.or(List.of());

        // Act
        PageResult<Post> result = postRepository.search(emptySpecification, pageNumber, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.getTotalElements());
    }

    @Test
    void search_withTitleSpecification_shouldReturnFilteredPosts() {
        // Arrange
        int pageNumber = 0;
        int pageSize = 10;
        String searchTitle = "новостям";

        SearchSpecification spec = new TitleSearchSpecification(searchTitle);

        when(tagRepository.findByPostId(1L)).thenReturn(List.of(
                Tag.builder().id(1L).name("новости").build(),
                Tag.builder().id(3L).name("игры").build()
        ));
        when(commentsRepository.countByPostId(1L)).thenReturn(2);

        // Act
        PageResult<Post> result = postRepository.search(spec, pageNumber, pageSize);

        // Assert
        assertNotNull(result);
        assertThat(result.getContent()).hasSize(1);
        assertEquals("Пост с новостями", result.getContent().get(0).getTitle());
    }

    @Test
    void search_withTagSpecification_shouldReturnFilteredPosts() {
        // Arrange
        int pageNumber = 0;
        int pageSize = 10;

        SearchSpecification spec = new TagSearchSpecification(List.of("новости", "игры"));

        when(tagRepository.findByPostId(1L)).thenReturn(List.of(
                Tag.builder().id(1L).name("новости").build(),
                Tag.builder().id(3L).name("игры").build()
        ));
        when(tagRepository.findByPostId(5L)).thenReturn(List.of(
                Tag.builder().id(1L).name("новости").build(),
                Tag.builder().id(2L).name("подкасты").build(),
                Tag.builder().id(3L).name("игры").build()
        ));

        when(commentsRepository.countByPostId(1L)).thenReturn(2);
        when(commentsRepository.countByPostId(5L)).thenReturn(0);

        // Act
        PageResult<Post> result = postRepository.search(spec, pageNumber, pageSize);

        // Assert
        assertNotNull(result);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent())
                .extracting(Post::getId)
                .containsExactlyInAnyOrder(1L, 5L);
    }

    @Test
    void search_withCombinedSpecifications_shouldReturnFilteredPosts() {
        // Arrange
        int pageNumber = 0;
        int pageSize = 10;

        SearchSpecification spec = SearchSpecification.and(List.of(
                new TitleSearchSpecification("новостями"),
                new TagSearchSpecification(List.of("новости"))
        ));

        when(tagRepository.findByPostId(1L)).thenReturn(List.of(
                Tag.builder().id(1L).name("новости").build(),
                Tag.builder().id(3L).name("игры").build()
        ));
        when(commentsRepository.countByPostId(1L)).thenReturn(2);

        // Act
        PageResult<Post> result = postRepository.search(spec, pageNumber, pageSize);

        // Assert
        assertNotNull(result);
        assertThat(result.getContent()).hasSize(1);
        assertEquals(1L, result.getContent().get(0).getId());
    }

    @Test
    void search_withPagination_shouldReturnCorrectPage() {
        // Arrange
        int totalPosts = 5;
        int pageSize = 2;

        // Mock for first page posts (1, 2)
        when(tagRepository.findByPostId(anyLong())).thenReturn(List.of());
        when(commentsRepository.countByPostId(anyLong())).thenReturn(0);

        // Act - First page
        PageResult<Post> firstPage = postRepository.search(SearchSpecification.and(List.of(
                new TitleSearchSpecification(""),
                new TagSearchSpecification(List.of())
        )), 0, pageSize);
        // Act - Second page
        PageResult<Post> secondPage = postRepository.search(SearchSpecification.and(List.of(
                new TitleSearchSpecification(""),
                new TagSearchSpecification(List.of())
        )), 1, pageSize);
        // Act - third page
        PageResult<Post> thirdPage = postRepository.search(SearchSpecification.and(List.of(
                new TitleSearchSpecification(""),
                new TagSearchSpecification(List.of())
        )), 2, pageSize);


        // Assert
        assertEquals(pageSize, firstPage.getContent().size());
        assertEquals(pageSize, secondPage.getContent().size());
        assertEquals(1, thirdPage.getContent().size());
        assertEquals(totalPosts, firstPage.getTotalElements());
        assertEquals(totalPosts, secondPage.getTotalElements());
        assertEquals(totalPosts, thirdPage.getTotalElements());
        assertTrue(firstPage.isFirst());
        assertFalse(firstPage.isLast());
        assertFalse(secondPage.isFirst());
        assertFalse(secondPage.isLast());
        assertFalse(thirdPage.isFirst());
        assertTrue(thirdPage.isLast());
    }
}