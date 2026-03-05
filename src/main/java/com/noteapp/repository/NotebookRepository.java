package com.noteapp.repository;

import com.noteapp.entity.Notebook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotebookRepository extends JpaRepository<Notebook, Long> {

    List<Notebook> findByUserId(Long userId);

    Page<Notebook> findByUserId(Long userId, Pageable pageable);

    @Override
    Notebook getById(Long aLong);
}
