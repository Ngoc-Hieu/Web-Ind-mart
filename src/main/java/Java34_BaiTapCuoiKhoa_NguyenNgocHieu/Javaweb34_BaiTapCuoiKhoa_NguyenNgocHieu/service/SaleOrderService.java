package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.SaleOrder;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.SaleOrderRepository;

@Service
public class SaleOrderService {
    private SaleOrderRepository srp;

    public SaleOrderService(SaleOrderRepository srp) {
        this.srp = srp;
    }

    @Transactional
    public SaleOrder insert(SaleOrder saleOrder) {
        return srp.save(saleOrder);
    }

    public long countTotalOrders() {
        return srp.count(); // Đếm tổng số đơn hàng
    }

    public BigDecimal calculateTotalEarnings() {
        BigDecimal total = srp.sumAllEarnings();
        return total != null ? total : BigDecimal.ZERO;
    }

    // Lấy dữ liệu 12 tháng của năm hiện tại cho biểu đồ
    public List<BigDecimal> getYearlyChartData() {
        List<BigDecimal> monthlyData = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();

        for (int month = 1; month <= 12; month++) {
            BigDecimal monthSum = srp.sumEarningsByMonth(month, currentYear);
            monthlyData.add(monthSum != null ? monthSum : BigDecimal.ZERO);
        }
        return monthlyData;
    }
}
