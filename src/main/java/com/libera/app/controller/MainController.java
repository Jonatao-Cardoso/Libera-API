package com.libera.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.libera.app.utils.FileUtils;

@Controller
public class MainController {

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping({ "/login", "/admin/**", "/cliente/**" })
    public String index() {
        return "forward:/index.html"; // Garante que o Spring carregue index.html corretamente
    }

    @GetMapping("/public/files/download")
    public ResponseEntity<byte[]> downloadFile(@RequestParam("file") String fileName) {
       byte[] file = FileUtils.readFileFromLocation(fileName);
       String extension = fileName.substring(fileName.lastIndexOf("."));
       
        if (file != null) {
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=image" + extension)
                    .body(file);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/public/documents/download")
    public ResponseEntity<byte[]> downloadDocument(@RequestParam("file") String fileName, 
            @RequestParam("documentName") String documentName) {
       byte[] file = FileUtils.readFileFromLocation(fileName);
       String extension = fileName.substring(fileName.lastIndexOf("."));
       
        if (file != null) {
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=" + documentName + extension)
                    .body(file);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
