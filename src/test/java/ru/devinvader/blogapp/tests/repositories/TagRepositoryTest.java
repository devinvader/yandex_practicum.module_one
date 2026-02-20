package ru.devinvader.blogapp.tests.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.jdbc.Sql;
import ru.devinvader.blogapp.domain.Tag;
import ru.devinvader.blogapp.repository.TagRepository;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = {Repository.class}))
@Sql(scripts = "classpath:db/test/test_data.sql")
class TagRepositoryTest {

    @Autowired
    private TagRepository tagRepository;

    @Test
    void findByPostId_existingPostWithTags_shouldReturnTags() {
        // Arrange
        Long postId = 1L;

        // Act
        List<Tag> tags = tagRepository.findByPostId(postId);

        // Assert
        assertThat(tags).hasSize(2);
        assertThat(tags)
                .extracting(Tag::getName)
                .containsExactlyInAnyOrder("новости", "игры");
    }

    @Test
    void findByPostId_existingPostWithoutTags_shouldReturnEmptyList() {
        // Arrange
        Long postId = 3L;

        // Act
        List<Tag> tags = tagRepository.findByPostId(postId);

        // Assert
        assertThat(tags).isEmpty();
    }

    @Test
    void findByPostId_nonExistingPost_shouldReturnEmptyList() {
        // Arrange
        Long nonExistingPostId = 999L;

        // Act
        List<Tag> tags = tagRepository.findByPostId(nonExistingPostId);

        // Assert
        assertThat(tags).isEmpty();
    }

    @Test
    void findOrCreateTags_existingTags_shouldReturnExistingTagsWithIds() {
        // Arrange
        Set<Tag> existingTags = Set.of(
                Tag.builder().name("новости").build(),
                Tag.builder().name("игры").build()
        );

        // Act
        Set<Tag> result = tagRepository.findOrCreateTags(existingTags);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result)
                .allMatch(tag -> tag.getId() != null)
                .extracting(Tag::getName)
                .containsExactlyInAnyOrder("новости", "игры");

        // Verify IDs match existing ones from test data
        assertThat(result.stream()
                .filter(tag -> tag.getName().equals("новости"))
                .findFirst().orElseThrow().getId())
                .isEqualTo(1L);
    }

    @Test
    void findOrCreateTags_newTags_shouldCreateAndReturnTagsWithIds() {
        // Arrange
        Set<Tag> newTags = Set.of(
                Tag.builder().name("новый_тег1").build(),
                Tag.builder().name("новый_тег2").build()
        );

        // Act
        Set<Tag> result = tagRepository.findOrCreateTags(newTags);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result)
                .allMatch(tag -> tag.getId() != null && tag.getId() >= 5) // IDs should be >= 5 (next ID in sequence)
                .extracting(Tag::getName)
                .containsExactlyInAnyOrder("новый_тег1", "новый_тег2");
    }

    @Test
    void findOrCreateTags_mixedTags_shouldHandleBothExistingAndNew() {
        // Arrange
        Set<Tag> mixedTags = Set.of(
                Tag.builder().name("новости").build(), // Existing
                Tag.builder().name("новый_тег").build() // New
        );

        // Act
        Set<Tag> result = tagRepository.findOrCreateTags(mixedTags);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result)
                .allMatch(tag -> tag.getId() != null)
                .extracting(Tag::getName)
                .containsExactlyInAnyOrder("новости", "новый_тег");
    }

    @Test
    void findOrCreateTags_emptySet_shouldReturnEmptySet() {
        // Arrange
        Set<Tag> emptyTags = Set.of();

        // Act
        Set<Tag> result = tagRepository.findOrCreateTags(emptyTags);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findOrCreateTags_nullSet_shouldReturnEmptySet() {
        // Act
        Set<Tag> result = tagRepository.findOrCreateTags(null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void createPostTagRelation_shouldCreateRelation() {
        // Arrange
        Long postId = 3L; // Post without tags
        Long tagId = 2L; // Existing tag

        // Act
        tagRepository.createPostTagRelation(postId, tagId);

        // Assert
        List<Tag> postTags = tagRepository.findByPostId(postId);
        assertThat(postTags).hasSize(1);
        assertThat(postTags.get(0).getId()).isEqualTo(tagId);
    }

    @Test
    void createPostTagRelations_multipleTags_shouldCreateAllRelations() {
        // Arrange
        Long postId = 3L; // Post without tags
        Set<Long> tagIds = Set.of(1L, 2L, 4L);

        // Act
        tagRepository.createPostTagRelations(postId, tagIds);

        // Assert
        List<Tag> postTags = tagRepository.findByPostId(postId);
        assertThat(postTags).hasSize(3);
        assertThat(postTags)
                .extracting(Tag::getId)
                .containsExactlyInAnyOrder(1L, 2L, 4L);
    }

    @Test
    void createPostTagRelations_emptySet_shouldDoNothing() {
        // Arrange
        Long postId = 3L;
        Set<Long> emptyTagIds = Set.of();

        // Act
        tagRepository.createPostTagRelations(postId, emptyTagIds);

        // Assert
        List<Tag> postTags = tagRepository.findByPostId(postId);
        assertThat(postTags).isEmpty();
    }

    @Test
    void deletePostTagRelations_existingPostWithTags_shouldRemoveAllRelations() {
        // Arrange
        Long postId = 1L;
        List<Tag> tagsBeforeDeletion = tagRepository.findByPostId(postId);
        assertThat(tagsBeforeDeletion).isNotEmpty();

        // Act
        tagRepository.deletePostTagRelations(postId);

        // Assert
        List<Tag> tagsAfterDeletion = tagRepository.findByPostId(postId);
        assertThat(tagsAfterDeletion).isEmpty();
    }

    @Test
    void deletePostTagRelations_existingPostWithoutTags_shouldDoNothing() {
        // Arrange
        Long postId = 3L;
        List<Tag> tagsBeforeDeletion = tagRepository.findByPostId(postId);
        assertThat(tagsBeforeDeletion).isEmpty();

        // Act
        tagRepository.deletePostTagRelations(postId);

        // Assert
        List<Tag> tagsAfterDeletion = tagRepository.findByPostId(postId);
        assertThat(tagsAfterDeletion).isEmpty();
    }

    @Test
    void deletePostTagRelations_nonExistingPost_shouldDoNothing() {
        // Arrange
        Long nonExistingPostId = 999L;

        // Act & Assert (should not throw exception)
        assertDoesNotThrow(() -> tagRepository.deletePostTagRelations(nonExistingPostId));
    }
}