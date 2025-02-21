package com.libera.app.year;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.utils.Base64Converter;

@Service
public class ExerciseYearMapper {

    public ExerciseYearResponse toResponse(ExerciseYear exerciseYear) {
        return ExerciseYearResponse.builder()
                .year(exerciseYear.getYear())
                .description(exerciseYear.getDescription())
                .status(exerciseYear.getStatus())
                .createdAt(exerciseYear.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .updatedAt(exerciseYear.getDataAtualizacao() != null
                        ? exerciseYear.getDataAtualizacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : exerciseYear.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .id(Base64Converter.numberToBase64(exerciseYear.getId()))
                .build();
    }

}
