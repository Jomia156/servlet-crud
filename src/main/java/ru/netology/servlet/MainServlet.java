package ru.netology.servlet;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.netology.servlet.config.ApplicationConfig;
import ru.netology.servlet.controller.PostController;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class MainServlet extends HttpServlet {
    private static final String GET_METHOD = "GET";
    private static final String POST_METHOD = "POST";
    private static final String DELETE_METHOD = "DELETE";
    private static final String API_POSTS_PATH = "/api/posts";
    private static final String API_POSTS_ID_PATTERN = "/api/posts/\\d+";
    
    private PostController controller;

    @Override
    public void init() {
        final var context = new AnnotationConfigApplicationContext(ApplicationConfig.class);
        controller = context.getBean(PostController.class);
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            final var path = req.getRequestURI();
            final var method = req.getMethod();

            // GET /api/posts
            if (method.equals(GET_METHOD) && path.equals(API_POSTS_PATH)) {
                controller.all(resp);
                return;
            }

            // GET /api/posts/{id}
            if (method.equals(GET_METHOD) && path.matches(API_POSTS_ID_PATTERN)) {
                final var id = extractIdFromPath(path);
                controller.getById(id, resp);
                return;
            }

            // POST /api/posts
            if (method.equals(POST_METHOD) && path.equals(API_POSTS_PATH)) {
                controller.save(req.getReader(), resp);
                return;
            }

            // DELETE /api/posts/{id}
            if (method.equals(DELETE_METHOD) && path.matches(API_POSTS_ID_PATTERN)) {
                final var id = extractIdFromPath(path);
                controller.removeById(id, resp);
                return;
            }

            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private long extractIdFromPath(String path) {
        return Long.parseLong(path.substring(path.lastIndexOf("/") + 1));
    }
}
