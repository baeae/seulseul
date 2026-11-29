package com.baeae.seulseul.repository;

import com.baeae.seulseul.entity.TaskLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskLogRepository extends JpaRepository<TaskLog, Long> {

}
