package com.book.booksoop.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/static/images")
@CrossOrigin(origins = "*") // 允许跨域请求
public class ImageController {
    
    private static final Logger logger = LoggerFactory.getLogger(ImageController.class);
    
    // 获取项目根目录
    private final Path rootLocation = Paths.get(System.getProperty("user.dir"));
    
    /**
     * 提供图片资源访问接口 - 处理 /static/images/filename 格式
     * @param filename 文件名
     * @return 图片资源
     */
    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> serveImage(@PathVariable String filename) {
        logger.info("接收到图片请求: {}", filename);
        
        try {
            // 构建文件路径: src/main/resources/static/images/
            Path file = rootLocation.resolve("src/main/resources/static/images").resolve(filename);
            Resource resource = new UrlResource(file.toUri());
            
            if (resource.exists() || resource.isReadable()) {
                logger.info("找到图片文件: {}", file.toString());
                String contentType = getContentType(filename);
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(resource);
            } else {
                logger.warn("图片文件不存在或不可读: {}", file.toString());
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            logger.error("无法读取图片文件: {}", filename, e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 提供图片资源访问接口 - 处理 /static/images/images/filename 格式
     * @param subPath 子路径
     * @param filename 文件名
     * @return 图片资源
     */
    @GetMapping("/{subPath}/{filename:.+}")
    public ResponseEntity<Resource> serveImageWithSubPath(
            @PathVariable String subPath,
            @PathVariable String filename) {
        logger.info("接收到带子路径的图片请求: {}/{}", subPath, filename);
        
        // 检查子路径是否为"images"
        if (!"images".equals(subPath)) {
            logger.warn("不支持的子路径: {}", subPath);
            return ResponseEntity.notFound().build();
        }
        
        try {
            // 构建文件路径: src/main/resources/static/images/
            Path file = rootLocation.resolve("src/main/resources/static/images").resolve(filename);
            Resource resource = new UrlResource(file.toUri());
            
            if (resource.exists() || resource.isReadable()) {
                logger.info("找到图片文件: {}", file.toString());
                String contentType = getContentType(filename);
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(resource);
            } else {
                logger.warn("图片文件不存在或不可读: {}", file.toString());
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            logger.error("无法读取图片文件: {}/{}", subPath, filename, e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 根据文件扩展名确定Content-Type
     */
    private String getContentType(String filename) {
        String lowerFilename = filename.toLowerCase();
        if (lowerFilename.endsWith(".png")) {
            return "image/png";
        } else if (lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerFilename.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerFilename.endsWith(".webp")) {
            return "image/webp";
        } else {
            return "image/*";
        }
    }
}