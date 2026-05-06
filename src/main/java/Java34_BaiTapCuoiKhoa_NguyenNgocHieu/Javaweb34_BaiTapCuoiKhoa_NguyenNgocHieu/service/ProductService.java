package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.J34Constant;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.ProductDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Category;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Product;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.ProductImage;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.CategoryRepository;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.ProductRepository;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.UserRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

@Service
public class ProductService implements J34Constant {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;

    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    public boolean existsByName(String name) {
        return productRepository.existsByName(name);
    }

    public boolean existsByNameExceptId(String name, Integer id) {
        return productRepository.findAll().stream()
                .anyMatch(p -> !p.getId().equals(id) && p.getName().equalsIgnoreCase(name.trim()));
    }

    public List<Product> findAllByCategoryId(Integer categoryId) {
        return productRepository.findAllByCategoryId(categoryId);
    }

    public Page<Product> search(String keyword, Pageable pageable) {
        Specification<Product> spec = Specification.where(null);

        spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), true));

        if (keyword != null && !keyword.trim().isEmpty()) {
            spec = spec.and(
                    (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + keyword.trim().toLowerCase() + "%"));
        }

        return productRepository.findAll(spec, pageable);
    }

    private boolean isValidFile(MultipartFile file) {
        return file != null && !file.isEmpty() && file.getOriginalFilename() != null
                && !file.getOriginalFilename().trim().isEmpty();
    }

    private boolean isValidFiles(MultipartFile[] files) {
        return files != null && files.length > 0;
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

    public Product insert(ProductDto dto, MultipartFile avatarFile, MultipartFile[] imageFiles) throws IOException {
        Product product = new Product();

        // Category
        if (dto.getCategoryId() != null && dto.getCategoryId() > 0) {
            product.setCategory(categoryRepository.findById(dto.getCategoryId()).orElse(null));
        }

        product.setName(dto.getName());
        product.setShortDescription(dto.getShortDescription());
        product.setDetailDescription(dto.getDetailDescription());
        product.setSeo(dto.getSeo());
        product.setStatus(dto.getStatus() != null ? dto.getStatus() : false);
        product.setIsHot(dto.getIsHot() != null ? dto.getIsHot() : false);
        product.setCreateDate(dto.getCreateDate());
        product.setUpdateDate(dto.getUpdateDate());

        // Prices
        product.setPrice(dto.getPrice() != null ? dto.getPrice() : BigDecimal.ZERO);
        product.setSale(dto.getSale() != null ? dto.getSale() : 0);
        product.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 0);

        // Users
        if (dto.getCreateById() != null && dto.getCreateById() > 0) {
            product.setCreateBy(userRepository.findById(dto.getCreateById()).orElse(null));
        }
        if (dto.getUpdateById() != null && dto.getUpdateById() > 0) {
            product.setUpdateBy(userRepository.findById(dto.getUpdateById()).orElse(null));
        }

        // Avatar
        if (isValidFile(avatarFile)) {
            String avatarPath = "Product/Avatar/" + avatarFile.getOriginalFilename();
            product.setAvatar(avatarPath);
            saveFile(avatarFile, avatarPath);
        }

        // Images
        if (isValidFiles(imageFiles)) {
            for (MultipartFile imgFile : imageFiles) {
                if (isValidFile(imgFile)) {
                    String imgPath = "Product/Image/" + imgFile.getOriginalFilename();
                    ProductImage productImage = new ProductImage();
                    productImage.setTitle(imgFile.getOriginalFilename());
                    productImage.setPath(imgPath);
                    productImage.setStatus(true);
                    productImage.setCreateDate(LocalDate.now());
                    productImage.setProduct(product);
                    product.addRelationalProductImage(productImage);

                    saveFile(imgFile, imgPath);
                }
            }
        }

        return productRepository.save(product);
    }

    public Product update(Integer id, ProductDto dto, MultipartFile avatarFile, MultipartFile[] imageFiles)
            throws IOException {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null)
            return null;

        // Category
        if (dto.getCategoryId() != null && dto.getCategoryId() > 0) {
            product.setCategory(categoryRepository.findById(dto.getCategoryId()).orElse(null));
        } else {
            product.setCategory(null);
        }

        // Basic fields
        product.setName(dto.getName());
        product.setShortDescription(dto.getShortDescription());
        product.setDetailDescription(dto.getDetailDescription());
        product.setSeo(dto.getSeo());
        product.setStatus(dto.getStatus() != null ? dto.getStatus() : false);
        product.setIsHot(dto.getIsHot() != null ? dto.getIsHot() : false);
        product.setCreateDate(dto.getCreateDate());
        product.setUpdateDate(dto.getUpdateDate());

        // Prices
        product.setPrice(dto.getPrice() != null ? dto.getPrice() : BigDecimal.ZERO);
        product.setSale(dto.getSale() != null ? dto.getSale() : 0);
        product.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 0);

        if (product.getQuantity() <= 0) {
            product.setStatus(false);
        }
        // Users
        if (dto.getCreateById() != null && dto.getCreateById() > 0) {
            product.setCreateBy(userRepository.findById(dto.getCreateById()).orElse(null));
        } else {
            product.setCreateBy(null);
        }
        if (dto.getUpdateById() != null && dto.getUpdateById() > 0) {
            product.setUpdateBy(userRepository.findById(dto.getUpdateById()).orElse(null));
        } else {
            product.setUpdateBy(null);
        }

        // Avatar: xóa cũ nếu có file mới
        if (isValidFile(avatarFile)) {
            if (product.getAvatar() != null) {
                deleteFile(product.getAvatar());
            }
            String avatarPath = "Product/Avatar/" + avatarFile.getOriginalFilename();
            product.setAvatar(avatarPath);
            saveFile(avatarFile, avatarPath);
        }

        // Images: nếu có file mới, xóa toàn bộ ảnh cũ và thêm mới
        if (isValidFiles(imageFiles)) {
            // Xóa ảnh cũ khỏi DB và thư mục
            if (product.getProductImages() != null) {
                for (ProductImage oldImg : product.getProductImages()) {
                    deleteFile(oldImg.getPath());
                }
                product.getProductImages().clear();
            }
            // Thêm ảnh mới
            for (MultipartFile imgFile : imageFiles) {
                if (isValidFile(imgFile)) {
                    String imgPath = "Product/Image/" + imgFile.getOriginalFilename();
                    ProductImage productImage = new ProductImage();
                    productImage.setTitle(imgFile.getOriginalFilename());
                    productImage.setPath(imgPath);
                    productImage.setStatus(true);
                    productImage.setCreateDate(LocalDate.now());
                    productImage.setProduct(product);
                    product.addRelationalProductImage(productImage);

                    saveFile(imgFile, imgPath);
                }
            }
        }

        return productRepository.save(product);
    }

    public Page<Product> search(String keyword, Integer categoryId, Boolean status,
            BigDecimal fromPrice, BigDecimal toPrice,
            LocalDate fromDate, LocalDate toDate,
            Pageable pageable) {

        Specification<Product> spec = Specification.where(null);

        // Keyword
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> {
                query.distinct(true);
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(cb.like(cb.lower(root.get("name")), kw));
                predicates.add(cb.like(cb.lower(root.get("shortDescription")), kw));
                predicates.add(cb.like(cb.lower(root.get("detailDescription")), kw));
                predicates.add(cb.like(cb.lower(root.get("seo")), kw));
                Join<Product, Category> cat = root.join("category", JoinType.LEFT);
                predicates.add(cb.like(cb.lower(cat.get("name")), kw));
                return cb.or(predicates.toArray(new Predicate[0]));
            });
        }

        // Category
        if (categoryId != null && categoryId > 0) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }

        // Status
        if (status != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), status));
        }

        if (fromPrice != null) {
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("price"), fromPrice));
        }
        if (toPrice != null) {
            spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("price"), toPrice));
        }

        if (fromDate != null) {
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("createDate"), fromDate));
        }
        if (toDate != null) {
            spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("createDate"), toDate));
        }

        return productRepository.findAll(spec, pageable);
    }

    // Trang danh mục
    public Page<Product> searchByCategory(Integer categoryId, String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return productRepository.findByCategoryIdAndStatusTrue(categoryId, pageable);
        } else {
            return productRepository.findByCategoryIdAndNameContainingIgnoreCaseAndStatusTrue(
                    categoryId, keyword.trim(), pageable);
        }
    }

  
    public long countTotalProducts() {
        return productRepository.count();
    }

}