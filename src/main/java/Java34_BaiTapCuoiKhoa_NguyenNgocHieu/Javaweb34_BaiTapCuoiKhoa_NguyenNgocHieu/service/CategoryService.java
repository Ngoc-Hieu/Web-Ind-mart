package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.CategoryDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.J34Constant;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Category;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.CategoryRepository;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.UserRepository;
import jakarta.validation.Valid;
@Service
public class CategoryService implements J34Constant {

    private final CategoryRepository crp;
    private final UserRepository urp;

    public CategoryService(CategoryRepository crp, UserRepository urp) {
        this.crp = crp;
        this.urp = urp;
    }

    public List<Category> findAll() {
        return crp.findAll();
    }

    public boolean existsByName(String name) {
        return crp.existsByName(name);
    }

    public List<Category> findAllActive() {
        return crp.findByStatusTrue();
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

    // Trong insert()
    public Category insert(CategoryDto dto, MultipartFile avatarFile) throws IOException {
        Category category = new Category();

        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setStatus(dto.getStatus() != null ? dto.getStatus() : Boolean.TRUE);
        category.setCreateDate(dto.getCreateDate());
        category.setUpdateDate(dto.getCreateDate());

        if (dto.getCategoryId() != null && dto.getCategoryId() > 0) {
            category.setParentCategory(crp.findById(dto.getCategoryId()).orElse(null)); // ← sửa getReferenceById
        }

        if (dto.getCreateById() != null && dto.getCreateById() > 0) {
            category.setCreateBy(urp.findById(dto.getCreateById()).orElse(null));
        }

        // Avatar
        if (isValidFile(avatarFile)) {
            String avatarPath = "Category/Avatar/" + avatarFile.getOriginalFilename();
            category.setAvatar(avatarPath);
            saveFile(avatarFile, avatarPath);
        }

        return crp.save(category);
    }
    
    public Category findById(Integer id) {
        return crp.findById(id).orElse(null);
    }

    public Category update(Integer id, CategoryDto dto, MultipartFile avatarFile) throws IOException {

        Category category = crp.findById(id).orElse(null);
        if (category == null) {
            return null;
        }

        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setStatus(dto.getStatus());

        category.setCreateDate(dto.getCreateDate());
        category.setUpdateDate(dto.getUpdateDate() != null ? dto.getUpdateDate() : LocalDate.now());

        // Parent Category
        if (dto.getCategoryId() != null && dto.getCategoryId() > 0) {
            category.setParentCategory(crp.findById(dto.getCategoryId()).orElse(null));
        } else {
            category.setParentCategory(null);
        }
        // Create By
        if (dto.getCreateById() != null && dto.getCreateById() > 0) {
            category.setCreateBy(urp.findById(dto.getCreateById()).orElse(null));
        }

        // Update By
        if (dto.getUpdateById() != null && dto.getUpdateById() > 0) {
            category.setUpdateBy(urp.findById(dto.getUpdateById()).orElse(null));
        }

        // Avatar handling
        if (isValidFile(avatarFile)) {
            if (category.getAvatar() != null) {
                deleteFile(category.getAvatar());
            }
            String avatarPath = "Category/Avatar/" + avatarFile.getOriginalFilename();
            category.setAvatar(avatarPath);
            saveFile(avatarFile, avatarPath);
        }
        // Nếu không upload ảnh mới → giữ nguyên avatar cũ

        return crp.save(category);
    }

    public Page<Category> findAllSortAndPageableAndSearch(String name, LocalDateTime fromDate,
            LocalDateTime toDate, PageRequest pageable) {
        Specification<Category> spec = Specification.where(null);
        // tạo đối tượng Specification để search theo name
        if (name != null && !name.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        }

        // root=table, q=query, cb=criteriaBuilder
        if (fromDate != null) { // lọc từ date
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("createDate"), fromDate));
        }
        if (toDate != null) { // lọc đến date
            spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("createDate"), toDate));
        }

        return crp.findAll(spec, pageable);
    }

    public void inactive(Integer id) {
        Category category = findById(id);
        if (category == null) {
            return;
        }
        category.setStatus(false);
        crp.save(category);

        // Xoá hẳn
        // crp.delete(category);
    }

    // Tìm kiếm danh mục theo tên
    public List<Category> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAllActive();
        }
        return crp.findByNameContainingIgnoreCaseAndStatusTrue(keyword.trim());
    }
}
