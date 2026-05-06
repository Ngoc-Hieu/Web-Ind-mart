package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.administrator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.ProductDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Product;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CategoryService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.ProductService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/staff/product")
public class ProductController extends BaseController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @GetMapping({ "", "/" })

    public String home(Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "name") String column,
            @RequestParam(defaultValue = "asc") String direction,

            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) BigDecimal fromPrice,
            @RequestParam(required = false) BigDecimal toPrice,

            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate) {

        // Chuyển status string sang Boolean
        Boolean statusBool = null;
        if ("true".equalsIgnoreCase(status))
            statusBool = true;
        if ("false".equalsIgnoreCase(status))
            statusBool = false;

        // Không tự động đảo fromPrice/toPrice, giữ nguyên để người dùng tự sửa nếu nhập
        // sai
        // Tuy nhiên nếu muốn đảm bảo từ bé đến lớn, có thể thêm logic cảnh báo ở view.

        Sort.Direction dir = direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(dir, column));

        Page<Product> productPage = productService.search(
                keyword, categoryId, statusBool,
                fromPrice, toPrice,
                fromDate, toDate,
                pageable);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("productsPage", productPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("column", column);
        model.addAttribute("direction", direction);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("fromPrice", fromPrice);
        model.addAttribute("toPrice", toPrice);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("loginedUser", getLoginedUser());
        model.addAttribute("categories", categoryService.findAllActive());

        return "administrator/product/Pages-SanPham";
    }

    @GetMapping("/add")
    public String addProduct(Model model) {
        ProductDto productDto = new ProductDto();
        productDto.setCreateDate(LocalDate.now());
        model.addAttribute("productDto", productDto);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("users", userService.findAll());
        model.addAttribute("loginedUser", getLoginedUser());
        return "administrator/product/Pages-ThemSanPham";
    }

    @PostMapping("/add/save")
    public String saveAddProduct(Model model,
            @Valid @ModelAttribute("productDto") ProductDto productDto,
            BindingResult result,
            @RequestParam("avatarFile") MultipartFile avatarFile,
            @RequestParam("imageFiles") MultipartFile[] imageFiles) {

        // Validation bổ sung
        if (productDto.getCategoryId() == null || productDto.getCategoryId() == 0) {
            result.rejectValue("categoryId", null, "Chưa chọn danh mục");
        }
        if (productService.existsByName(productDto.getName())) {
            result.rejectValue("name", null, "Tên sản phẩm đã tồn tại");
        }
        if (productDto.getCreateDate() == null) {
            result.rejectValue("createDate", null, "Chưa chọn ngày tạo");
        }
        if (productDto.getCreateById() == null || productDto.getCreateById() == 0) {
            result.rejectValue("createById", null, "Chưa chọn người tạo");
        }
        if (productDto.getQuantity() == null || productDto.getQuantity() <= 0) {
            result.rejectValue("quantity", null, "Số lượng không hợp lệ");
        }

        if (result.hasErrors()) {
            model.addAttribute("productDto", productDto);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("users", userService.findAll());
            return "administrator/product/Pages-ThemSanPham";
        }

        try {
            // Khi thêm mới, updateBy và updateDate sẽ để null (hoặc không set)
            productDto.setUpdateById(null);
            productDto.setUpdateDate(null);
            productService.insert(productDto, avatarFile, imageFiles);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("saveError", true);
            model.addAttribute("productDto", productDto);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("users", userService.findAll());
            return "administrator/product/Pages-ThemSanPham";
        }

        return "redirect:/staff/product";
    }

    @GetMapping("/edit")
    public String editProduct(Model model, @RequestParam("id") Integer id) {
        Product product = productService.findById(id);
        if (product == null) {
            return "redirect:/staff/product";
        }

        ProductDto dto = new ProductDto();
        dto.setName(product.getName());
        if (product.getCategory() != null)
            dto.setCategoryId(product.getCategory().getId());
        dto.setPrice(product.getPrice());
        dto.setSale(product.getSale());
        dto.setShortDescription(product.getShortDescription());
        dto.setDetailDescription(product.getDetailDescription());
        dto.setSeo(product.getSeo());
        dto.setIsHot(product.getIsHot());
        dto.setStatus(product.getStatus());

        dto.setCreateDate(product.getCreateDate());
        dto.setUpdateDate(LocalDate.now()); // Gợi ý ngày cập nhật hiện tại, nhưng sẽ không dùng trong form
        dto.setQuantity(product.getQuantity());
        if (dto.getQuantity() != null && dto.getQuantity() <= 0) {
            dto.setStatus(false);
        }
        if (product.getCreateBy() != null)
            dto.setCreateById(product.getCreateBy().getId());
        if (product.getUpdateBy() != null)
            dto.setUpdateById(product.getUpdateBy().getId());

        model.addAttribute("productDto", dto);
        model.addAttribute("product", product); // Để lấy id và các thông tin khác hiển thị
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("users", userService.findAll());
        model.addAttribute("loginedUser", getLoginedUser());
        return "administrator/product/Pages-SuaSanPham";
    }

    @PostMapping("/edit/save")
    public String saveEditProduct(Model model,
            @Valid @ModelAttribute("productDto") ProductDto productDto,
            BindingResult result,
            @RequestParam("id") Integer id,
            @RequestParam("avatarFile") MultipartFile avatarFile,
            @RequestParam("imageFiles") MultipartFile[] imageFiles) {

        if (id == null || id <= 0) {
            return "redirect:/staff/product";
        }

        // Validation bổ sung
        if (productDto.getCategoryId() == null || productDto.getCategoryId() == 0) {
            result.rejectValue("categoryId", null, "Chưa chọn danh mục");
        }
        if (productService.existsByNameExceptId(productDto.getName(), id)) {
            result.rejectValue("name", null, "Tên sản phẩm đã tồn tại");
        }
        if (productDto.getCreateDate() == null) {
            result.rejectValue("createDate", null, "Chưa chọn ngày tạo");
        }
        if (productDto.getCreateById() == null || productDto.getCreateById() == 0) {
            result.rejectValue("createById", null, "Chưa chọn người tạo");
        }
        if (productDto.getQuantity() == null || productDto.getQuantity() <= 0) {
            result.rejectValue("quantity", null, "Số lượng không hợp lệ");
        }
        if (result.hasErrors()) {
            // Lấy lại product để hiển thị id
            Product existingProduct = productService.findById(id);
            model.addAttribute("product", existingProduct);
            model.addAttribute("productDto", productDto);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("users", userService.findAll());
            model.addAttribute("saveError", true);
            return "administrator/product/Pages-SuaSanPham";
        }

        try {
            // Cập nhật updateDate và updateById trước khi gọi service
            productDto.setUpdateDate(LocalDate.now());
            // Giả sử lấy id người cập nhật từ session, ở đây tạm lấy 1 hoặc từ productDto
            // Nếu có session thì lấy từ session, nếu không có thì set null
            // Tạm thời lấy updateById từ DTO (nếu có) hoặc set null
            // Nếu bạn muốn tự động set, có thể lấy từ security context
            // Ở đây giả sử productDto đã có updateById từ form (nếu form có)
            productService.update(id, productDto, avatarFile, imageFiles);
        } catch (Exception e) {
            e.printStackTrace();
            Product existingProduct = productService.findById(id);
            model.addAttribute("product", existingProduct);
            model.addAttribute("saveError", true);
            model.addAttribute("productDto", productDto);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("users", userService.findAll());
            return "administrator/product/Pages-SuaSanPham";
        }

        return "redirect:/staff/product";
    }
}