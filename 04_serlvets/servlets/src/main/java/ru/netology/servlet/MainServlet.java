package ru.netology.servlet;

import ru.netology.controller.PostController;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class MainServlet extends HttpServlet {
    private PostController controller;

    @Override
    public void init() {
        final var repository = new PostRepository();
        final var service = new PostService(repository);
        controller = new PostController(service);
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException { // Добавили throws IOException
        try {
            final var path = req.getRequestURI();
            final var method = req.getMethod();

            // Регулярное выражение для извлечения ID
            final var idPattern = "/api/posts/(\\d+)";

            if (method.equals("GET") && path.equals("/api/posts")) {
                controller.all(resp);
                return;
            }
            if (method.equals("GET") && path.matches(idPattern)) {
                final var id = Long.parseLong(path.replaceFirst(idPattern, "$1")); // Извлекаем ID с помощью regex
                controller.getById(id, resp);
                return;
            }
            if (method.equals("POST") && path.equals("/api/posts")) {
                controller.save(req.getReader(), resp);
                return;
            }
            if (method.equals("DELETE") && path.matches(idPattern)) {
                final var id = Long.parseLong(path.replaceFirst(idPattern, "$1")); // Извлекаем ID с помощью regex
                controller.removeById(id, resp);
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace(); // Для отладки, в продакшене лучше использовать логгер
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            // Опционально: можно отправить сообщение об ошибке клиенту
            resp.getWriter().print("An unexpected error occurred: " + e.getMessage());
        }
    }
}