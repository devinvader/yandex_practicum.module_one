# Бэк для блога
## Преамбула

Это backend-приложение для блога, реализованное на Java с использованием Spring Framework. Приложение предоставляет REST API для управления постами, комментариями и изображениями в блоге.

## Технологический стек

- Java 21
- Spring Framework 6.2.15
  - Spring Web MVC
  - Spring Data JDBC
- Maven
- Jackson
- Lombok
- Database: H2
- JUnit 5 и Mockito для тестирования

## Архитектура приложения

Приложение разбито на слои:

- `controller` - контроллеры для обработки запросов к API
- `service` - сервисы для бизнес-логики
- `repository` - репозитории для работы с базой данных

![Взаимодействие слоёв](.images/diagram.png)

БД использует H2 базу данных.

src/main/resources/schema.sql используется для инициализации.
![Схема БД](.images/database.png)

src/test/resources/reset_tables.sql используется для очистки таблиц для их повторной инициализации.
src/test/resources/test_data.sql используется для заполнения базы данных тестовыми данными.

## API Endpoints

### Посты

- `GET /api/posts` - Поиск постов с пагинацией
- `GET /api/posts/{id}` - Получение поста по ID
- `POST /api/posts` - Создание нового поста
- `PUT /api/posts/{id}` - Обновление поста
- `DELETE /api/posts/{id}` - Удаление поста
- `POST /api/posts/{id}/likes` - Увеличение количества лайков

### Комментарии

- `GET /api/posts/{postId}/comments` - Получение всех комментариев к посту
- `GET /api/posts/{postId}/comments/{commentId}` - Получение конкретного комментария
- `POST /api/posts/{postId}/comments` - Создание нового комментария
- `PUT /api/posts/{postId}/comments/{commentId}` - Обновление комментария
- `DELETE /api/posts/{postId}/comments/{commentId}` - Удаление комментария

### Изображения

- `PUT /api/posts/{postId}/image` - Загрузка/обновление изображения для поста
- `GET /api/posts/{postId}/image` - Получение изображения поста

## Сборка и запуск

### Требования

- Java 21
- Maven 3.8+
- Apache Tomcat 9+

### Сборка проекта

```bash
mvn clean package
```

### Развертывание

Собранный WAR файл необходимо поместить в директорию `webapps` сервера Tomcat:

```bash
cp target/blogapp.war $TOMCAT_HOME/webapps/ROOT.war
```

Сервис будет доступен по http://localhost:8080/*.
По-стандарту фронт имеет доступ ко всем эндпоинтам, начинающимися с /api.
См. настройки CORS src/main/java/ru/devinvader/blogapp/configuration/CorsConfiguration.java

### Конфигурация

Приложение использует H2 базу данных, которая хранится в файле `./data/blogdb`.
Конфигурация базы данных находится в файле `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:h2:file:./data/blogdb
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver
```