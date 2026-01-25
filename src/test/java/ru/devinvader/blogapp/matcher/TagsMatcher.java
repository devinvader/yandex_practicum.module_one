package ru.devinvader.blogapp.matcher;

import java.util.Collection;
import java.util.List;

import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TagsMatcher extends BaseMatcher<List<String>> {
	private final List<String> expectedTags;

	@Override
	public boolean matches(Object actual) {
		if (actual == null || !(actual instanceof Collection collection)) {
			return false;
		}
		return expectedTags.containsAll(collection);
	}

	@Override
	public void describeTo(Description description) {
		describeMismatch(expectedTags, description);
	}

}
