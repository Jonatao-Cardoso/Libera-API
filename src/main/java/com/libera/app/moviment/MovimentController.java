package com.libera.app.moviment;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/libera/moviments")
public class MovimentController {

    private final MovimentService movimentService;

    @GetMapping
    public ResponseEntity<List<MovimentResponse>> allMovimentsByCompany(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(movimentService.allMovimentsByCompany(user));
    }

}
