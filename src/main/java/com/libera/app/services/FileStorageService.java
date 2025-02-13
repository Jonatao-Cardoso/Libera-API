package com.libera.app.services;

import static java.io.File.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.libera.app.user.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileStorageService {

	@Value("${application.file.upload.output-path}")
	private String fileUploadPath;

	public String saveFile(MultipartFile sourceFile, User user) {
		final String fileUploadSubPath = "users" + separator + user.getId();
		return uploadFile(sourceFile, fileUploadSubPath);
	}

	/*public String salvarDocumentoLancamento(MultipartFile sourceFile, Long idLancamento, User user) {
		final String fileUploadSubPath = "emp_" +user.getEmpresa().getId() + separator + "lancamentos" + separator + idLancamento;
		return uploadFile(sourceFile, fileUploadSubPath);
	}*/


	public String salvarIdentidadeVisualEmpresa (MultipartFile sourceFile, Long idEmpresa) {
		final String fileUploadSubPath = "emp_" + idEmpresa + separator + "logotipo";
		return uploadFile(sourceFile, fileUploadSubPath);
	}

	private String uploadFile(MultipartFile sourceFile, String fileUploadSubPath) {
		final String finalUploadPath = fileUploadPath + separator + fileUploadSubPath;
		File targetFolder = new File(finalUploadPath);

		if (!targetFolder.exists()) {
			boolean folderCreated = targetFolder.mkdirs();

			if (!folderCreated) {
				log.warn("Falha ao criar o directorio principal");
				return null;
			}
		}

		final String fileExtension = getFileExtension(sourceFile.getOriginalFilename());
		String targetFilePath = finalUploadPath + separator + System.currentTimeMillis() + "." + fileExtension;
		Path targetPath = Paths.get(targetFilePath);

		try {
			Files.write(targetPath, sourceFile.getBytes());
			log.info("Arquivo salvo no local pretendido");

			return targetFilePath;
		} catch (IOException e) {
			log.error("Arquivo não foi salvo", e);
		}
		return null;
	}

	public byte[] downloadFile(String fileLocation) throws IOException {

		String absolutePath = Paths.get("").toAbsolutePath().toString(); // Obtém o diretório base da aplicação
		Path fullPath = Paths.get(absolutePath, fileLocation).normalize();

		// Obtém o recurso do arquivo
		Resource resource = new UrlResource(fullPath.toUri());

		return resource.getContentAsByteArray();
	}

	private String getFileExtension(String fileName) {
		if (fileName == null || fileName.isEmpty()) {
			return "";
		}

		int lastDotIndex = fileName.lastIndexOf(".");

		if (lastDotIndex == -1) {
			return "";
		}

		return fileName.substring(lastDotIndex + 1).toLowerCase();
	}

}
