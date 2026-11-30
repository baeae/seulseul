package com.baeae.seulseul.repository;

import com.baeae.seulseul.entity.TaskLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface TaskLogRepository extends JpaRepository<TaskLog, Long> {

    boolean existsByTaskIdAndDoneDate(Long taskId, LocalDate doneDate);

}
