package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Product;

public interface ProductRepository extends JpaRepository<Product, Integer>,
        JpaSpecificationExecutor<Product> {

    Boolean existsByName(String name);

    Optional<Product> findById(Integer id);
    Page<Product> findByStatusTrue(Pageable pageable);

    Page<Product> findByNameContainingIgnoreCaseAndStatusTrue(String keyword, Pageable pageable);


    Page<Product> findByCategoryIdAndStatusTrue(Integer categoryId, Pageable pageable);

    Page<Product> findByCategoryIdAndNameContainingIgnoreCaseAndStatusTrue(
            Integer categoryId, String keyword, Pageable pageable);

    List<Product> findAllByCategoryId(Integer categoryId);

    @Query("SELECT p FROM Product p WHERE p.status = true")
    List<Product> findAllActive();

    List<Product> findByNameContainingIgnoreCaseAndStatusTrue(String keyword);


    @Query("SELECT p FROM Product p WHERE p.id = :id AND p.status = true")
    Optional<Product> findActiveById(Integer id);
}