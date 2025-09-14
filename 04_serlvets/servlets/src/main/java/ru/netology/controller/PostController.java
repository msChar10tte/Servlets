package ru.netology.controller;

import com.google.gson.Gson;
import ru.netology.model.Post;
import ru.netology.service.PostService;
import ru.netology.exception.NotFoundException; // Добавляем импорт

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Reader;

public class PostController {
    public static final String APPLICATION_JSON = "application/json";
    private final PostService service;
    private final Gson gson = new Gson(); // Выносим создание Gson в поле

    public PostController(PostService service) {
        this.service = service;
    }

    // Вспомогательный метод для отправки JSON-ответа
    private void writeResponse(Object data, HttpServletResponse response) throws IOException {
        response.setContentType(APPLICATION_JSON);
        response.getWriter().print(gson.toJson(data));
    }

    public void all(HttpServletResponse response) throws IOException {
        final var data = service.all();
        writeResponse(data, response);
    }

    public void getById(long id, HttpServletResponse response) throws IOException {
        try {
            final var data = service.getById(id);
            writeResponse(data, response);
        } catch (NotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND); // 404
            // Optionally, send an error message
            writeResponse(e.getMessage(), response);
        }
    }

    public void save(Reader body, HttpServletResponse response) throws IOException {
        final var post = gson.fromJson(body, Post.class);
        try {
            final var data = service.save(post);
            writeResponse(data, response);
        } catch (NotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND); // 404, если пытались обновить несуществующий пост
            writeResponse(e.getMessage(), response);
        }
    }

    public void removeById(long id, HttpServletResponse response) throws IOException {
        try {
            service.removeById(id);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204 No Content - успешно удалено
        } catch (NotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND); // 404
            writeResponse(e.getMessage(), response);
        }
    }
}