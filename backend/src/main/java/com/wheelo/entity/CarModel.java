package com.wheelo.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="models", uniqueConstraints = @UniqueConstraint(
    name="uq_models_brand_name",
    columnNames={"brand_id", "name"}
))
public class CarModel {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="brand_id")
    private Brand brand;
    @Column(nullable=false,length=120) private String name;
    @Column(nullable=false,unique=true,length=140) private String slug;
    @Column(name="body_type",length=40) private String bodyType;
    @Column(name="launch_year") private Integer launchYear;
    @Column(name="image_status",nullable=false,length=40) private String imageStatus="COMING_SOON";
    @Column(length=80) private String category;
    @Column(name="is_electric",nullable=false) private Boolean isElectric=false;
    @Column(name="indicative_start_price") private Long indicativeStartPrice;
    @Column(name="price_is_approx",nullable=false) private Boolean priceIsApprox=false;
    @Column(name="price_note",length=255) private String priceNote;
    @Column(name="image_url",length=1000) private String imageUrl;
    @OneToMany(mappedBy="model") @JsonIgnore private List<Variant> variants=new ArrayList<>();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Brand getBrand(){return brand;} public void setBrand(Brand brand){this.brand=brand;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getSlug(){return slug;} public void setSlug(String slug){this.slug=slug;}
    public String getBodyType(){return bodyType;} public void setBodyType(String bodyType){this.bodyType=bodyType;}
    public Integer getLaunchYear(){return launchYear;} public void setLaunchYear(Integer launchYear){this.launchYear=launchYear;}
    public String getImageStatus(){return imageStatus;} public void setImageStatus(String imageStatus){this.imageStatus=imageStatus;}
    public String getCategory(){return category;} public void setCategory(String category){this.category=category;}
    public Boolean getIsElectric(){return isElectric;} public void setIsElectric(Boolean isElectric){this.isElectric=isElectric;}
    public Long getIndicativeStartPrice(){return indicativeStartPrice;} public void setIndicativeStartPrice(Long indicativeStartPrice){this.indicativeStartPrice=indicativeStartPrice;}
    public Boolean getPriceIsApprox(){return priceIsApprox;} public void setPriceIsApprox(Boolean priceIsApprox){this.priceIsApprox=priceIsApprox;}
    public String getPriceNote(){return priceNote;} public void setPriceNote(String priceNote){this.priceNote=priceNote;}
    public String getImageUrl(){return imageUrl;} public void setImageUrl(String imageUrl){this.imageUrl=imageUrl;}
    public List<Variant> getVariants(){return variants;} public void setVariants(List<Variant> variants){this.variants=variants;}
}
