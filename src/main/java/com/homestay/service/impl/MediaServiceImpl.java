package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.homestay.util.ServiceSupport.*;

import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.io.*;
import javax.imageio.ImageIO;

@Service
public class MediaServiceImpl implements MediaService {
    private final AuditLogRepository auditLogRepository;
    private final MediaRepository mediaRepository;
    private final Path root;

    public MediaServiceImpl(AuditLogRepository auditLogRepository,
            MediaRepository mediaRepository,
            @org.springframework.beans.factory.annotation.Value("${mupi.upload-dir:uploads}") String dir){
        this.auditLogRepository = auditLogRepository;
        this.mediaRepository = mediaRepository;
        root=Path.of(dir).toAbsolutePath().normalize();
    }

    @Override
    public Object list(int page,int n){
        return page(mediaRepository.list(size(n), offset(page,n)),page,n,mediaRepository.countActive());
    }

    @Override
    public Map<String, Object> get(long id){return mediaRepository.findActive(id);}
    @Transactional

    @Override
    public Map<String, Object> upload(MultipartFile file){
        if(file.isEmpty()||file.getSize()>5242880)throw bad("Ảnh tối đa 5 MB");
        try(var in=ImageIO.createImageInputStream(file.getInputStream())){
            var reader=ImageIO.getImageReaders(in);
            if(!reader.hasNext())throw bad("Ảnh không hợp lệ");
            var r=reader.next();
            try{
                String ext=r.getFormatName().toLowerCase(Locale.ROOT);
                if(!Set.of("jpeg","png").contains(ext))throw bad("Chỉ dùng JPEG/PNG");
                r.setInput(in);
                if((long)r.getWidth(0)*r.getHeight(0)>16000000)throw bad("Ảnh quá lớn");
                String fileName=UUID.randomUUID()+"."+ext;
                Path folder=root.resolve("media");
                Files.createDirectories(folder);
                Path path=folder.resolve(fileName);
                try(var out=Files.newOutputStream(path,StandardOpenOption.CREATE_NEW)){
                    if(!ImageIO.write(r.read(0),ext,out))throw bad("Ảnh lỗi");
                }
                return mediaRepository.create("/uploads/media/"+fileName);
            }finally{r.dispose();}
        }catch(IOException e){throw bad("Không đọc hoặc lưu được ảnh");}
    }
    @Transactional

    @Override
    public Object multiple(List<MultipartFile> files){
        if(files.isEmpty()||files.size()>10)throw bad("Chọn từ 1 đến 10 ảnh");
        return files.stream().map(this::upload).toList();
    }
    @Transactional

    @Override
    public Object remove(long id){
        String url=(String)mediaRepository.lockForDeletion(id).get("imageUrl");
        if(mediaRepository.countReferences(url)>0)throw conflict("Ảnh đang được sử dụng");
        mediaRepository.softDelete(id);
        auditLogRepository.audit("UNPUBLISH", "media", id, url);
        return Map.of("deleted",id);
    }

    @Override
    public org.springframework.http.ResponseEntity<?> image(String relative){
        if(!relative.matches("[a-zA-Z0-9_./-]+[.](?i:jpeg|jpg|png|webp)")||relative.contains(".."))throw missing();
        Path file=root.resolve(relative).normalize();
        if(!file.startsWith(root)||!Files.isRegularFile(file))throw missing();
        try{if(!file.toRealPath().startsWith(root.toRealPath()))throw missing();}
        catch(IOException error){throw missing();}
        if(relative.startsWith("media/")&&mediaRepository.countByUrl("/uploads/"+relative)==0)throw missing();
        String ext=relative.substring(relative.lastIndexOf('.')+1).toLowerCase(Locale.ROOT);
        return org.springframework.http.ResponseEntity.ok().header("Content-Type","image/"+(ext.equals("jpg")?"jpeg":ext))
                .body(new org.springframework.core.io.FileSystemResource(file));
    }
}
