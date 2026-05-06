package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Category;

public interface CategoryRepository
        extends JpaRepository<Category, Integer>,
        JpaSpecificationExecutor<Category> {

    public Boolean existsByName(String name);

    public Optional<Category> findById(Integer id);

    public List<Category> findByStatusTrue();

    List<Category> findByNameContainingIgnoreCaseAndStatusTrue(String name);

    List<Category> findByNameContainingIgnoreCase(String name);
}