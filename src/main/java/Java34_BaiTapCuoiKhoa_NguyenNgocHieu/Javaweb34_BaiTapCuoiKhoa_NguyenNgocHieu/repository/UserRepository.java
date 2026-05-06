package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.User;

public interface UserRepository extends JpaRepository<User, Integer>, JpaSpecificationExecutor<User> {

        Optional<User> findById(Integer id);

        public User findByUsername(String username);

        Optional<User> findByUsernameAndStatus(String username, Boolean status);

        boolean existsByUsername(String username);

        Optional<User> findByEmail(String email);
       
        boolean existsByUsernameAndIdNot(String username, Integer id);

       
        @Query("SELECT u FROM User u WHERE " +
                        "LOWER(u.username) LIKE LOWER(:search) OR " +
                        "LOWER(u.email) LIKE LOWER(:search) OR " +
                        "LOWER(u.firstName) LIKE LOWER(:search) OR " +
                        "LOWER(u.lastName) LIKE LOWER(:search)")
        Page<User> searchByKeyword(@Param("search") String search, Pageable pageable);

      
        @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE " +
                        "(LOWER(u.username) LIKE LOWER(:search) OR " +
                        "LOWER(u.email) LIKE LOWER(:search) OR " +
                        "LOWER(u.firstName) LIKE LOWER(:search) OR " +
                        "LOWER(u.lastName) LIKE LOWER(:search)) " +
                        "AND r.name = :roleName")
        Page<User> searchByKeywordAndRole(@Param("search") String search,
                        @Param("roleName") String roleName,
                        Pageable pageable);

        @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
        Page<User> findByRole(@Param("roleName") String roleName, Pageable pageable);
}
