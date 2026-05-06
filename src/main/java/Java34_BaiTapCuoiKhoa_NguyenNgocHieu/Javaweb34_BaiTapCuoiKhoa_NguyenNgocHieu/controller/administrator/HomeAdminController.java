package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.administrator;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.ProductService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.SaleOrderService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;

import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequestMapping("/admin")
public class HomeAdminController extends BaseController {
    private final ProductService productService;
    private final UserService userService;
    private final SaleOrderService saleOrderService;

    public HomeAdminController(ProductService productService, UserService userService,
            SaleOrderService saleOrderService) {
        this.productService = productService;
        this.userService = userService;
        this.saleOrderService = saleOrderService;
    }

    @GetMapping({ "/", "" })
    public String home(final Model model) {
        
        model.addAttribute("sales", productService.countTotalProducts());
        model.addAttribute("visitors", userService.countTotalUsers()); 
        model.addAttribute("orders", saleOrderService.countTotalOrders()); 
        model.addAttribute("earnings", saleOrderService.calculateTotalEarnings()); 

       
        model.addAttribute("chartData", saleOrderService.getYearlyChartData());

        model.addAttribute("loginedUser", getLoginedUser());
        return "administrator/index";
    }
}
