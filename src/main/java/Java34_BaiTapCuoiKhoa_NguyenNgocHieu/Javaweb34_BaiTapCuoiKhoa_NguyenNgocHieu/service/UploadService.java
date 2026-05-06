package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.J34Constant;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class UploadService implements J34Constant {

    public String saveAvatar(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty() || file.getOriginalFilename() == null) {
            return null;
        }

        // Tạo thư mục nếu chưa tồn tại
        String uploadDir = FOLDER_PATH + "Account/Avatar/";
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String finalFileName = originalFilename;
        Path path = Paths.get(uploadDir + finalFileName);

        
        int counter = 1;
        while (Files.exists(path)) {
            String nameWithoutExt = originalFilename.substring(0, originalFilename.lastIndexOf("."));
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            finalFileName = nameWithoutExt + "-" + counter + extension;
            path = Paths.get(uploadDir + finalFileName);
            counter++;
        }

        
        Files.write(path, file.getBytes());

       
        return "Account/Avatar/" + finalFileName;
    }

    // Phương thức chung nếu sau này cần dùng cho các file khác
    public String saveFile(MultipartFile file, String subFolder) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String uploadDir = FOLDER_PATH + subFolder + "/";
        new File(uploadDir).mkdirs();

        String originalFilename = file.getOriginalFilename();
        String finalFileName = originalFilename;
        Path path = Paths.get(uploadDir + finalFileName);

        int counter = 1;
        while (Files.exists(path)) {
            String nameWithoutExt = originalFilename.substring(0, originalFilename.lastIndexOf("."));
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            finalFileName = nameWithoutExt + "-" + counter + extension;
            path = Paths.get(uploadDir + finalFileName);
            counter++;
        }

        Files.write(path, file.getBytes());
        return subFolder + "/" + finalFileName;
    }
}