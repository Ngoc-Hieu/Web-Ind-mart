package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;

public class ProductDto {
    @NotEmpty(message = "The name is required")
    private String name;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate createDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate updateDate;

    private Boolean status = Boolean.TRUE;
    private Boolean isHot = Boolean.FALSE;

    private Integer categoryId;
    private Integer createById;
    private Integer updateById;

    @DecimalMin(value = "0.00", message = "The price must be positive")
    private BigDecimal price = new BigDecimal(0);

    @Min(value = 0, message = "Tỷ lệ giảm giá không được nhỏ hơn 0%")
    @Max(value = 100, message = "Tỷ lệ giảm giá không được lớn hơn 100%")
    private Integer sale = 0;

    private String shortDescription;
    private String detailDescription;
    private String seo;

    private Integer quantity;

    public ProductDto() {
    }

    public ProductDto(@NotEmpty(message = "The name is required") String name, LocalDate createDate,
            LocalDate updateDate, Boolean status, Boolean isHot, Integer categoryId, Integer createById,
            Integer updateById, @DecimalMin(value = "0.00", message = "The price must be positive") BigDecimal price,
            Integer sale, String shortDescription, String detailDescription, String seo, Integer quantity) {
        this.name = name;
        this.createDate = createDate;
        this.updateDate = updateDate;
        this.status = status;
        this.isHot = isHot;
        this.categoryId = categoryId;
        this.createById = createById;
        this.updateById = updateById;
        this.price = price;
        this.sale = sale;
        this.shortDescription = shortDescription;
        this.detailDescription = detailDescription;
        this.seo = seo;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDate createDate) {
        this.createDate = createDate;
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

    public Boolean getIsHot() {
        return isHot;
    }

    public void setIsHot(Boolean isHot) {
        this.isHot = isHot;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getCreateById() {
        return createById;
    }

    public void setCreateById(Integer createById) {
        this.createById = createById;
    }

    public Integer getUpdateById() {
        return updateById;
    }

    public void setUpdateById(Integer updateById) {
        this.updateById = updateById;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getSale() {
        return sale;
    }

    public void setSale(Integer sale) {
        this.sale = sale;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDetailDescription() {
        return detailDescription;
    }

    public void setDetailDescription(String detailDescription) {
        this.detailDescription = detailDescription;
    }

    public String getSeo() {
        return seo;
    }

    public void setSeo(String seo) {
        this.seo = seo;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

}
