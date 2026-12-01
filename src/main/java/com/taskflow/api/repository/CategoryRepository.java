package com.taskflow.api.repository;

import com.taskflow.api.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Método de consulta derivado solicitado en el reto del taller
    boolean existsByNameIgnoreCase(String name);
}
