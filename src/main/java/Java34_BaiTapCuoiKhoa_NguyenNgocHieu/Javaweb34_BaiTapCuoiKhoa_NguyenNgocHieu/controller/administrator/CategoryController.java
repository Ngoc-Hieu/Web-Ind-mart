package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.administrator;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.CategoryDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Category;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CategoryService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;

@Controller
@RequestMapping("/admin/category")
public class CategoryController extends BaseController {

    // Khai báo service
    @Autowired
    private CategoryService cs;

    @Autowired
    private UserService us;

    // Sắp xếp phân trang và tìm kiếm
    @GetMapping({ "/", "" })
    public String home(Model model,
            // Pagination
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,

            // sort
            @RequestParam(required = false, defaultValue = "name") String column,
            @RequestParam(defaultValue = "asc") String direction,
            // search
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate) {

        // sort
        Sort.Direction dir = direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(dir, column));
        /*
         * PageRequest là một class trong Spring Data JPA dùng để yêu cầu dữ liệu có
         * phân trang và sắp xếp.
         * Nó giúp bạn lấy dữ liệu không phải toàn bộ, mà chỉ lấy một phần (một trang)
         * theo yêu cầu của người dùng.
         */

        // Search pre-processing
        LocalDateTime fromDateTime = null;
        LocalDateTime toDateTime = null;
        if (toDate != null) {
            toDateTime = toDate.atTime(LocalTime.MAX);
        }
        if (fromDate != null) {
            fromDateTime = fromDate.atTime(LocalTime.MIN);
        }

        Page<Category> pageDate = cs.findAllSortAndPageableAndSearch(name, fromDateTime, toDateTime, pageable);

        model.addAttribute("categoriesPage", pageDate);
        model.addAttribute("categories", pageDate.getContent());

        model.addAttribute("column", column);
        model.addAttribute("direction", direction);

        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);

        model.addAttribute("name", name);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("loginedUser", getLoginedUser());
        return "administrator/category/Pages-DanhMuc";
    }

    @GetMapping("/add")
    public String add(final Model model) {

        CategoryDto categoryDto = new CategoryDto();
        model.addAttribute("categoryDto", categoryDto);

        categoryDto.setCreateDate(LocalDate.now());

        List<Category> categories = cs.findAll();
        model.addAttribute("categories", categories);

        List<User> users = us.findAll();
        model.addAttribute("users", users);
        model.addAttribute("loginedUser", getLoginedUser());
        return "administrator/category/Pages-ThemDanhMuc";// Tên view trả về

    }

    @PostMapping("/add/save")
    public String saveNewCategory(
            final Model model,
            @Valid @ModelAttribute CategoryDto categoryDto, // để nhận dữ liệu từ form
            BindingResult result, // chứa kết quả validate
            /*
             * Khi bạn dùng @Valid, Spring sẽ tự động kiểm tra các ràng buộc (constraints)
             * Nếu có lỗi, Spring không ném exception, mà sẽ đẩy lỗi vào BindingResult.
             * Bạn phải kiểm tra result.hasErrors() để biết có lỗi hay không.
             */

            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile) throws IOException {

        // result.rejectValue(field, code, message): Thêm lỗi vào BindingResult cho từng
        // trường cụ thể
        if (cs.existsByName(categoryDto.getName())) {
            result.rejectValue("name", null, "Tên danh mục đã tồn tại, xin chọn tên khác");
        }
        if (categoryDto.getCreateDate() == null) {
            result.rejectValue("createDate", null, "Vui lòng chọn ngày tạo");
        }
        if (categoryDto.getCreateById() == null || categoryDto.getCreateById() <= 0) {
            result.rejectValue("createById", null, "Vui lòng chọn người tạo");
        }

        if (result.hasErrors()) {
            List<User> users = us.findAll();
            List<Category> categories = cs.findAll();
            categoryDto.setCreateDate(LocalDate.now());

            model.addAttribute("categoryDto", categoryDto);
            model.addAttribute("categories", categories);
            model.addAttribute("users", users);

            return "administrator/category/Pages-ThemDanhMuc";
        }

        categoryDto.setUpdateDate(null);

        try {
            cs.insert(categoryDto, avatarFile);

        } catch (Exception e) {
            e.printStackTrace();
            List<User> users = us.findAll();
            List<Category> categories = cs.findAll();
            model.addAttribute("categoryDto", categoryDto);
            model.addAttribute("categories", categories);
            model.addAttribute("users", users);
            model.addAttribute("errorMessage", "Có lỗi xảy ra khi thêm danh mục!");

            return "administrator/category/Pages-ThemDanhMuc";
        }

        return "redirect:/admin/category?success=add";
    }

    @GetMapping("/edit")
    public String editCategory(final Model model, @RequestParam Integer id) {
        Category category = cs.findById(id);

        if (category == null) {
            return "redirect:/admin/category";
        }
        CategoryDto categoryDto = new CategoryDto();
        categoryDto.setName(category.getName());
        if (category.getParentCategory() != null) {
            categoryDto.setCategoryId(category.getParentCategory().getId());
        }
        if (category.getCreateBy() != null) {
            categoryDto.setCreateById(category.getCreateBy().getId());
        }

        categoryDto.setCreateDate(category.getCreateDate());
        categoryDto.setUpdateDate(LocalDate.now());

        categoryDto.setStatus(category.getStatus());
        categoryDto.setDescription(category.getDescription());

        model.addAttribute("categoryDto", categoryDto);
        model.addAttribute("category", category);

        List<User> users = us.findAll();
        List<Category> categories = cs.findAll();
        model.addAttribute("categories", categories);
        model.addAttribute("users", users);
        model.addAttribute("loginedUser", getLoginedUser());
        return "administrator/category/pages-SuaDanhMuc";
    }

    @PostMapping("/edit/save")
    public String saveEditCategory(
            final Model model,
            @Valid @ModelAttribute CategoryDto categoryDto,
            @RequestParam Integer id,
            BindingResult result,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile) throws IOException {

        Category existingCategory = cs.findById(id);
        if (existingCategory == null) {
            return "redirect:/admin/category";
        }

        // Validation business logic
        if (categoryDto.getCategoryId() != null && categoryDto.getCategoryId() != 0) {
            Category parent = cs.findById(categoryDto.getCategoryId());
            if (parent != null && categoryDto.getName().equalsIgnoreCase(parent.getName())) {
                result.rejectValue("categoryId", null, "Danh mục cha không được trùng tên với danh mục con");
            }
        }

        if (!categoryDto.getName().equalsIgnoreCase(existingCategory.getName())
                && cs.existsByName(categoryDto.getName())) {
            result.rejectValue("name", null, "Tên danh mục đã tồn tại, xin chọn tên khác");
        }

        if (categoryDto.getCreateDate() == null) {
            result.rejectValue("createDate", null, "Vui lòng chọn ngày tạo");
        }
        if (categoryDto.getUpdateDate() == null) {
            result.rejectValue("updateDate", null, "Vui lòng chọn ngày cập nhật");
        }
        if (categoryDto.getCreateById() == null || categoryDto.getCreateById() <= 0) {
            result.rejectValue("createById", null, "Vui lòng chọn người tạo");
        }
        if (categoryDto.getUpdateById() == null || categoryDto.getUpdateById() <= 0) {
            result.rejectValue("updateById", null, "Vui lòng chọn người cập nhật");
        }

        if (result.hasErrors()) {
            List<User> users = us.findAll();
            List<Category> categories = cs.findAll();

            categoryDto.setUpdateDate(LocalDate.now());

            model.addAttribute("category", existingCategory);
            model.addAttribute("categoryDto", categoryDto);
            model.addAttribute("categories", categories);
            model.addAttribute("users", users);
            
            return "administrator/category/pages-SuaDanhMuc";
        }

        // Xử lý update
        try {
            cs.update(id, categoryDto, avatarFile);

            // Redirect với thông báo thành công (tốt hơn redirect đơn giản)
            return "redirect:/admin/category?success=update";

        } catch (Exception e) {
            e.printStackTrace();

            List<User> users = us.findAll();
            List<Category> categories = cs.findAll();

            model.addAttribute("categoryDto", categoryDto);
            model.addAttribute("category", existingCategory);
            model.addAttribute("categories", categories);
            model.addAttribute("users", users);
            model.addAttribute("errorMessage", "Có lỗi xảy ra khi cập nhật danh mục!");

            return "administrator/category/pages-SuaDanhMuc";
        }
    }

    @GetMapping("/delete")
    public String deleteCategory(@RequestParam Integer id) {
        if (id != null && id > 0) {
            cs.inactive(id);
        }
        return "redirect:/admin/category";
    }

}
