package com.libera.app.year;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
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
        if (!repository.existsByDescription(request.getDescription())) {
            ExerciseYear exerciseYear = ExerciseYear.builder()
                    .year(request.getYear())
                    .description(request.getDescription())
                    .status(request.getStatus())
                    .build();

            repository.save(exerciseYear);

            return Base64Converter.numberToBase64(exerciseYear.getId());
        } else {
            throw new OperationNotPermittedException("Já existe um ano com a mesma descrição");
        }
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

    public void updateExerciseYear(String id, ExerciseYearRequest request) {
        ExerciseYear exerciseYear = repository.findById(Base64Converter.base64ToNumber(id))
                .orElseThrow(() -> new EntityNotFoundException("Ano de exercício não encontrado"));

        if (!exerciseYear.getDescription().equals(request.getDescription())) {
            if (!repository.existsByDescription(request.getDescription())) {
                exerciseYear.setStatus(request.getStatus());
                exerciseYear.setDescription(request.getDescription());

                repository.save(exerciseYear);
            } else {
                throw new OperationNotPermittedException("Já existe um ano com a mesma descrição");
            }
        } else {
            exerciseYear.setStatus(request.getStatus());
            exerciseYear.setDescription(request.getDescription());

            repository.save(exerciseYear);
        }
    }
}
