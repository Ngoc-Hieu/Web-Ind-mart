package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.administrator;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UploadService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;

@Controller
@RequestMapping("/staff/profile")
public class StaffProfileController extends BaseController {

    @Autowired
    private UserService userService;

    @Autowired
    private UploadService uploadService;

    @GetMapping({"", "/"})
    public String account(final Model model) {
        User loginedUser = getLoginedUser();
        if (loginedUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("loginedUser", loginedUser);
        return "administrator/account/pages-TaiKhoan";
    }

    @PostMapping("/update")
    public String updateAccount(
            @ModelAttribute("updatedUser") User updatedUser,   
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            RedirectAttributes redirectAttributes) {

        try {
            User currentUser = getLoginedUser();   

            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy thông tin người dùng!");
                return "redirect:/staff/profile";
            }

            
            currentUser.setFirstName(updatedUser.getFirstName());
            currentUser.setLastName(updatedUser.getLastName());
            currentUser.setEmail(updatedUser.getEmail());
            currentUser.setMobile(updatedUser.getMobile());
            currentUser.setAddress(updatedUser.getAddress());
            currentUser.setUpdatedDate(LocalDate.now());

            // Xử lý avatar
            if (avatarFile != null && !avatarFile.isEmpty()) {
                try {
                    String avatarPath = uploadService.saveAvatar(avatarFile);
                    if (avatarPath != null) {
                        currentUser.setAvatar(avatarPath);
                    }
                } catch (Exception e) {
                    
                    e.printStackTrace();
                }
            }

            userService.create(currentUser);   

            redirectAttributes.addFlashAttribute("success", "Cập nhật thông tin tài khoản thành công!");

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi cập nhật: " + e.getMessage());
        }

        return "redirect:/staff/profile";
    }
}