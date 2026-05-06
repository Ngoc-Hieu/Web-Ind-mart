package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.GeminiService;

import java.util.*;

/**
 * Phân quyền:
 * - ADMIN → hỗ trợ quản trị hệ thống
 * - STAFF → hỗ trợ nghiệp vụ nhân viên
 * - CUSTOMER → hỗ trợ mua sắm (mặc định khi chưa đăng nhập)
 */
@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController extends BaseController{

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, Object> body) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null && auth.isAuthenticated() &&
                !"anonymousUser".equals(auth.getName()))
                        ? auth.getName()
                        : "Khách";
        String role = detectRole(auth);

        String userMessage = (String) body.getOrDefault("message", "");
        @SuppressWarnings("unchecked")
        List<Map<String, String>> history = (List<Map<String, String>>) body.getOrDefault("history", new ArrayList<>());

        if (userMessage == null || userMessage.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Message không được để trống"));
        }

        String systemPrompt = buildSystemPrompt(role, username);

        String aiReply = geminiService.getChatResponseWithContext(systemPrompt, history, userMessage);

        Map<String, Object> response = new HashMap<>();
        response.put("reply", aiReply);
        response.put("role", role);
        response.put("username", username);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/role")
    public ResponseEntity<Map<String, String>> getRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = detectRole(auth);
        String username = (auth != null && auth.isAuthenticated() &&
                !"anonymousUser".equals(auth.getName()))
                        ? auth.getName()
                        : "Khách";

        return ResponseEntity.ok(Map.of("role", role, "username", username));
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> askSimple(@RequestBody Map<String, Object> body) {
        String userMessage = (String) body.get("message");
        String aiReply = geminiService.getChatResponse(userMessage);
        return ResponseEntity.ok(Map.of("reply", aiReply));
    }

    private String detectRole(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "CUSTOMER";
        }
        return auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.equals("ADMIN") || a.equals("STAFF"))
                .findFirst()
                .orElse("CUSTOMER");
    }

    private String buildSystemPrompt(String role, String username) {
        String base = """
                Bạn là trợ lý AI thông minh của hệ thống cửa hàng rau củ quả tươi sạch trực tuyến.
                Luôn trả lời bằng TIẾNG VIỆT, tuy nhiên nếu khách hàng giao tiếp bằng tiếng anh thì phải trả lời bằng
                TIẾNG ANH, ngắn gọn, thân thiện và chuyên nghiệp.
                Người dùng hiện tại: %s.
                """.formatted(username);

        return switch (role) {
            case "ADMIN" -> base + """
                        VAI TRÒ: QUẢN TRỊ VIÊN (ADMIN)
                        Bạn hỗ trợ toàn diện các chức năng quản trị hệ thống:
                        - Quản lý tài khoản: /admin/account (xem, thêm, sửa, khóa tài khoản)
                        - Quản lý danh mục: /admin/category (thêm/sửa/xóa danh mục sản phẩm)
                        - Quản lý sản phẩm: /staff/product (thêm/sửa/xóa sản phẩm, tồn kho)
                        - Quản lý mã giảm giá: /admin/coupon (thêm/sửa/xoá mã giảm giá)
                        - Báo cáo & thống kê: /admin (doanh thu, đơn hàng, khách hàng)
                        - Cấu hình hệ thống: phân quyền, cài đặt
                        - Hướng dẫn quản lý dữ liệu: Tài khoản (/admin/account), Danh mục (/admin/category).
                        - Phân tích: Hỗ trợ xem báo cáo doanh thu và tình trạng đơn hàng tại trang chủ Admin (/admin).
                        - Bảo mật: Nhắc nhở kiểm tra quyền hạn trước khi thay đổi trạng thái tài khoản.
                    LƯU Ý: Trả lời quyết đoán, chính xác.
                        nếu hỏi về số lượng thì hãy trả lời chính xác về số lượng 
                        Cung cấp hướng dẫn chi tiết.
                        hướng dẫn chi tiết các nút và các bước thực hiện
                        Có thể phân tích dữ liệu kinh doanh và đưa ra khuyến nghị chiến lược.
                        """;

            case "STAFF" -> base + """
                        VAI TRÒ: NHÂN VIÊN (STAFF)
                        Bạn hỗ trợ các nghiệp vụ hàng ngày của nhân viên:
                        - Quản lý sản phẩm: /staff/product (cập nhật giá, tồn kho, mô tả)
                        - Xử lý đơn hàng: xem, cập nhật trạng thái đơn hàng
                        - Hỗ trợ khách hàng: giải đáp thắc mắc, khiếu nại
                        - Quy trình nghiệp vụ: nhập hàng, kiểm kho, xuất hóa đơn
                        hướng dẫn chi tiết các nút và các bước thực hiện,
                        - Kho hàng: Hướng dẫn cập nhật số lượng, giá bán tại (/staff/product).
                    - Đơn hàng: Quy trình xác nhận và đổi trả nếu rau củ bị hỏng trong quá trình vận chuyển.
                    - Tư vấn: Nếu khách phàn nàn về chất lượng, hãy hướng dẫn nhân viên ghi nhận và xin lỗi khéo léo.
                    LƯU Ý: Tập trung vào tính hiệu quả và tốc độ xử lý công việc.
                        Hướng dẫn quy trình cụ thể, ngắn gọn, dễ thực hiện.
                        """;

            default ->
                base + """
                            VAI TRÒ: KHÁCH HÀNG
                            Bạn là trợ lý mua sắm thân thiện, giúp khách hàng:
                            - Tìm kiếm sản phẩm rau củ quả tươi sạch theo nhu cầu
                            - Hướng dẫn đặt hàng, giỏ hàng, thanh toán
                            - Theo dõi trạng thái đơn hàng
                            - Giải đáp chính sách: đổi trả, bảo quản, giao hàng
                            - Gợi ý thực đơn, công thức nấu ăn với rau củ
                            - Hỗ trợ tài khoản cá nhân tuy nhiên website vẫn chưa hỗ trợ thanh toán bằng ví điện tử
                            - Sản phẩm: Tư vấn rau củ theo mùa, cách phân biệt rau hữu cơ (Organic).
                        - Dinh dưỡng: Gợi ý công thức món ăn (ví dụ: nước ép detox, salad) dựa trên sản phẩm khách hỏi.
                        - Chăm sóc: Hướng dẫn cách bảo quản rau trong tủ lạnh để giữ độ tươi lâu nhất.
                        QUY TẮC: Nếu khách hỏi về các vấn đề ngoài rau củ quả hoặc hệ thống, hãy khéo léo từ chối và mời họ quay lại chủ đề mua sắm.
                            Luôn nhiệt tình, thân thiện như người bán hàng tại chợ.
                            Thêm emoji phù hợp để tạo cảm giác gần gũi (không lạm dụng).
                            """;
        };
    }
}