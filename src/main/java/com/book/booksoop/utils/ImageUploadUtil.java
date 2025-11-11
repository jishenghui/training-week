package com.book.booksoop.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 图片上传工具类
 */
public class ImageUploadUtil {
    
    // 图片保存的基础路径
    private static final String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/images/";
    
    /**
     * 上传图片文件
     * @param file 上传的文件
     * @param fileName 文件名（不包含扩展名）
     * @return 保存后的文件相对路径
     * @throws IOException
     */
    public static String uploadImage(MultipartFile file, String fileName) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("文件为空");
        }
        
        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // 生成唯一文件名
        String uniqueFileName = fileName + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
        
        // 创建目标文件路径
        Path basePath = Paths.get(BASE_PATH);
        if (!Files.exists(basePath)) {
            Files.createDirectories(basePath);
        }
        
        Path targetPath = basePath.resolve(uniqueFileName);
        
        // 保存文件
        file.transferTo(targetPath.toFile());
        
        // 返回相对路径，用于访问图片
        return "/images/" + uniqueFileName;
    }
    
    /**
     * 删除图片文件
     * @param imagePath 图片路径
     * @return 是否删除成功
     */
    public static boolean deleteImage(String imagePath) {
        try {
            if (imagePath != null && !imagePath.isEmpty()) {
                // 将相对路径转换为绝对路径
                String absolutePath = BASE_PATH + imagePath.substring(imagePath.lastIndexOf("/") + 1);
                File file = new File(absolutePath);
                return file.delete();
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}