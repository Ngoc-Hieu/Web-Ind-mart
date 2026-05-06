package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.OrderStatus;

public interface OrderStatusRepository extends JpaRepository<OrderStatus, Integer>,
        JpaSpecificationExecutor<OrderStatus>{
            public OrderStatus findByName(String name);
            
}
