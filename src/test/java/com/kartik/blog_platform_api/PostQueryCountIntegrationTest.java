package com.kartik.blog_platform_api;

import com.kartik.blog_platform_api.entity.Category;
import com.kartik.blog_platform_api.entity.Post;
import com.kartik.blog_platform_api.entity.PostStatus;
import com.kartik.blog_platform_api.entity.Tag;
import com.kartik.blog_platform_api.entity.User;
import com.kartik.blog_platform_api.service.PostService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class PostQueryCountIntegrationTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private PostService postService;

    @Test
    void getAllPosts_shouldAvoidNPlusOneQueries() {

        User author = new User(
                "N1N Test Author",
                "n1n-test-author@example.com",
                "password"
        );

        Category category = new Category();
        category.setName("N1N Test Category");

        Tag tag = new Tag();
        tag.setName("n1n-test-tag");

        entityManager.persist(author);
        entityManager.persist(category);
        entityManager.persist(tag);

        for (int i = 1; i <= 3; i++) {

            Post post = new Post(
                    "N1N Test Post " + i,
                    "N1N Test Content " + i
            );

            post.setAuthor(author);
            post.setCategory(category);
            post.setStatus(PostStatus.PUBLISHED);
            post.getTags().add(tag);

            entityManager.persist(post);
        }

        entityManager.flush();
        entityManager.clear();

        SessionFactory sessionFactory =
                entityManagerFactory.unwrap(SessionFactory.class);

        Statistics statistics = sessionFactory.getStatistics();

        statistics.clear();

        var result = postService.getAllPosts(
                PageRequest.of(0, 20),
                "newest"
        );

        long matchingPosts = result.getContent()
                .stream()
                .filter(post -> post.title().startsWith("N1N Test Post"))
                .count();

        long queryCount = statistics.getPrepareStatementCount();

        assertEquals(3, matchingPosts);

        assertTrue(
                queryCount <= 3,
                "Expected at most 3 SQL queries, but got: " + queryCount
        );

        System.out.println("N+1 TEST SQL QUERY COUNT: " + queryCount);
    }
}
