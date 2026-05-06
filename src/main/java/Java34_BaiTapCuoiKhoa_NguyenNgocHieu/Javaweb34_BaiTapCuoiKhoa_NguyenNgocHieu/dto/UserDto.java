package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto;

import java.time.LocalDate;

public class UserDto {
    private String firstname;
    private String lastname;
    private String username;
    private String password;
    private String passwordRetype;
    private String email;
    private String mobile;
    private String address;
    private LocalDate createdDate;
    private LocalDate updateDate;
    private Boolean status = Boolean.TRUE;
    private Integer roleId;

    

    public UserDto() {
    }



    public UserDto(String firstname, String lastname, String username, String password, String passwordRetype,
            String email, String mobile, String address, LocalDate createdDate, LocalDate updateDate, Boolean status,
            Integer roleId) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.username = username;
        this.password = password;
        this.passwordRetype = passwordRetype;
        this.email = email;
        this.mobile = mobile;
        this.address = address;
        this.createdDate = createdDate;
        this.updateDate = updateDate;
        this.status = status;
        this.roleId = roleId;
    }



    public String getFirstname() {
        return firstname;
    }



    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }



    public String getLastname() {
        return lastname;
    }



    public void setLastname(String lastname) {
        this.lastname = lastname;
    }



    public String getUsername() {
        return username;
    }



    public void setUsername(String username) {
        this.username = username;
    }



    public String getPassword() {
        return password;
    }



    public void setPassword(String password) {
        this.password = password;
    }



    public String getPasswordRetype() {
        return passwordRetype;
    }



    public void setPasswordRetype(String passwordRetype) {
        this.passwordRetype = passwordRetype;
    }



    public String getEmail() {
        return email;
    }



    public void setEmail(String email) {
        this.email = email;
    }



    public String getMobile() {
        return mobile;
    }



    public void setMobile(String mobile) {
        this.mobile = mobile;
    }



    public String getAddress() {
        return address;
    }



    public void setAddress(String address) {
        this.address = address;
    }



    public LocalDate getCreatedDate() {
        return createdDate;
    }



    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }



    public LocalDate getUpdateDate() {
        return updateDate;
    }



    public void setUpdateDate(LocalDate updateDate) {
        this.updateDate = updateDate;
    }



    public Boolean getStatus() {
        return status;
    }



    public void setStatus(Boolean status) {
        this.status = status;
    }



    public Integer getRoleId() {
        return roleId;
    }



    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

   
}
