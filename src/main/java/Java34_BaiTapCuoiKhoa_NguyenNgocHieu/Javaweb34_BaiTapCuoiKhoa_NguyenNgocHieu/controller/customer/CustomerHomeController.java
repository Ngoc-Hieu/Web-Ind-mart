package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.customer;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Category;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Coupon;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Product;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.ProductImage;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CategoryService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CouponService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.ProductImageService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomerHomeController extends BaseController {

    @Autowired
    private ProductService ps;
    @Autowired
    private CategoryService cs;

    @Autowired
    private ProductImageService pis;

    @Autowired
    private CouponService couponService;

    @GetMapping({ "/", "/home", "/index" })
    public String home(final Model model,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "8") Integer size,
            @RequestParam(defaultValue = "createDate") String column,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String keyword) {

        Sort.Direction dir = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(dir, column));

        Page<Product> productPage = ps.search(keyword, null, true, null, null, null, null, pageable);

        List<Category> categories = cs.findAllActive();

        model.addAttribute("pageTitle", "IND MART - Home");
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categories);

        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("column", column);
        model.addAttribute("direction", direction);
        model.addAttribute("keyword", keyword);

        return "customer/index";
    }

    @GetMapping("/product")
    public String productDetail(@RequestParam(name = "id") Integer id, Model model) {
        Product product = ps.findById(id);
        if (product == null) {
            return "redirect:/index";
        }

        List<ProductImage> productImages = pis.findAllByProductId(product.getId());
        model.addAttribute("product", product);
        model.addAttribute("productImages", productImages);
        return "customer/product";
    }

    @GetMapping("/category")
    public String categoryDetail(
            @RequestParam(name = "id", required = false) Integer id,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "12") Integer size,
            @RequestParam(required = false) String keyword,
            Model model) {

        if (id == null) {
            return "redirect:/categories";
        }

        Category category = cs.findById(id);
        if (category == null || !category.getStatus()) {
            return "redirect:/categories";
        }

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createDate"));

        Page<Product> productPage = ps.searchByCategory(category.getId(), keyword, pageable);

        model.addAttribute("category", category);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("productPage", productPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("page", page);
        model.addAttribute("size", size);

        return "customer/detail_category";
    }

    @GetMapping("/categories")
    public String getCategories(
            @RequestParam(required = false) String keyword,
            Model model) {

        List<Category> categories;

        if (keyword == null || keyword.trim().isEmpty()) {
            categories = cs.findAllActive();
        } else {
            categories = cs.searchByName(keyword.trim()); 
        }

        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);
        return "customer/category";
    }

    @GetMapping("/on-sale")
    public String onSale(Model model) {
        List<Coupon> activeCoupons = couponService.getActiveCoupons();
        model.addAttribute("coupons", activeCoupons);
        model.addAttribute("pageTitle", "IND MART - On Sale");
        return "customer/on-sale";
    }

}