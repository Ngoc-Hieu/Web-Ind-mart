package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.administrator;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.UserDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Role;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.RoleService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;
import jakarta.validation.Valid;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin/account")
public class AdminAccountController extends BaseController {

        @Autowired
        private UserService userService;
        @Autowired
        private RoleService roleService;

        @GetMapping({ "", "/" })
        public String home(Model model,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "3") int size,
                        @RequestParam(defaultValue = "firstName") String column,
                        @RequestParam(defaultValue = "asc") String direction,

                        @RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Integer roleId,
                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate) {

                List<String> allowedColumns = List.of("id", "firstName", "lastName", "username",
                                "email", "createdDate", "status");

                if (!allowedColumns.contains(column)) {
                        column = "firstName";
                }

                Sort.Direction sortDir = direction.equalsIgnoreCase("asc")
                                ? Sort.Direction.ASC
                                : Sort.Direction.DESC;

                PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDir, column));

                Page<User> userPage = userService.searchUsers(keyword, roleId, fromDate, toDate, pageable);

                model.addAttribute("users", userPage.getContent());
                model.addAttribute("usersPage", userPage);

                model.addAttribute("currentPage", page);
                model.addAttribute("pageSize", size);
                model.addAttribute("column", column);
                model.addAttribute("direction", direction);

                model.addAttribute("keyword", keyword);
                model.addAttribute("roleId", roleId);
                model.addAttribute("fromDate", fromDate);
                model.addAttribute("toDate", toDate);
                model.addAttribute("loginedUser", getLoginedUser());
                model.addAttribute("roles", userService.findAllRoles());

                return "administrator/account/pages-QLKhachHang";
        }

        @GetMapping("/add")
        public String addAccountForm(Model model) {

                UserDto userDto = new UserDto();
                userDto.setCreatedDate(LocalDate.now());

                model.addAttribute("userDto", userDto);
                model.addAttribute("roles", userService.findAllRoles());
                model.addAttribute("title", "Thêm mới tài khoản");
                model.addAttribute("loginedUser", getLoginedUser());
                return "administrator/account/pages-ThemTaiKhoan";
        }

        @PostMapping("/add/save")
        public String saveNewAccount(
                        final Model model,
                        @Valid @ModelAttribute("userDto") UserDto userDto,
                        BindingResult result,
                        @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile)
                        throws IOException {
                if (userService.existsByUsername(userDto.getUsername())) {
                        result.rejectValue("username", null, "Username đã tồn tại, vui lòng chọn tên khác");
                }

                if (userDto.getEmail() == null || !userDto.getEmail().contains("@")) {
                        result.rejectValue("email", null, "Email không hợp lệ");
                }

                if (userDto.getFirstname() == null || userDto.getFirstname().trim().isEmpty()) {
                        result.rejectValue("firstname", null, "First Name không được để trống");
                }

                if (userDto.getLastname() == null || userDto.getLastname().trim().isEmpty()) {
                        result.rejectValue("lastname", null, "Last Name không được để trống");
                }

                if (userDto.getRoleId() == null || userDto.getRoleId() <= 0) {
                        result.rejectValue("roleId", null, "Vui lòng chọn vai trò");
                }

                if (result.hasErrors()) {
                        model.addAttribute("userDto", userDto);
                        model.addAttribute("roles", userService.findAllRoles());
                        model.addAttribute("title", "Thêm mới tài khoản");
                        model.addAttribute("errorMessage", "Vui lòng kiểm tra lại thông tin!");

                        return "administrator/account/pages-ThemTaiKhoan";
                }

                userDto.setCreatedDate(LocalDate.now());

                try {
                        userService.insert(userDto, avatarFile);
                } catch (Exception e) {
                        model.addAttribute("userDto", userDto);
                        model.addAttribute("roles", userService.findAllRoles());
                        model.addAttribute("title", "Thêm mới tài khoản");
                        model.addAttribute("errorMessage", "Đã có lỗi xảy ra khi lưu tài khoản: " + e.getMessage());

                        return "administrator/account/pages-ThemTaiKhoan";
                }

                return "redirect:/admin/account?success=add";
        }

        @GetMapping("/edit")
        public String editAccountForm(final Model model, @RequestParam Integer id) {
                User user = userService.findById(id);
                if (user == null) {
                        return "redirect:/admin/account";

                }
                UserDto dto = new UserDto();
                dto.setUsername(user.getUsername());
                dto.setFirstname(user.getFirstName());
                dto.setLastname(user.getLastName());
                dto.setEmail(user.getEmail());
                dto.setMobile(user.getMobile());
                if (user.getRoles() != null) {
                        dto.setRoleId(user.getRoles().stream().findFirst().map(Role::getId).orElse(null));
                }

                dto.setStatus(user.getStatus());
                dto.setAddress(user.getAddress());

                model.addAttribute("user", user);
                model.addAttribute("userDto", dto);
                model.addAttribute("roles", userService.findAllRoles());
                model.addAttribute("title", "Chỉnh sửa tài khoản");
                model.addAttribute("loginedUser", getLoginedUser());
                return "administrator/account/pages-SuaTaiKhoan";
        }

        @PostMapping("/edit/save")
        public String saveEditAccount(
                        Model model,
                        @Valid @ModelAttribute("userDto") UserDto userDto,
                        BindingResult result,
                        @RequestParam("id") Integer id,
                        @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile)
                        throws IOException {

                if (id == null || id <= 0) {
                        return "redirect:/admin/account";
                }

                if (userService.existsByUsernameExceptId(userDto.getUsername(), id)) {
                        result.rejectValue("username", null, "Username đã tồn tại, vui lòng chọn tên khác");
                }

                if (userDto.getEmail() == null || !userDto.getEmail().contains("@")) {
                        result.rejectValue("email", null, "Email không hợp lệ");
                }
                if (userDto.getFirstname() == null || userDto.getFirstname().trim().isEmpty()) {
                        result.rejectValue("firstname", null, "First Name không được để trống");
                }
                if (userDto.getLastname() == null || userDto.getLastname().trim().isEmpty()) {
                        result.rejectValue("lastname", null, "Last Name không được để trống");
                }
                if (userDto.getRoleId() == null || userDto.getRoleId() <= 0) {
                        result.rejectValue("roleId", null, "Vui lòng chọn vai trò");
                }

                if (result.hasErrors()) {
                        User user = userService.findById(id);
                        model.addAttribute("user", user);
                        model.addAttribute("userDto", userDto);
                        model.addAttribute("roles", userService.findAllRoles());
                        return "administrator/account/pages-SuaTaiKhoan";
                }

                try {
                        userService.update(id, userDto, avatarFile);
                        return "redirect:/admin/account?success=update";
                } catch (Exception e) {
                        User user = userService.findById(id);
                        model.addAttribute("user", user);
                        model.addAttribute("userDto", userDto);
                        model.addAttribute("roles", userService.findAllRoles());
                        model.addAttribute("errorMessage", "Đã có lỗi khi cập nhật tài khoản: " + e.getMessage());
                        return "administrator/account/pages-SuaTaiKhoan";
                }
        }

        @GetMapping("/delete")
        public String delete(@RequestParam Integer id) {
                if (id != null && id > 0)
                        userService.inactive(id);
                return "redirect:/admin/account";
        }

}