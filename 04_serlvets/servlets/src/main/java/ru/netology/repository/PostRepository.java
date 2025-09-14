package ru.netology.repository;

import ru.netology.model.Post;
import ru.netology.exception.NotFoundException; // Добавляем импорт NotFoundException

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class PostRepository {
    // Используем ConcurrentHashMap для потокобезопасного хранения постов
    // Key: id поста, Value: сам пост
    private final Map<Long, Post> posts = new ConcurrentHashMap<>();
    // Используем AtomicLong для потокобезопасного генерации ID
    private final AtomicLong postIdCounter = new AtomicLong(0);

    public List<Post> all() {
        // Возвращаем копию значений, чтобы избежать модификации списка извне
        return List.copyOf(posts.values());
    }

    public Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }

    public Post save(Post post) {
        if (post.getId() == 0) {
            // Это новый пост, генерируем новый ID
            final long newId = postIdCounter.incrementAndGet();
            post.setId(newId);
            posts.put(newId, post);
        } else {
            // Это существующий пост, обновляем его
            // Проверяем, существует ли пост с таким ID
            if (!posts.containsKey(post.getId())) {
                // Если поста не существует, можно либо выбросить исключение, либо создать новый.
                // В рамках данного задания выбрасываем исключение, так как это "обновление".
                throw new NotFoundException("Post with ID " + post.getId() + " not found for update.");
            }
            posts.put(post.getId(), post); // Обновляем пост
        }
        return post;
    }

    public void removeById(long id) {
        // Удаляем пост. Если поста не было, ConcurrentHashMap просто ничего не сделает.
        // Можно добавить проверку на существование и выброс исключения, если нужно
        // уведомить клиента, что пост не найден.
        posts.remove(id);
    }
}