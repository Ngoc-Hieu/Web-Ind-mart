package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.customer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Favourite;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.FavouriteService;

@Controller
public class FavouriteController extends BaseController {

    @Autowired
    private FavouriteService favouriteService;
    

    @PostMapping("/favourite/toggle")
    @ResponseBody
    public Map<String, Object> toggleFavourite(@RequestParam Integer productId) {
        Map<String, Object> res = new HashMap<>();

        if (!isLogin()) {
            res.put("success", false);
            res.put("message", "Vui lòng đăng nhập để thêm vào yêu thích!");
            return res;
        }

        User loginedUser = getLoginedUser();
        if (loginedUser == null || loginedUser.getId() == null) {
            res.put("success", false);
            res.put("message", "Không tìm thấy thông tin người dùng");
            return res;
        }

        try {
            boolean isFavourited = favouriteService.toggleFavourite(loginedUser.getId(), productId);
            long totalFavCount = favouriteService.countByProductId(productId);

            res.put("success", true);
            res.put("isFavourited", isFavourited);
            res.put("message", isFavourited ? "Đã thêm vào yêu thích!" : "Đã xóa khỏi yêu thích!");
            res.put("totalFavCount", totalFavCount);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "Lỗi: " + e.getMessage());
        }

        return res;
    }

    @GetMapping("/favourites")
    public String favouritePage(Model model) {
        if (!isLogin()) {
            return "redirect:/login";
        }

        User loginedUser = getLoginedUser();
        List<Favourite> favourites = favouriteService.getFavouritesByUserId(loginedUser.getId());

        model.addAttribute("favourites", favourites);
        model.addAttribute("pageTitle", "Sản phẩm yêu thích - IND MART");
        return "customer/favourites";
    }

    @GetMapping("/favourite/check")
    @ResponseBody
    public Map<String, Object> checkFavourite(@RequestParam Integer productId) {
        Map<String, Object> res = new HashMap<>();
        if (!isLogin()) {
            res.put("isFavourited", false);
            return res;
        }
        User loginedUser = getLoginedUser();
        boolean isFav = favouriteService.isFavourite(loginedUser.getId(), productId);
        res.put("isFavourited", isFav);
        return res;
    }
}