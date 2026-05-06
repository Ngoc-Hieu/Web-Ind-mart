package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.customer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.Cart;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.CartItem;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Coupon;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.OrderStatus;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Product;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.SaleOrder;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.SaleOrderProduct;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CouponService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CouponService.CouponResult;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.OrderStatusService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.ProductService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.SaleOrderService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.UserService;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 
 * Thay đổi chính:
 * 1. Inject thêm CouponService
 * 2. Phương thức checkout() nhận thêm param couponCode (optional)
 * 3. Nếu có couponCode hợp lệ: tính giảm giá, lưu vào SaleOrder, tăng usedCount
 */
@Controller
public class CartController extends BaseController {

    @Autowired
    private ProductService ps;
    @Autowired
    private UserService us;
    @Autowired
    private OrderStatusService os;
    @Autowired
    private SaleOrderService ss;

    @Autowired
    private CouponService couponService;

    @PostMapping("/cart/add")
    @ResponseBody
    public Map<String, Object> addToCart(
            @RequestParam Integer productId,
            @RequestParam(defaultValue = "1") Integer addQuantity,
            @RequestParam String name,
            HttpSession session) {

        Cart cart = getCart(session);

        Product p = ps.findById(productId);
        if (p == null) {
            Map<String, Object> res = new HashMap<>();
            res.put("success", false);
            res.put("message", "Sản phẩm không tồn tại");
            return res;
        }

        int index = cart.findById(productId);

        if (index != -1) {
            int oldQuantity = cart.getItems().get(index).getQuantity();
            cart.getItems().get(index).setQuantity(oldQuantity + addQuantity);
        } else {
            BigDecimal salePrice = p.getPrice();
            if (p.getSale() != null && p.getSale() > 0 && p.getSale() < 100) {
                salePrice = p.getPrice()
                        .multiply(BigDecimal.valueOf(100 - p.getSale()))
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }

            CartItem item = new CartItem(p.getId(), p.getName(), addQuantity, salePrice, p.getAvatar());
            cart.addItem(item);
        }

        session.setAttribute("CART", cart);

        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("totalProducts", cart.getTotalProduct());
        res.put("totalCartPrice", cart.getTotalCartPrice());
        res.put("message", "Thêm thành công");
        return res;
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        Cart cart = getCart(session);
        model.addAttribute("cart", cart);

        BigDecimal totalCartPrice = BigDecimal.ZERO;
        if (cart != null && cart.getTotalCartPrice().doubleValue() > 0) {
            totalCartPrice = cart.getTotalCartPrice();
        }
        User loginedUser = getLoginedUser();
        model.addAttribute("totalCartPrice", totalCartPrice);
        model.addAttribute("loginedUser", loginedUser);
        return "customer/cart";
    }

    @PostMapping("/cart/update-quantity")
    @ResponseBody
    public Map<String, Object> updateQuantity(
            @RequestParam Integer productId,
            @RequestParam Integer quantity,
            HttpSession session) {

        Map<String, Object> res = new HashMap<>();
        Cart cart = getCart(session);
        int index = cart.findById(productId);

        if (index == -1) {
            res.put("success", false);
            res.put("message", "Sản phẩm không tồn tại trong giỏ hàng");
            return res;
        }

        if (quantity <= 0) {
            cart.getItems().remove(index);
        } else {
            cart.getItems().get(index).setQuantity(quantity);
        }

        session.setAttribute("CART", cart);

        res.put("success", true);
        res.put("productId", productId);
        res.put("newQuantity", quantity);
        res.put("totalProducts", cart.getTotalProduct());
        res.put("totalCartPrice", cart.getTotalCartPrice());

        BigDecimal itemTotal = (index < cart.getItems().size())
                ? cart.getItems().get(index).getTotalPrice()
                : BigDecimal.ZERO;
        res.put("totalPrice", itemTotal);

        return res;
    }

    @PostMapping("/cart/remove")
    @ResponseBody
    public Map<String, Object> removeFromCart(
            @RequestParam Integer productId,
            HttpSession session) {

        Map<String, Object> res = new HashMap<>();
        Cart cart = getCart(session);
        int index = cart.findById(productId);

        if (index == -1) {
            res.put("success", false);
            res.put("message", "Sản phẩm không tồn tại trong giỏ hàng");
            return res;
        }

        cart.getItems().remove(index);
        session.setAttribute("CART", cart);

        res.put("success", true);
        res.put("totalProducts", cart.getTotalProduct());
        res.put("totalCartPrice", cart.getTotalCartPrice());
        res.put("message", "Xóa thành công");
        return res;
    }

    @PostMapping("/cart/checkout")
    @ResponseBody
    public Map<String, Object> checkout(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String mobile,
            @RequestParam String address,
            @RequestParam(required = false, defaultValue = "") String couponCode,
            HttpSession session) {

        Map<String, Object> res = new HashMap<>();

        if (!isLogin()) {
            res.put("success", false);
            res.put("message", "Vui lòng đăng nhập để thực hiện thanh toán!");
            return res;
        }
        if (name == null || name.trim().isEmpty()) {
            res.put("success", false);
            res.put("message", "Vui lòng điền đầy đủ thông tin");
            return res;
        }
        if (mobile == null || mobile.trim().length() < 10) {
            res.put("success", false);
            res.put("message", "Số điện thoại không hợp lệ");
            return res;
        }

        Cart cart = getCart(session);
        if (cart == null || cart.getTotalProduct() <= 0 || cart.getItems() == null || cart.getItems().isEmpty()) {
            res.put("success", false);
            res.put("message", "Giỏ hàng rỗng");
            return res;
        }
        // Tự động tắt status nếu mã đã hết hạn (auto-disable expired coupon)
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            Coupon c = couponService.findByCode(couponCode.trim());
            if (c != null && Boolean.TRUE.equals(c.getStatus())
                    && c.getEndDate() != null && c.getEndDate().isBefore(LocalDate.now())) {
                c.setStatus(false);
                couponService.save(c);
            }
        }
        BigDecimal originalTotal = cart.getTotalCartPrice();

        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal finalTotal = originalTotal;
        String appliedCouponCode = null;

        if (couponCode != null && !couponCode.trim().isEmpty() && couponService.existsByCodeAndStatusTrue(couponCode)) {
            CouponResult couponResult = couponService.applyCoupon(couponCode.trim(), originalTotal);
            if (couponResult.isValid()) {
                discountAmount = couponResult.getDiscountAmount();
                finalTotal = couponResult.getFinalTotal();
                appliedCouponCode = couponCode.trim().toUpperCase();
            } else {

                res.put("success", false);
                res.put("message", "Mã giảm giá không hợp lệ: " + couponResult.getMessage());
                return res;
            }
        }

        SaleOrder saleOrder = new SaleOrder();
        String code = mobile + "_" + new Date().getTime();

        saleOrder.setId(null);
        saleOrder.setCode(code);
        saleOrder.setCreateDate(LocalDate.now());
        saleOrder.setCustomerName(name);
        saleOrder.setCustomerMobile(mobile);
        saleOrder.setCustomerAddress(address);
        saleOrder.setCustomerEmail(email);
        saleOrder.setStatus(Boolean.TRUE);

        saleOrder.setOriginalTotal(originalTotal);
        saleOrder.setDiscountAmount(discountAmount);
        saleOrder.setTotal(finalTotal);
        saleOrder.setCouponCode(appliedCouponCode);

        OrderStatus orderStatus = os.findByName("Đơn hàng mới/ chờ xử lý");
        if (orderStatus == null) {
            res.put("success", false);
            res.put("message", "Trạng thái đơn hàng không tồn tại");
            return res;
        }
        saleOrder.setOrderStatus(orderStatus);

        User user = getLoginedUser();
        if (user == null || user.getId() == null) {
            user = us.findByUsername("customer");
        }
        saleOrder.setUser(user);

        for (CartItem cartItem : cart.getItems()) {
            SaleOrderProduct product = new SaleOrderProduct();
            product.setId(null);
            product.setName(cartItem.getName());
            product.setPrice(cartItem.getPrice());
            product.setQuantity(cartItem.getQuantity());
            product.setCreateDate(LocalDate.now());
            product.setStatus(Boolean.TRUE);

            Product dbProduct = ps.findById(cartItem.getId());
            if (dbProduct == null) {
                res.put("success", false);
                res.put("message", "Sản phẩm không tồn tại: " + cartItem.getName());
                return res;
            }
            product.setProduct(dbProduct);
            product.setSaleOrder(saleOrder);
            saleOrder.addRelationSaleOrderProduct(product);
        }

        try {
            ss.insert(saleOrder);

            if (appliedCouponCode != null) {
                couponService.incrementUsedCount(appliedCouponCode);
            }

            session.setAttribute("CART", new Cart());

            res.put("success", true);
            res.put("message", "Đặt hàng thành công! Cảm ơn bạn đã mua hàng.");
            if (discountAmount.compareTo(BigDecimal.ZERO) > 0) {
                res.put("discountAmount", discountAmount);
                res.put("finalTotal", finalTotal);
            }
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "Đặt hàng thất bại. Vui lòng thử lại sau.");
            e.printStackTrace();
        }

        return res;
    }
}