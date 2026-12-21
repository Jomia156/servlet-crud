# CRUD Servlet Application

Это простое CRUD-приложение (Create, Read, Update, Delete) на базе сервлетов для управления постами.

## Технологии

- Java 11
- Maven
- Java Servlet API 4.0.1
- Gson 2.8.9
- Spring Framework 5.3.23 (spring-context, spring-web)
- Apache Tomcat (для запуска)

## Dependency Injection со Spring (Java Config)

В ветке `feature/di-java` ручное создание зависимостей в `MainServlet.init()` заменено
на Spring DI с использованием Java-конфигурации (класс `ApplicationConfig` с `@Bean`-методами):

```java
@Configuration
public class ApplicationConfig {

    @Bean
    public PostRepository postRepository() {
        return new PostRepository();
    }

    @Bean
    public PostService postService(PostRepository repository) {
        return new PostService(repository);
    }

    @Bean
    public PostController postController(PostService service) {
        return new PostController(service);
    }
}
```

```java
@Override
public void init() {
    final var context = new AnnotationConfigApplicationContext(ApplicationConfig.class);
    controller = context.getBean(PostController.class);
}
```

### Как это работает

- Классы `PostRepository`, `PostService`, `PostController` не содержат Spring-аннотаций
  (остаются обычными POJO).
- `ApplicationConfig` помечен `@Configuration` — Spring создаёт контекст на основе
  объявленных `@Bean`-методов.
- Зависимости между бинами передаются через параметры `@Bean`-методов
  (`PostService` получает `PostRepository`, `PostController` получает `PostService`).
- `MainServlet` получает готовый бин контроллера из `ApplicationContext`.

Функциональность CRUD при этом не изменилась.

## Структура проекта

```
src/
├── main/
│   ├── java/
│   │   └── ru/netology/servlet/
│   │       ├── config/
│   │       │   └── ApplicationConfig.java     # Spring-конфигурация (Java Config, @Bean)
│   │       ├── controller/
│   │       │   └── PostController.java       # Контроллер для обработки запросов
│   │       ├── exception/
│   │       │   └── NotFoundException.java    # Исключение для ненайденных ресурсов
│   │       ├── model/
│   │       │   └── Post.java                 # Модель поста
│   │       ├── repository/
│   │       │   └── PostRepository.java       # Репозиторий с thread-safe реализацией
│   │       ├── service/
│   │       │   └── PostService.java          # Сервисный слой
│   │       └── MainServlet.java              # Главный сервлет
│   └── webapp/
│       └── WEB-INF/
│           └── web.xml                       # Конфигурация веб-приложения
```

## Особенности реализации

### Thread-Safety
Репозиторий (`PostRepository`) использует `ConcurrentHashMap` для хранения постов и `AtomicLong` для генерации ID, что обеспечивает потокобезопасность при конкурентном доступе.

### Рефакторинг
- HTTP методы и пути вынесены в константы
- Код организован по слоям: Controller → Service → Repository
- Отсутствует дублирование кода
- Используется обработка исключений `NotFoundException`

### API Endpoints

#### Получить все посты
```
GET /api/posts
Response: 200 OK
[
  {"id": 1, "content": "Post content"},
  {"id": 2, "content": "Another post"}
]
```

#### Получить пост по ID
```
GET /api/posts/{id}
Response: 200 OK
{"id": 1, "content": "Post content"}

Response: 404 Not Found (если пост не найден)
```

#### Создать новый пост
```
POST /api/posts
Content-Type: application/json
Body: {"id": 0, "content": "New post content"}

Response: 200 OK
{"id": 1, "content": "New post content"}
```

#### Обновить существующий пост
```
POST /api/posts
Content-Type: application/json
Body: {"id": 1, "content": "Updated content"}

Response: 200 OK
{"id": 1, "content": "Updated content"}

Response: 404 Not Found (если пост с таким ID не существует)
```

#### Удалить пост
```
DELETE /api/posts/{id}
Response: 200 OK

Response: 404 Not Found (если пост не найден)
```

## Сборка и запуск

### Сборка проекта
```bash
mvn clean package
```

### Запуск в Tomcat
1. Скопируйте WAR-файл `target/servlets.war` в каталог `webapps` вашего Tomcat
2. Запустите Tomcat
3. Приложение будет доступно по адресу: `http://localhost:8080/servlets/api/posts`

### Тестирование с помощью curl

Создать пост:
```bash
curl -X POST http://localhost:8080/servlets/api/posts \
  -H "Content-Type: application/json" \
  -d '{"id":0,"content":"My first post"}'
```

Получить все посты:
```bash
curl http://localhost:8080/servlets/api/posts
```

Получить пост по ID:
```bash
curl http://localhost:8080/servlets/api/posts/1
```

Обновить пост:
```bash
curl -X POST http://localhost:8080/servlets/api/posts \
  -H "Content-Type: application/json" \
  -d '{"id":1,"content":"Updated post content"}'
```

Удалить пост:
```bash
curl -X DELETE http://localhost:8080/servlets/api/posts/1
```

## Логика работы метода save()

1. **Создание нового поста (id = 0)**:
   - Генерируется новый ID с помощью `AtomicLong.incrementAndGet()`
   - Пост сохраняется в `ConcurrentHashMap`
   - Возвращается сохранённый пост с присвоенным ID

2. **Обновление существующего поста (id != 0)**:
   - Проверяется существование поста с данным ID
   - Если пост найден, он обновляется
   - Если пост не найден, выбрасывается `NotFoundException` (статус 404)

## Автор

Выполнено в рамках домашнего задания курса Netology «Java-разработчик»
