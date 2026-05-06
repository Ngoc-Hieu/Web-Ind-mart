package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.configurer;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.J34Constant;

@Configuration
public class MVCConfigurer implements WebMvcConfigurer, J34Constant {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        registry.addResourceHandler("/UploadFiles/**")
                .addResourceLocations("file:///E:/Backend/Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu/UploadFiles/")
                .setCachePeriod(0); // tắt cache để test

        // Nếu bạn dùng FOLDER_PATH thì giữ nguyên nhưng thêm setCachePeriod(0)
    }
}