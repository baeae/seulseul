package com.baeae.seulseul.repository;

import com.baeae.seulseul.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

}
