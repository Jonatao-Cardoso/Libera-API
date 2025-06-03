package com.libera.app.saft;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.FileUtils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SaftService {

    private final SaftRepository repository;
    private final SaftFileService saftFileService;

    @Transactional
    public void createSaft(SaftRequest request, User user) {
        var saft = Saft.builder()
                .customerCompany(user.getCustomerCompany())
                .start(request.getStart())
                .end(request.getEnd())
                .build();
        repository.save(saft);

        try {
            String filePath = saftFileService.EscreverXml(request, user);
            saft.setFileKey(filePath);
            saft.setFileName(filePath.split("/")[filePath.split("/").length - 1]);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao escrever o arquivo XML: " + e.getMessage(), e);
        }

        repository.save(saft);
    }

    public List<SaftResponse> getAll(User user) {
        return repository.getAllByCustomerCompanyId(user.getCustomerCompany().getId()).stream()
                .map((saft) -> {
                     return SaftResponse.builder().id(Base64Converter.numberToBase64(saft.getId()))
                                .fileName(saft.getFileName())
                                .fileUrl("")
                                .start(saft.getStart().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                                .end(saft.getEnd().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                                .build();
                })
                .toList();
    }

    public byte[] downloadSaft(User user, String saftId) throws IOException {
        var saft = repository.findById(Base64Converter.base64ToNumber(saftId))
                .orElseThrow(() -> new EntityNotFoundException("SAFT não encontrado"));

        return FileUtils.readFileFromLocation(saft.getFileKey());

    }

}
