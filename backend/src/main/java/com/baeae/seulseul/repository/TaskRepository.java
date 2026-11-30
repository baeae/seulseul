package com.baeae.seulseul.repository;

import com.baeae.seulseul.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByMemberId(Long memberId);

}
