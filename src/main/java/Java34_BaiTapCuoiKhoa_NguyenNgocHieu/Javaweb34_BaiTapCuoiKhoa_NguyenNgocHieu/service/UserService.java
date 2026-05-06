package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import jakarta.persistence.criteria.Join;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.J34Constant;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.UserDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Role;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.RoleRepository;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.UserRepository;

@Service
public class UserService implements J34Constant {

    private final UserRepository urp;

    private final RoleRepository roleRepository;

    public UserService(UserRepository urp, RoleRepository roleRepository) {
        this.urp = urp;
        this.roleRepository = roleRepository;
    }

    public List<User> findAll() {
        return urp.findAll();
    }

    public User findById(int id) {
        return urp.findById(id).orElse(null);
    }

    public User findByUsername(String username) {
        return urp.findByUsername(username);
    }

    public User findByUsernameAndStatus(String username, boolean status) {
        return urp.findByUsernameAndStatus(username, status)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    public User create(User user) {
        return urp.save(user);
    }

    public Page<User> searchUsers(String keyword,
            Integer roleId,
            LocalDate fromDate,
            LocalDate toDate,
            Pageable pageable) {

        Specification<User> spec = Specification.where(null);

        // 1. Tìm theo từ khóa (firstName, lastName, username, email)
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchTerm = "%" + keyword.toLowerCase().trim() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("firstName")), searchTerm),
                    cb.like(cb.lower(root.get("lastName")), searchTerm),
                    cb.like(cb.lower(root.get("username")), searchTerm),
                    cb.like(cb.lower(root.get("email")), searchTerm)));
        }

        // 2. Lọc theo Role (nếu có roleId)
        if (roleId != null && roleId > 0) {
            spec = spec.and((root, query, cb) -> {
                Join<User, Role> roleJoin = root.join("roles");
                return cb.equal(roleJoin.get("id"), roleId);
            });
        }

        // 3. Lọc theo ngày tạo từ
        if (fromDate != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createDate"), fromDate));
        }

        // 4. Lọc theo ngày tạo đến
        if (toDate != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("createDate"), toDate));
        }

        return urp.findAll(spec, pageable);
    }

    public List<Role> findAllRoles() {
        return roleRepository.findAll();
    }

    public boolean existsByUsername(String username) {
        return urp.existsByUsername(username);
    }

    public boolean existsByUsernameExceptId(String username, Integer excludeId) {
        if (excludeId == null) {
            return existsByUsername(username);
        }
        return urp.existsByUsernameAndIdNot(username, excludeId);
    }

    // ---------- Helper file ----------
    private boolean isValidFile(MultipartFile file) {
        return file != null && !file.isEmpty() && file.getOriginalFilename() != null
                && !file.getOriginalFilename().trim().isEmpty();
    }

    private void saveFile(MultipartFile file, String relativePath) throws IOException {
        File dest = new File(FOLDER_PATH + relativePath);
        dest.getParentFile().mkdirs();
        file.transferTo(dest);
    }

    private void deleteFile(String relativePath) {
        if (relativePath != null) {
            File file = new File(FOLDER_PATH + relativePath);
            if (file.exists()) {
                file.delete();
            }
        }
    }

    @Autowired
    private UploadService uploadService;

    public User insert(UserDto userDto, MultipartFile avatarFile) throws IOException {
        User user = new User();
        user.setFirstName(userDto.getFirstname());
        user.setLastName(userDto.getLastname());
        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setMobile(userDto.getMobile());
        user.setPassword(new BCryptPasswordEncoder(4).encode(userDto.getPassword()));
        user.setCreatedDate(LocalDate.now());
        user.setStatus(userDto.getStatus() != null ? userDto.getStatus() : false);
        if (userDto.getRoleId() != null && userDto.getRoleId() > 0) {
            Role role = roleRepository.findById(userDto.getRoleId()).orElse(null);
            if (role != null) {
                user.addRelationalUserRole(role);
            }
        }

        // Avatar
        // Avatar
        if (isValidFile(avatarFile)) {
            try {
                String avatarPath = uploadService.saveAvatar(avatarFile);
                if (avatarPath != null) {
                    user.setAvatar(avatarPath);
                }
            } catch (IOException e) {
                e.printStackTrace();
                // Có thể throw hoặc log lỗi, nhưng vẫn cho lưu user
            }
        }

        return urp.save(user);
    }

    public User update(Integer id, UserDto dto, MultipartFile avatarFile) {
        User user = urp.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với id: " + id));

        // Cập nhật thông tin
        user.setFirstName(dto.getFirstname());
        user.setLastName(dto.getLastname());
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setMobile(dto.getMobile());
        user.setAddress(dto.getAddress());
        user.setUpdatedDate(LocalDate.now());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : user.getStatus());

        // Cập nhật Role (xóa role cũ trước khi thêm role mới)
        if (dto.getRoleId() != null && dto.getRoleId() > 0) {
            Role newRole = roleRepository.findById(dto.getRoleId()).orElse(null);
            if (newRole != null) {
                user.getRoles().clear(); // Xóa tất cả role cũ
                user.addRelationalUserRole(newRole);
            }
        }

        // Cập nhật Password (chỉ khi có nhập mật khẩu mới)
        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            user.setPassword(new BCryptPasswordEncoder(4).encode(dto.getPassword().trim()));
        }

        // Xử lý Avatar
        if (isValidFile(avatarFile)) {
            try {
                String avatarPath = uploadService.saveAvatar(avatarFile);
                if (avatarPath != null) {
                    user.setAvatar(avatarPath);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return urp.save(user);
    }

    public void inactive(Integer id) {
        User user = findById(id);
        if (user == null)
            return;
        user.setStatus(false);
        urp.save(user);
    }

    public User findByEmail(String email) {
        return urp.findByEmail(email).orElse(null);
    }

    public void resetPassword(String email, String newPassword) {
        User user = findByEmail(email);
        if (user != null) {
            user.setPassword(new BCryptPasswordEncoder(4).encode(newPassword));
            user.setUpdatedDate(LocalDate.now());
            urp.save(user);
        } else {
            throw new RuntimeException("Không tìm thấy tài khoản với email này!");
        }
    }

   
    public long countTotalUsers() {
        return urp.count();
    }
}
