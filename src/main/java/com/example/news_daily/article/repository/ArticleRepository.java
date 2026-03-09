package com.example.news_daily.article.repository;

import com.example.news_daily.article.entity.Article;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    boolean existsBySourceUrl(String sourceUrl);
    Optional<Article> findBySourceUrl(String sourceUrl);
    Optional<Article> findFirstBySourceUrlEndingWithOrderByCreatedAtDesc(String suffix);
    List<Article> findBySourceUrlEndingWithOrderByCreatedAtDesc(String suffix);
    List<Article> findByPublishedTrueAndSourceUrlContainingOrderByCreatedAtDesc(String sourceToken, Pageable pageable);

    List<Article> findByPublishedTrue();

    List<Article> findByPublishedTrueOrderByCreatedAtDesc();

    Optional<Article> findByIdAndPublishedTrue(Long id);

    @Query("""
            select a from Article a
            left join a.author au
            where a.published = true and (
                lower(a.title) like lower(concat('%', :keyword, '%'))
                or lower(coalesce(a.topic, '')) like lower(concat('%', :keyword, '%'))
                or lower(a.content) like lower(concat('%', :keyword, '%'))
                or lower(coalesce(au.fullName, '')) like lower(concat('%', :keyword, '%'))
            )
            order by a.createdAt desc
            """)
    List<Article> searchPublishedByKeyword(@Param("keyword") String keyword);
}

