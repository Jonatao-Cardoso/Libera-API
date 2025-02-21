package com.libera.app.year;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseYearRepository extends JpaRepository<ExerciseYear, Long> {

    List<ExerciseYear> findByDescriptionContainingIgnoreCase(String description);

}
