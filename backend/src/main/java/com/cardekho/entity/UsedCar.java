package com.cardekho.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="used_cars")
public class UsedCar {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column private Long dealerId;
    @Column(nullable=false,length=180) private String title;
    @Column(nullable=false,unique=true,length=220) private String slug;
    @Column(nullable=false,length=80) private String brand;
    @Column(name="model_name",nullable=false,length=120) private String modelName;
    @Column(name="variant_name",length=120) private String variantName;
    @Column(nullable=false,length=80) private String city;
    @Column(name="manufacture_year",nullable=false) private Integer manufactureYear;
    @Column(nullable=false) private Integer kilometers;
    @Column(name="fuel_type",nullable=false,length=30) private String fuelType;
    @Column(nullable=false,length=30) private String transmission;
    @Column(nullable=false) private Integer owners;
    @Column(nullable=false) private Long price;
    @Column(length=2000) private String description;
    @Column(nullable=false,length=20) private String status="ACTIVE";
    @Column(name="image_status",nullable=false,length=40) private String imageStatus="COMING_SOON";
    @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getDealerId(){return dealerId;} public void setDealerId(Long dealerId){this.dealerId=dealerId;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getSlug(){return slug;} public void setSlug(String slug){this.slug=slug;}
    public String getBrand(){return brand;} public void setBrand(String brand){this.brand=brand;}
    public String getModelName(){return modelName;} public void setModelName(String modelName){this.modelName=modelName;}
    public String getVariantName(){return variantName;} public void setVariantName(String variantName){this.variantName=variantName;}
    public String getCity(){return city;} public void setCity(String city){this.city=city;}
    public Integer getManufactureYear(){return manufactureYear;} public void setManufactureYear(Integer manufactureYear){this.manufactureYear=manufactureYear;}
    public Integer getKilometers(){return kilometers;} public void setKilometers(Integer kilometers){this.kilometers=kilometers;}
    public String getFuelType(){return fuelType;} public void setFuelType(String fuelType){this.fuelType=fuelType;}
    public String getTransmission(){return transmission;} public void setTransmission(String transmission){this.transmission=transmission;}
    public Integer getOwners(){return owners;} public void setOwners(Integer owners){this.owners=owners;}
    public Long getPrice(){return price;} public void setPrice(Long price){this.price=price;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getImageStatus(){return imageStatus;} public void setImageStatus(String imageStatus){this.imageStatus=imageStatus;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
}
