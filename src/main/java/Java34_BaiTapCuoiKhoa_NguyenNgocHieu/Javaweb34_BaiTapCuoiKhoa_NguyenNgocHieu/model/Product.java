package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.*;

@Entity
@Table(name = "tbl_product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "avatar")
    private String avatar;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "sale")
    private Integer sale;
    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "is_hot")
    private Boolean isHot = Boolean.FALSE;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "create_date")
    private LocalDate createDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "update_date")
    private LocalDate updateDate;

    @Column(name = "short_description", nullable = true)
    private String shortDescription;

    @Column(name = "detail_description", nullable = true)
    private String detailDescription;

    @Column(name = "seo", nullable = true)
    private String seo;

    @Column(name = "status")
    private Boolean status = Boolean.TRUE;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", referencedColumnName = "id")
    private Category category;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "product")
    private List<ProductImage> productImages = new ArrayList<ProductImage>();

    public void addRelationalProductImage(ProductImage productImage) {
        productImages.add(productImage);
        productImage.setProduct(this);
    }

    public void removeRelationalProductImage(ProductImage productImage) {
        productImages.remove(productImage);
        productImage.setProduct(this);
    }

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "create_by", referencedColumnName = "id")
    private User createBy;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "update_by", referencedColumnName = "id")
    private User updateBy;

    public Product() {
    }

    public Product(Integer id, String name, String avatar, BigDecimal price, Integer sale, Integer quantity,
            Boolean isHot, LocalDate createDate, LocalDate updateDate, String shortDescription,
            String detailDescription, String seo, Boolean status, Category category, List<ProductImage> productImages,
            User createBy, User updateBy) {
        this.id = id;
        this.name = name;
        this.avatar = avatar;
        this.price = price;
        this.sale = sale;
        this.quantity = quantity;
        this.isHot = isHot;
        this.createDate = createDate;
        this.updateDate = updateDate;
        this.shortDescription = shortDescription;
        this.detailDescription = detailDescription;
        this.seo = seo;
        this.status = status;
        this.category = category;
        this.productImages = productImages;
        this.createBy = createBy;
        this.updateBy = updateBy;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Boolean getIsHot() {
        return isHot;
    }

    public void setIsHot(Boolean isHot) {
        this.isHot = isHot;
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

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public List<ProductImage> getProductImages() {
        return productImages;
    }

    public void setProductImages(List<ProductImage> productImages) {
        this.productImages = productImages;
    }

    public User getCreateBy() {
        return createBy;
    }

    public void setCreateBy(User createBy) {
        this.createBy = createBy;
    }

    public User getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(User updateBy) {
        this.updateBy = updateBy;
    }

}
