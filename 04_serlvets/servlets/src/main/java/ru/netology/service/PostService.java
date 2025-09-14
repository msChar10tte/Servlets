package ru.netology.service;

import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;
import ru.netology.repository.PostRepository;

import java.util.List;

public class PostService {
    private final PostRepository repository;

    public PostService(PostRepository repository) {
        this.repository = repository;
    }

    public List<Post> all() {
        return repository.all();
    }

    public Post getById(long id) {
        // В случае, если пост не найден, выбрасываем NotFoundException
        return repository.getById(id).orElseThrow(NotFoundException::new);
    }

    public Post save(Post post) {
        return repository.save(post);
    }

    public void removeById(long id) {
        // Проверяем существование перед удалением, чтобы выбрасывать NotFoundException
        if (repository.getById(id).isEmpty()) {
            throw new NotFoundException("Post with ID " + id + " not found for deletion.");
        }
        repository.removeById(id);
    }
}