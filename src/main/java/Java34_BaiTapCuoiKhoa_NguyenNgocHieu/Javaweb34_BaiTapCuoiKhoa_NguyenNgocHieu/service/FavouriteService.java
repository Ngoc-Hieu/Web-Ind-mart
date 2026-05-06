package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Favourite;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Product;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.FavouriteRepository;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.ProductRepository;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.UserRepository;


@Service
public class FavouriteService {

    private final FavouriteRepository favouriteRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public FavouriteService(FavouriteRepository favouriteRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {
        this.favouriteRepository = favouriteRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    
    @Transactional
    public boolean toggleFavourite(Integer userId, Integer productId) {
        if (favouriteRepository.existsByUserIdAndProductId(userId, productId)) {
        
            favouriteRepository.deleteByUserIdAndProductId(userId, productId);
            return false;
        } else {
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User không tồn tại"));
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

            Favourite fav = new Favourite(user, product, LocalDate.now());
            favouriteRepository.save(fav);
            return true;
        }
    }

 
    public boolean isFavourite(Integer userId, Integer productId) {
        if (userId == null || productId == null)
            return false;
        return favouriteRepository.existsByUserIdAndProductId(userId, productId);
    }

  
    public List<Favourite> getFavouritesByUserId(Integer userId) {
        return favouriteRepository.findByUserId(userId);
    }

    
    public List<Integer> getFavouriteProductIds(Integer userId) {
        if (userId == null)
            return List.of();
        return favouriteRepository.findProductIdsByUserId(userId);
    }

    
    public long countByProductId(Integer productId) {
        return favouriteRepository.countByProductId(productId);
    }
}