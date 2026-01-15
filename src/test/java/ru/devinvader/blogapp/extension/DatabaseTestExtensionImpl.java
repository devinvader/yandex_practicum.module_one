package ru.devinvader.blogapp.extension;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.test.context.junit.jupiter.SpringExtension;

public class DatabaseTestExtensionImpl implements BeforeEachCallback, AfterEachCallback {

	@Autowired
	private DataSourceInitializer databaseInitializer;

	@Override
	public void beforeEach(ExtensionContext context) throws Exception {
		ApplicationContext applicationContext = SpringExtension.getApplicationContext(context);
		databaseInitializer = applicationContext.getBean(DataSourceInitializer.class);
		databaseInitializer.afterPropertiesSet();
	}

	@Override
	public void afterEach(ExtensionContext context) throws Exception {
		// Очищаем базу данных после теста
		databaseInitializer.destroy();
	}
}