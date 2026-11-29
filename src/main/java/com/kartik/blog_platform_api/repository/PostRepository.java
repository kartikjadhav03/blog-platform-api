package com.kartik.blog_platform_api.repository;

import com.kartik.blog_platform_api.entity.Post;
import com.kartik.blog_platform_api.entity.PostStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {


      @EntityGraph(attributePaths = {"author", "category"})
      List<Post> findByTitleContainingIgnoreCaseAndStatus(
              String title,
              PostStatus status
      );

      @EntityGraph(attributePaths = {"author", "category"})
      Page<Post> findByStatus(
              PostStatus status,
              Pageable pageable
      );



      @EntityGraph(attributePaths = {"author", "category"})
      Optional<Post> findByIdAndStatus(
              Long id,
              PostStatus status
      );

      @EntityGraph(attributePaths = {"author", "category"})
      @Query("""
        SELECT DISTINCT p FROM Post p
        LEFT JOIN p.tags t
        WHERE p.status = :status
          AND (:title IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:categoryId IS NULL OR p.category.id = :categoryId)
          AND (:tagId IS NULL OR t.id = :tagId)
        """)
      Page<Post> searchAndFilterPosts(
              @Param("title") String title,
              @Param("categoryId") Long categoryId,
              @Param("tagId") Long tagId,
              @Param("status") PostStatus status,
              Pageable pageable
      );
}
