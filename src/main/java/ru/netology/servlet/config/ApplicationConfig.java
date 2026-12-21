package ru.netology.servlet.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.netology.servlet.controller.PostController;
import ru.netology.servlet.repository.PostRepository;
import ru.netology.servlet.service.PostService;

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
