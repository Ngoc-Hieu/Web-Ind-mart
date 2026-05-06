package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.customer;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UploadService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;
import jakarta.servlet.http.HttpSession;

@Controller
public class AccountController extends BaseController {

    @Autowired
    private UserService userService;
    @Autowired
    private UploadService uploadService;
    @GetMapping("/account")
    public String accountPage(Model model) {
        User loginedUser = getLoginedUser();
        model.addAttribute("loginedUser", loginedUser);
        return "customer/account";
    }

    @PostMapping("/account/update")
    public String updateAccount(@ModelAttribute User updatedUser,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            RedirectAttributes redirectAttributes) {

        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            User currentUser = null;

            if (principal instanceof User) {
                currentUser = (User) principal;
            } else if (principal instanceof UserDetails userDetails) {
                currentUser = userService.findByUsername(userDetails.getUsername());
            }

            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy thông tin người dùng!");
                return "redirect:/account";
            }
            // Cập nhật thông tin cá nhân
            currentUser.setFirstName(updatedUser.getFirstName());
            currentUser.setLastName(updatedUser.getLastName());
            currentUser.setEmail(updatedUser.getEmail());
            currentUser.setMobile(updatedUser.getMobile());
            currentUser.setAddress(updatedUser.getAddress());
            currentUser.setUpdatedDate(LocalDate.now());
            // Upload avatar nếu người dùng chọn file
            if (avatarFile != null && !avatarFile.isEmpty()) {
                String avatarPath = uploadService.saveAvatar(avatarFile);
                if (avatarPath != null) {
                    currentUser.setAvatar(avatarPath);
                }
            }

            userService.create(currentUser);

            redirectAttributes.addFlashAttribute("success", "Cập nhật thông tin tài khoản thành công!");

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi cập nhật!");
        }

        return "redirect:/account";
    }

    
}
