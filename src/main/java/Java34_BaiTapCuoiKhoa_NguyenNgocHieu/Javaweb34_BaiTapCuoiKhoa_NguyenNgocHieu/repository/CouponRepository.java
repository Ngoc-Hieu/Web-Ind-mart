package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Coupon;

public interface CouponRepository extends JpaRepository<Coupon, Integer> {

        @Query("SELECT c FROM Coupon c WHERE UPPER(TRIM(c.code)) = UPPER(TRIM(:code))")
        Optional<Coupon> findByCode(@Param("code") String code);

        List<Coupon> findByStatusTrueOrderByIdDesc();

        @Query("SELECT c FROM Coupon c WHERE c.status = true " +
                        "AND (c.startDate IS NULL OR c.startDate <= CURRENT_DATE) " +
                        "AND (c.endDate IS NULL OR c.endDate >= CURRENT_DATE) " +
                        "AND UPPER(c.code) = UPPER(:code)")
        Optional<Coupon> findActiveByCode(@Param("code") String code);

        @Query("SELECT c FROM Coupon c WHERE " +
                        "(:keyword IS NULL OR " +
                        " LOWER(c.code) LIKE LOWER(:keyword) OR " +
                        " LOWER(c.description) LIKE LOWER(:keyword))" +
                        " ORDER BY c.id DESC")
        Page<Coupon> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

        boolean existsByCode(String code);

        boolean existsByCodeAndIdNot(String code, Integer id);

        @Modifying
        @Query("UPDATE Coupon c SET c.status = :status WHERE c.id = :id")
        void updateStatusById(@Param("id") Integer id, @Param("status") Boolean status);

        // Kiểm tra mã code này có tồn tại và đang bật (status = true) hay không?
        boolean existsByCodeAndStatusTrue(String code);
}