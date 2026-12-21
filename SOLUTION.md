# Решение домашнего задания «2.1. Servlet Containers»

## Выполненные задачи

### ✅ 1. Рефакторинг кода
- **HTTP методы и пути вынесены в константы** (`MainServlet.java`, `PostController.java`)
  - `GET_METHOD`, `POST_METHOD`, `DELETE_METHOD`
  - `API_POSTS_PATH`, `API_POSTS_ID_PATTERN`
  - `APPLICATION_JSON`

- **Код организован по слоям** для разделения ответственности:
  - **Model** (`Post.java`) - модель данных
  - **Repository** (`PostRepository.java`) - работа с данными
  - **Service** (`PostService.java`) - бизнес-логика
  - **Controller** (`PostController.java`) - обработка HTTP запросов
  - **Servlet** (`MainServlet.java`) - маршрутизация запросов

- **Устранено дублирование кода**:
  - Единое место для обработки JSON (Gson)
  - Единая обработка исключений `NotFoundException`
  - Извлечение ID из пути вынесено в отдельный метод

### ✅ 2. Реализация thread-safe репозитория

Репозиторий `PostRepository` реализован с учетом конкурентного доступа:

```java
public class PostRepository {
    private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);
    // ...
}
```

**Используемые механизмы потокобезопасности:**
- `ConcurrentHashMap<Long, Post>` - для хранения постов (thread-safe операции)
- `AtomicLong` - для генерации уникальных ID постов (атомарный инкремент)

**Преимущества:**
- Безопасная работа при множественных одновременных запросах
- Нет блокировок на весь репозиторий (только на уровне отдельных операций)
- Высокая производительность при большом количестве конкурентных запросов

### ✅ 3. Логика метода save()

Метод `save()` работает согласно спецификации:

**Создание нового поста (id = 0):**
```java
if (post.getId() == 0) {
    long newId = idCounter.incrementAndGet();
    post.setId(newId);
    posts.put(newId, post);
    return post;
}
```
- Генерируется новый уникальный ID
- Пост сохраняется в хранилище
- Возвращается пост с присвоенным ID

**Обновление существующего поста (id != 0):**
```java
else {
    long id = post.getId();
    Post existingPost = posts.get(id);
    if (existingPost == null) {
        throw new NotFoundException("Post with id " + id + " not found");
    }
    posts.put(id, post);
    return post;
}
```
- Проверяется существование поста с указанным ID
- Если пост найден - обновляется
- Если пост не найден - выбрасывается исключение (HTTP 404)

## Структура проекта

```
├── pom.xml                                     # Maven конфигурация
├── README.md                                   # Документация
├── .gitignore                                  # Исключения для Git
└── src/
    └── main/
        ├── java/ru/netology/servlet/
        │   ├── MainServlet.java               # Главный сервлет
        │   ├── controller/
        │   │   └── PostController.java        # Контроллер
        │   ├── service/
        │   │   └── PostService.java           # Сервисный слой
        │   ├── repository/
        │   │   └── PostRepository.java        # Thread-safe репозиторий
        │   ├── model/
        │   │   └── Post.java                  # Модель данных
        │   └── exception/
        │       └── NotFoundException.java     # Пользовательское исключение
        └── webapp/
            └── WEB-INF/
                └── web.xml                     # Конфигурация веб-приложения
```

## API Endpoints

| Метод | Путь | Описание | Статус |
|-------|------|----------|--------|
| GET | `/api/posts` | Получить все посты | 200 |
| GET | `/api/posts/{id}` | Получить пост по ID | 200 / 404 |
| POST | `/api/posts` | Создать/обновить пост | 200 / 404 |
| DELETE | `/api/posts/{id}` | Удалить пост | 200 / 404 |

## Сборка и запуск

### Сборка
```bash
mvn clean package
```

Результат: `target/servlets.war` (234 KB)

### Запуск в Tomcat
1. Скопировать `target/servlets.war` в `{TOMCAT_HOME}/webapps/`
2. Запустить Tomcat
3. Приложение доступно по адресу: `http://localhost:8080/servlets/api/posts`

## Примеры использования

### Создать пост
```bash
curl -X POST http://localhost:8080/servlets/api/posts \
  -H "Content-Type: application/json" \
  -d '{"id":0,"content":"Мой первый пост"}'

# Response: {"id":1,"content":"Мой первый пост"}
```

### Получить все посты
```bash
curl http://localhost:8080/servlets/api/posts

# Response: [{"id":1,"content":"Мой первый пост"}]
```

### Получить пост по ID
```bash
curl http://localhost:8080/servlets/api/posts/1

# Response: {"id":1,"content":"Мой первый пост"}
```

### Обновить пост
```bash
curl -X POST http://localhost:8080/servlets/api/posts \
  -H "Content-Type: application/json" \
  -d '{"id":1,"content":"Обновленное содержимое"}'

# Response: {"id":1,"content":"Обновленное содержимое"}
```

### Удалить пост
```bash
curl -X DELETE http://localhost:8080/servlets/api/posts/1

# Response: 200 OK
```

## Технические детали

### Зависимости
- **Java 11** - язык программирования
- **Maven** - система сборки проекта
- **Java Servlet API 4.0.1** - для создания сервлетов
- **Gson 2.8.9** - для работы с JSON

### Особенности реализации
- In-Memory хранилище (данные в памяти JVM)
- Thread-safe операции с помощью `ConcurrentHashMap` и `AtomicLong`
- RESTful API дизайн
- Обработка ошибок с правильными HTTP статусами
- Разделение на слои (MVC pattern)

## Git репозиторий

```bash
# Инициализация
git init

# Добавление файлов
git add .

# Коммит
git commit -m "Initial commit: CRUD servlet application with thread-safe repository"
```

## Следующие шаги

Для публикации на GitHub выполните:
```bash
# Создайте репозиторий на GitHub
# Затем свяжите локальный репозиторий с удаленным
git remote add origin https://github.com/YOUR_USERNAME/servlet-crud.git
git branch -M main
git push -u origin main
```

---

**Автор:** A. Makarov  
**Дата:** 21.12.2026  
**Курс:** Netology - Java-разработчик
