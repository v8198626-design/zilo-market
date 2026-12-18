package com.cardekho.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="variants")
public class Variant {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="model_id")
    private CarModel model;
    @Column(nullable=false,length=120) private String name;
    @Column(nullable=false,unique=true,length=180) private String slug;
    @Column(name="ex_showroom_price",nullable=false) private Long exShowroomPrice;
    @Column(name="fuel_type",nullable=false,length=30) private String fuelType;
    @Column(nullable=false,length=30) private String transmission;
    @Column(name="engine_cc",nullable=false) private Integer engineCc;
    @Column(name="mileage_kmpl",nullable=false,precision=5,scale=2) private BigDecimal mileageKmpl;
    @Column(nullable=false) private Integer seating;
    @Column(name="image_status",nullable=false,length=40) private String imageStatus="COMING_SOON";
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public CarModel getModel(){return model;} public void setModel(CarModel model){this.model=model;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getSlug(){return slug;} public void setSlug(String slug){this.slug=slug;}
    public Long getExShowroomPrice(){return exShowroomPrice;} public void setExShowroomPrice(Long exShowroomPrice){this.exShowroomPrice=exShowroomPrice;}
    public String getFuelType(){return fuelType;} public void setFuelType(String fuelType){this.fuelType=fuelType;}
    public String getTransmission(){return transmission;} public void setTransmission(String transmission){this.transmission=transmission;}
    public Integer getEngineCc(){return engineCc;} public void setEngineCc(Integer engineCc){this.engineCc=engineCc;}
    public BigDecimal getMileageKmpl(){return mileageKmpl;} public void setMileageKmpl(BigDecimal mileageKmpl){this.mileageKmpl=mileageKmpl;}
    public Integer getSeating(){return seating;} public void setSeating(Integer seating){this.seating=seating;}
    public String getImageStatus(){return imageStatus;} public void setImageStatus(String imageStatus){this.imageStatus=imageStatus;}
}
