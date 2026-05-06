package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.Cart;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;
import jakarta.servlet.http.HttpSession;

@Controller
public class BaseController {

    @Autowired
    private UserService userService; // ← Phải có dòng này

    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute("CART");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("CART", cart);
        }
        return cart;
    }

    @ModelAttribute("totalProducts")
    public Integer totalProducts(HttpSession session) {
        return getCart(session).getTotalProduct();
    }

    @ModelAttribute("loginedUser")
    public User getLoginedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof User) {
            return (User) principal;
        }

        if (principal instanceof UserDetails userDetails) {
            User user = userService.findByUsername(userDetails.getUsername());
            return user != null ? user : new User();
        }

        if (principal instanceof String username) {
            User user = userService.findByUsername(username);
            return user != null ? user : new User();
        }

        return new User();
    }

    @ModelAttribute("isLogin")
    public boolean isLogin() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return principal instanceof UserDetails && principal != null;
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        User user = getLoginedUser();

        if (user == null || user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }

        return user.getRoles().stream()
                .anyMatch(role -> "ADMIN".equalsIgnoreCase(role.getName())
                        || "ROLE_ADMIN".equalsIgnoreCase(role.getName()));
    }

    
}