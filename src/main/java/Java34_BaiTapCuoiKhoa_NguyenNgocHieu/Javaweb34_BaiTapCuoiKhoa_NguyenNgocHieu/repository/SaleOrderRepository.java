package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.SaleOrder;

public interface SaleOrderRepository extends JpaRepository<SaleOrder, Integer>,
    JpaSpecificationExecutor<SaleOrder> {

  Optional<SaleOrder> findById(Integer id);

  List<SaleOrder> findAll();

  Optional<SaleOrder> findByCode(String code);

  List<SaleOrder> findByUserId(Integer userId);

  List<SaleOrder> findByOrderStatusId(Integer orderStatusId);

  List<SaleOrder> findByUserIdAndOrderStatusId(Integer userId, Integer orderStatusId);

  // Tính tổng doanh thu toàn thời gian
  @Query("SELECT SUM(o.total) FROM SaleOrder o")
  BigDecimal sumAllEarnings();

  // Tính doanh thu theo tháng và năm cụ thể
  @Query("SELECT SUM(o.total) FROM SaleOrder o WHERE MONTH(o.createDate) = :month AND YEAR(o.createDate) = :year")
  BigDecimal sumEarningsByMonth(@Param("month") int month, @Param("year") int year);

  @Query("""
      SELECT o FROM SaleOrder o
      WHERE (:keyword IS NULL OR
             LOWER(o.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
          OR LOWER(o.customerName) LIKE LOWER(CONCAT('%', :keyword, '%')))
        AND (:orderStatusId = 0 OR o.orderStatus.id = :orderStatusId)
        AND (:status IS NULL OR o.status = :status)
        AND (:fromDate IS NULL OR o.createDate >= :fromDate)
        AND (:toDate IS NULL OR o.createDate <= :toDate)
      """)
  Page<SaleOrder> search(
      @Param("keyword") String keyword,
      @Param("orderStatusId") Integer orderStatusId,
      @Param("status") Boolean status,
      @Param("fromDate") LocalDateTime fromDate,
      @Param("toDate") LocalDateTime toDate,
      Pageable pageable);

  Long countByOrderStatusId(Integer orderStatusId);

  List<SaleOrder> findByCreateDateBetween(LocalDate fromDate, LocalDate toDate);
}
