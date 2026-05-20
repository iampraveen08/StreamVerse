package com.enveu.streamverse.repository;

import com.enveu.streamverse.entity.ContentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ContentRepository extends JpaRepository<ContentEntity, String> {

    @Query("select c from ContentEntity c where " +
            "(:search is null or lower(c.title) like lower(concat('%', :search, '%')) " +
            "or lower(c.description) like lower(concat('%', :search, '%')) " +
            "or lower(c.tags) like lower(concat('%', :search, '%'))) " +
            "and (:category is null or lower(c.category) = lower(:category)) " +
            "and (:status is null or lower(c.status) = lower(:status)) " +
            "and (:type is null or lower(c.type) = lower(:type))")
    Page<ContentEntity> search(
            @Param("search") String search,
            @Param("category") String category,
            @Param("status") String status,
            @Param("type") String type,
            Pageable pageable);
}
