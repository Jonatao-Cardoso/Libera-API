package com.libera.app.year;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/years")
@RequiredArgsConstructor
@Tag(name = "Ano de Exercício", description = "API para gerir os anos de exercicio")
public class ExerciseYearController {

    private final ExerciseYearService service;

    @PostMapping
    public ResponseEntity<String> createExerciseYear(@RequestBody @Valid ExerciseYearRequest request) {
        return ResponseEntity.ok(service.createExerciseYear(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExerciseYearResponse> getExerciseYearById(@PathVariable("id") String id) {
        return ResponseEntity.ok(service.getExerciseYearById(id));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateExerciseYear(@PathVariable("id") String id, @RequestBody @Valid ExerciseYearRequest request) {
        service.updateExerciseYear(id, request);
    }

    @GetMapping
    public ResponseEntity<List<ExerciseYearResponse>> getExerciseYears() {
        return ResponseEntity.ok(service.getExerciseYears());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ExerciseYearResponse>> getExerciseYearsByDescription(
            @RequestParam("description") String description) {
        return ResponseEntity.ok(service.getExerciseYearsByDescription(description));
    }

}
