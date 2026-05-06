package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.ProductImage;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.ProductImageRepository;



@Service
public class ProductImageService {

   
    private ProductImageRepository pir;

    public ProductImageService(ProductImageRepository pir) {
        this.pir = pir;
    }

    public List<ProductImage> findAllByProductId(Integer productId) {
        return pir.findAllByProductId(productId);
    }
}
