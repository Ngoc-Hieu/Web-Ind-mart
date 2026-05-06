package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.util.List;

import org.springframework.stereotype.Service;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Role;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.RoleRepository;

@Service
public class RoleService {
    private RoleRepository rrp;

    public RoleService(RoleRepository rrp) {
        this.rrp = rrp;
    }

    public Role findByName(String name) {
        return rrp.findByName(name);
    }
    public List<Role> findAll() {
        return rrp.findAll();
    }
}
