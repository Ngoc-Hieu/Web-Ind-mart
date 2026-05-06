package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Đăng ký free tại: https://console.groq.com
 * Free tier: 14,400 req/ngày, 30 req/phút
 */
@Service
public class GeminiService {

    @Value("${groq.api.key}")
    private String apiKey;

    
    @Value("${groq.model:llama-3.3-70b-versatile}")
    private String model;

    private static final String GROQ_URL =
        "https://api.groq.com/openai/v1/chat/completions";

   
    public String getChatResponse(String prompt) {
        return getChatResponseWithContext(null, new ArrayList<>(), prompt);
    }

    
    public String getChatResponseWithContext(String systemInstruction,
                                              List<Map<String, String>> history,
                                              String userMessage) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // Build messages array (OpenAI format)
            List<Map<String, String>> messages = new ArrayList<>();

            // System message
            if (systemInstruction != null && !systemInstruction.isBlank()) {
                messages.add(Map.of("role", "system", "content", systemInstruction));
            }

            // Lịch sử (giới hạn 20 tin gần nhất)
            if (history != null) {
                int start = Math.max(0, history.size() - 20);
                for (int i = start; i < history.size(); i++) {
                    Map<String, String> h = history.get(i);
                    // Groq dùng "assistant" thay vì "model"
                    String role = "model".equals(h.get("role")) ? "assistant" : "user";
                    messages.add(Map.of("role", role, "content", h.getOrDefault("text", "")));
                }
            }

        
            messages.add(Map.of("role", "user", "content", userMessage));

           
            Map<String, Object> body = new HashMap<>();
            body.put("model",       model);
            body.put("messages",    messages);
            body.put("max_tokens",  1024);
            body.put("temperature", 0.75);

            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);   

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response =
                restTemplate.postForEntity(GROQ_URL, entity, Map.class);

            if (response.getBody() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices =
                    (List<Map<String, Object>>) response.getBody().get("choices");

                if (choices != null && !choices.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> msg =
                        (Map<String, Object>) choices.get(0).get("message");
                    if (msg != null) {
                        return msg.get("content").toString();
                    }
                }
            }
            return "Xin lỗi, AI không phản hồi. Vui lòng thử lại.";

        } catch (Exception e) {
            System.err.println("[GeminiService/Groq] Lỗi: " + e.getMessage());
            return "Đã xảy ra lỗi: " + e.getMessage();
        }
    }
}