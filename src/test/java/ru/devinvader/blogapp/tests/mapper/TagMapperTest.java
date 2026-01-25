package ru.devinvader.blogapp.tests.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ru.devinvader.blogapp.config.MapperTestConfiguration;
import ru.devinvader.blogapp.domain.Tag;
import ru.devinvader.blogapp.mapper.TagMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = MapperTestConfiguration.class)
class TagMapperTest {

    @Autowired
    private TagMapper tagMapper;

    @Test
    void toDomain_shouldConvertStringToTag() {
        // Assign
        String tagName = "тест";

        // Act
        Tag tag = tagMapper.toDomain(tagName);

        // Assert
        assertNotNull(tag);
        assertNull(tag.getId());
        assertEquals(tagName, tag.getName());
    }

    @Test
    void toDto_shouldConvertTagToString() {
        // Assign
        Tag tag = Tag.builder().id(1L).name("тест").build();

        // Act
        String tagName = tagMapper.toDto(tag);

        // Assert
        assertNotNull(tagName);
        assertEquals(tag.getName(), tagName);
    }
}