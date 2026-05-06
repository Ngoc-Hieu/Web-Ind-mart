package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.util.List;

import org.springframework.stereotype.Service;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.OrderStatus;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.OrderStatusRepository;

@Service
public class OrderStatusService {
    private final OrderStatusRepository osr;

    public OrderStatusService(OrderStatusRepository osr) {
        this.osr = osr;
    }

    public OrderStatus findByName(String name) {
        return osr.findByName(name);
    }

    public List<OrderStatus> findAll() {
        return osr.findAll();
    }
}
