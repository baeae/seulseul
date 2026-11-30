package com.baeae.seulseul.repository;

import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.entity.TaskType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByMemberId(Long memberId);

    @Query("SELECT t FROM Task t LEFT JOIN t.category c " +
            "WHERE t.member.id = :memberId " +
            "AND (:keyword IS NULL OR t.title LIKE CONCAT('%', :keyword, '%')) " +
            "AND (:type IS NULL OR t.type = :type) " +
            "AND (:categoryId IS NULL OR c.id = :categoryId)")
    Page<Task> search(@Param("memberId") Long memberId,
                      @Param("keyword") String keyword,
                      @Param("type") TaskType type,
                      @Param("categoryId") Long categoryId,
                      Pageable pageable);

    Page<Task> findByMemberIdAndCompletedAtIsNotNull(Long memberId, Pageable pageable);

}
