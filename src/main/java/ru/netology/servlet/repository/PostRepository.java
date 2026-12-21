package ru.netology.servlet.repository;

import org.springframework.stereotype.Repository;
import ru.netology.servlet.exception.NotFoundException;
import ru.netology.servlet.model.Post;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PostRepository {
    private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    public List<Post> all() {
        return new ArrayList<>(posts.values());
    }

    public Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }

    public Post save(Post post) {
        if (post.getId() == 0) {
            // Create new post
            long newId = idCounter.incrementAndGet();
            post.setId(newId);
            posts.put(newId, post);
            return post;
        } else {
            // Update existing post
            long id = post.getId();
            Post existingPost = posts.get(id);
            if (existingPost == null) {
                throw new NotFoundException("Post with id " + id + " not found");
            }
            posts.put(id, post);
            return post;
        }
    }

    public void removeById(long id) {
        Post removedPost = posts.remove(id);
        if (removedPost == null) {
            throw new NotFoundException("Post with id " + id + " not found");
        }
    }
}
