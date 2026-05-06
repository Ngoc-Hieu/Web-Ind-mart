package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.UserDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Role;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.EmailService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.OtpService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.RoleService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "signin";
    }

    @GetMapping("/signup")
    public String signup(final Model model) {
        model.addAttribute("userDto", new UserDto());
        return "signup";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserService userService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private EmailService emailService;

    @ResponseBody
    @PostMapping("/api/send-otp")
    public ResponseEntity<?> sendOtpApi(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = otpService.generateAndStoreOtp(email);
        emailService.sendOtpEmail(email, otp);
        return ResponseEntity.ok(Map.of("message", "Đã gửi OTP đến email"));
    }

    @PostMapping("/forgot-password")
    public String resetPassword(@RequestParam("email") String email,
            @RequestParam("otpCode") String otpCode,
            @RequestParam("newPassword") String newPassword,
            Model model) {
        if(!otpService.validateOtp(email, otpCode)){
            model.addAttribute("error", "Mã không chính xác hoặc hết hạn");
            return "forgot-password";
        }
        try {
            userService.resetPassword(email, newPassword);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "forgot-password";
        }

        return "redirect:/login?resetSuccess=true";
    }

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public String register(@ModelAttribute UserDto userDto, @RequestParam("otpCode") String otpCode, Model model) {
        
        if (!otpService.validateOtp(userDto.getEmail(), otpCode)) {
            model.addAttribute("error", "Mã OTP không hợp lệ hoặc đã hết hạn!");
            return "signup";
        }
        
        User user = new User();
        user.setId(null);
        user.setUsername(userDto.getUsername());
        user.setPassword(new BCryptPasswordEncoder(4).encode(userDto.getPassword()));
        user.setEmail(userDto.getEmail());
        user.setMobile(userDto.getMobile());
        user.setFirstName(userDto.getFirstname());
        user.setLastName(userDto.getLastname());
        user.setCreatedDate(LocalDate.now());
        Role role = roleService.findByName("CUSTOMER"); // Assuming "CUSTOMER" is the name for the user role
        user.addRelationalUserRole(role);

        userService.create(user);
        return "redirect:/login";
    }

}
