package com.myBlog.Util;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;

@Component
@Slf4j
public class ImageUtil {
    public static boolean isValidImage(MultipartFile file) {
        if(file.isEmpty()){
            return false;
        }
        String contentType = file.getContentType();
        if(contentType == null){
            return false;
        }
        return contentType.equals("image/jpeg") || contentType.equals("image/png") || contentType.equals("image/gif")
                || contentType.equals("image/jpg") || contentType.equals("image/bmp") || contentType.equals("image/webp");
    }
    
    @Scheduled(fixedRate = 3600000) // 每小时执行一次（3600000毫秒）
    public void cleanupAvatarFiles() {
        try {
            log.info("开始执行头像文件清理任务: {}", 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            // 获取上传目录下的头像目录
            String projectDir = System.getProperty("user.dir");
            String avatarDirPath = projectDir + File.separator + "uploads" + File.separator + "avatar";
            File avatarDir = new File(avatarDirPath);
            
            // 检查目录是否存在
            if (!avatarDir.exists() || !avatarDir.isDirectory()) {
                log.warn("上传目录下的头像目录不存在: {}", avatarDirPath);
                return;
            }
            // 获取目录中的所有文件
            File[] files = avatarDir.listFiles();
            if (files == null || files.length <= 1) {
                log.info("上传目录下头像文件少于等于1个，无需清理");
                return;
            }
            // 按修改时间排序，找到最新的文件
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));
            // 保留最新的文件，删除其他文件
            int deletedCount = 0;
            for (int i = 0; i < files.length - 1; i++) {
                File file = files[i];
                if (file.isFile()) {
                    if (file.delete()) {
                        deletedCount++;
                        log.info("已删除上传目录下的头像文件: {}", file.getName());
                    } else {
                        log.warn("删除上传目录下的头像文件失败: {}", file.getName());
                    }
                }
            }
            log.info("上传目录下头像文件清理任务完成，共删除 {} 个文件，保留最新文件: {}", 
                deletedCount, files[files.length - 1].getName());
        } catch (Exception e) {
            log.error("上传目录下头像文件清理任务执行失败", e);
        }
    }
}