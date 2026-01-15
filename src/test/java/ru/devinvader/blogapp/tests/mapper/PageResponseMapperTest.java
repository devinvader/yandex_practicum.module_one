package ru.devinvader.blogapp.tests.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ru.devinvader.blogapp.config.MapperTestConfiguration;
import ru.devinvader.blogapp.domain.PageResult;
import ru.devinvader.blogapp.dto.CreateCommentRequestDto;
import ru.devinvader.blogapp.dto.PageResponseDto;
import ru.devinvader.blogapp.mapper.PageResponseMapper;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = MapperTestConfiguration.class)
class PageResponseMapperTest {

	@Autowired
	private PageResponseMapper pageResponseMapper;

	@ParameterizedTest
	@MethodSource("providePageResultsAndExpected")
	void toDto_shouldConvertPageResultToPageResponseDto(PageResult<String> pageResult,
			PageResponseDto<String> expectedPageResponseDto) {
		// Act
		PageResponseDto<String> pageResponseDto = pageResponseMapper.toDto(pageResult);

		// Assert
		assertNotNull(pageResponseDto);
		assertEquals(pageResponseDto, expectedPageResponseDto);
	}

	private static Stream<Arguments> providePageResultsAndExpected() {
		// Assign
		List<String> threeItemContent = List.of("item1", "item2", "item3");
		List<String> oneItemContent = List.of("justOneItem");

		return Stream.of(
				Arguments.of(
						PageResult.of(oneItemContent, 1, 1, 3),
						PageResponseDto.<String>builder().posts(oneItemContent).hasNext(true).hasPrev(true).lastPage(3).build()),
				Arguments.of(
						PageResult.of(oneItemContent, 0, 1, 1),
						PageResponseDto.<String>builder().posts(oneItemContent).hasNext(false).hasPrev(false).lastPage(1)
								.build()),
				Arguments.of(
						PageResult.of(threeItemContent, 2, 3, 9),
						PageResponseDto.<String>builder().posts(threeItemContent).hasNext(false).hasPrev(true).lastPage(3)
								.build()));
	}
}