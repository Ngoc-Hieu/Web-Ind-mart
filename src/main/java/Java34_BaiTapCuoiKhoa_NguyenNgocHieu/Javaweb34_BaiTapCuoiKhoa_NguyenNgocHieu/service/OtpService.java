package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class OtpService {
    private final Map<String, String> otpCache = new ConcurrentHashMap<>();

    public OtpService() {
    }

    public String generateAndStoreOtp(String email){
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpCache.put(email, otp);
        return otp;
    }
    public boolean validateOtp(String email, String otp){
        if(otp != null && otp.equals(otpCache.get(email))){
            otpCache.remove(email);
            return true;
        }
        return false;
    }
    
}
