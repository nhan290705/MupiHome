package com.homestay.service;

import java.util.*;

import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.io.*;

public interface MediaService {
    Object list(int page, int n);

    Map<String, Object> get(long id);

    Map<String, Object> upload(MultipartFile file);

    Object multiple(List<MultipartFile> files);

    Object remove(long id);

    org.springframework.http.ResponseEntity<?> image(String relative);
}
