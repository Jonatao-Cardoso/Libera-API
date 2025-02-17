package com.libera.app.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.backblaze.b2.client.B2StorageClient;
import com.backblaze.b2.client.contentSources.B2ByteArrayContentSource;
import com.backblaze.b2.client.exceptions.B2Exception;
import com.backblaze.b2.client.structures.B2FileVersion;
import com.backblaze.b2.client.structures.B2GetUploadUrlRequest;
import com.backblaze.b2.client.structures.B2UploadFileRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class B2Service {

    private final B2StorageClient b2Client;

    @Value("${b2.bucket-id}")
    private String bucketId;
    @Value("${b2.bucket-name}")
    private String bucketName;
    @Value("${b2.application-key-id}")
    private String applicationKeyId;
    @Value("${b2.application-key}")
    private String applicationKey;

    public byte[] downloadFile(String fileKey) throws IOException, B2Exception {
        B2FileVersion fileVersion = b2Client.getFileInfoByName(bucketName, fileKey);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        b2Client.downloadById(fileVersion.getFileId(), (inputStream, length) -> {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = ((java.io.InputStream) inputStream).read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        });

        return outputStream.toByteArray();
    }

    public void uploadFile(String fileKey, byte[] fileContent, String contentType) throws B2Exception, IOException {
        B2UploadFileRequest request = B2UploadFileRequest
                .builder(bucketId, fileKey, contentType, B2ByteArrayContentSource.builder(fileContent).build())
                .build();
        b2Client.uploadSmallFile(request);
    }

    public URL generatePresignedUrl(String fileKey) throws B2Exception, MalformedURLException {
        var auth = b2Client.getAccountAuthorization();
        return new URL(auth.getDownloadUrl() + "/file/" + bucketName + "/" + fileKey);
    }

    public URL generateUploadPresignedUrl(String fileKey) throws B2Exception, MalformedURLException {
        B2GetUploadUrlRequest uploadUrlRequest = B2GetUploadUrlRequest.builder(bucketId).build();
        var uploadUrlResponse = b2Client.getUploadUrl(uploadUrlRequest);
        return new URL(uploadUrlResponse.getUploadUrl());
    }

    public void deleteFile(String fileKey) throws B2Exception {
        B2FileVersion fileVersion = b2Client.getFileInfoByName(bucketName, fileKey);
        b2Client.deleteFileVersion(fileVersion);
    }

    public void createDirectory(String directoryKey) throws B2Exception, IOException {
        if (!directoryKey.endsWith("/")) {
            directoryKey += "/";
        }
        uploadFile(directoryKey, new byte[0], "application/x-directory");
    }

    public List<String> listFilesInDirectory(String directoryKey) throws B2Exception {
        if (!directoryKey.endsWith("/")) {
            directoryKey += "/";
        }

        return StreamSupport.stream(b2Client.fileNames(bucketId).spliterator(), false)
                .map(B2FileVersion::getFileName)
                .collect(Collectors.toList());
    }

    public boolean fileExists(String fileKey) {
        try {
            b2Client.getFileInfoByName(bucketName, fileKey);
            return true;
        } catch (B2Exception e) {
            return false;
        }
    }

    public boolean directoryExists(String directoryKey) {
        if (!directoryKey.endsWith("/")) {
            directoryKey += "/";
        }
        try {
            return !listFilesInDirectory(directoryKey).isEmpty();
        } catch (B2Exception e) {
            return false;
        }
    }
}
