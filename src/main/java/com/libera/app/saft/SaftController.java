package com.libera.app.saft;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/saft")
@RequiredArgsConstructor
@Tag(name = "Saft", description = "API para gestão de saft")
public class SaftController {

    private final SaftService service;

    @ResponseStatus(value = HttpStatus.CREATED)
    @PostMapping
    public void createSaft(@RequestBody @Valid SaftRequest request, @AuthenticationPrincipal User user) throws IOException {
        service.createSaft(request, user);
    }

    @GetMapping("/all")
    public ResponseEntity<List<SaftResponse>> getAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getAll(user));
    }

    @GetMapping("/download/{saftId}")
    public ResponseEntity<byte[]> downloadSaft(@AuthenticationPrincipal User user, @PathVariable("saftId") String saftId) throws IOException, B2Exception {
        byte[] saftFile = service.downloadSaft(user, saftId);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=saft.xml")
                .body(saftFile);
    }

}
