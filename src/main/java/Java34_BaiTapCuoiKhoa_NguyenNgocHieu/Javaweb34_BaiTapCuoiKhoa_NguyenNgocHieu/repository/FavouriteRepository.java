package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Favourite;

public interface FavouriteRepository extends JpaRepository<Favourite, Integer> {

    
    boolean existsByUserIdAndProductId(Integer userId, Integer productId);

    
    Optional<Favourite> findByUserIdAndProductId(Integer userId, Integer productId);

   
    @Query("SELECT f FROM Favourite f JOIN FETCH f.product WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<Favourite> findByUserId(@Param("userId") Integer userId);

   
    long countByProductId(Integer productId);

    /** Xóa theo user và product */
    void deleteByUserIdAndProductId(Integer userId, Integer productId);

    
    @Query("SELECT f.product.id FROM Favourite f WHERE f.user.id = :userId")
    List<Integer> findProductIdsByUserId(@Param("userId") Integer userId);
}