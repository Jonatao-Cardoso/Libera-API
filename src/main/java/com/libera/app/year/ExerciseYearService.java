package com.libera.app.year;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExerciseYearService {

    private final ExerciseYearRepository repository;
    private final ExerciseYearMapper mapper;

    @Transactional
    public String createExerciseYear(ExerciseYearRequest request) {
        ExerciseYear exerciseYear = ExerciseYear.builder()
                .year(request.getYear())
                .description(request.getDescription())
                .status(request.getStatus())
                .build();

        repository.save(exerciseYear);

        return Base64Converter.numberToBase64(exerciseYear.getId());
    }

    public ExerciseYearResponse getExerciseYearById(String id) {
        ExerciseYear exerciseYear = repository.findById(Base64Converter.base64ToNumber(id))
                .orElseThrow(() -> new EntityNotFoundException("Ano de exercício não encontrado"));

        return mapper.toResponse(exerciseYear);
    }

    public List<ExerciseYearResponse> getExerciseYears() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<ExerciseYearResponse> getExerciseYearsByDescription(String description) {
        return repository.findByDescriptionContainingIgnoreCase(description).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public void updateExerciseStatus(String id) {
        ExerciseYear exerciseYear = repository.findById(Base64Converter.base64ToNumber(id))
                .orElseThrow(() -> new EntityNotFoundException("Ano de exercício não encontrado"));

        exerciseYear.setStatus(!exerciseYear.getStatus());

        repository.save(exerciseYear);
    }
}
