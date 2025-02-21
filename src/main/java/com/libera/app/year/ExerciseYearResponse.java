package com.libera.app.year;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExerciseYearResponse {
    private String id;
    private int year;
    private String description;
    private Boolean status;
    private String createdAt;
    private String updatedAt;
}
