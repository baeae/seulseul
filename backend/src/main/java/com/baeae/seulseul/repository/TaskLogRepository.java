package com.baeae.seulseul.repository;

import com.baeae.seulseul.entity.TaskLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskLogRepository extends JpaRepository<TaskLog, Long> {

    boolean existsByTaskIdAndDoneDate(Long taskId, LocalDate doneDate);

    Optional<TaskLog> findByIdAndTaskId(Long id, Long taskId);

    Optional<TaskLog> findTopByTaskIdOrderByDoneDateDesc(Long taskId);

    Page<TaskLog> findByTaskId(Long taskId, Pageable pageable);

    // 주기 제안용: 최근 기록 6개 (간격 5개)
    List<TaskLog> findTop6ByTaskIdOrderByDoneDateDesc(Long taskId);

}
