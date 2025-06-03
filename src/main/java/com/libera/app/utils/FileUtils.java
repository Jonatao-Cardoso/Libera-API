package com.libera.app.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FileUtils {

	public static byte[] readFileFromLocation(String fileUrl) {
		if(StringUtils.isBlank(fileUrl)) {
			return null;
		}
		
		try {
			Path filePath = new File(fileUrl).toPath();
			return Files.readAllBytes(filePath);
		}
		catch(IOException e) {
			log.warn("Nenhum arquivo encontrado no caminho especificado {}", fileUrl);
		}
		return null;
	}

	 public static void deleteFolderContents(Path folderPath) throws IOException {
        if (!Files.exists(folderPath) || !Files.isDirectory(folderPath)) {
            throw new IllegalArgumentException("O caminho especificado não é uma pasta válida.");
        }

        // Percorrer e deletar todos os arquivos e subpastas
        Files.walkFileTree(folderPath, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file); // Deleta o arquivo
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                if (!dir.equals(folderPath)) { // Evita deletar a pasta principal
                    Files.delete(dir); // Deleta o diretório após os arquivos internos
                }
                return FileVisitResult.CONTINUE;
            }
        });

        // Deleta a pasta principal
        Files.deleteIfExists(folderPath);
    }

}