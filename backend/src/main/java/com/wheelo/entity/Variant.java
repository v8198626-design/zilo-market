package com.wheelo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="variants", uniqueConstraints = @UniqueConstraint(
    name="uq_variants_model_name_fuel_transmission",
    columnNames={"model_id", "name", "fuel_type", "transmission"}
))
public class Variant {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="model_id")
    private CarModel model;
    @Column(nullable=false,length=120) private String name;
    @Column(nullable=false,unique=true,length=180) private String slug;
    @Column(name="ex_showroom_price") private Long exShowroomPrice;
    @Column(name="fuel_type",nullable=false,length=30) private String fuelType;
    @Column(nullable=false,length=30) private String transmission;
    @Column(name="engine_cc") private Integer engineCc;
    @Column(name="mileage_kmpl",precision=5,scale=2) private BigDecimal mileageKmpl;
    @Column private Integer seating;
    @Column(name="image_status",nullable=false,length=40) private String imageStatus="COMING_SOON";
    @Column(name="power_bhp",precision=6,scale=2) private BigDecimal powerBhp;
    @Column(name="power_rpm") private Integer powerRpm;
    @Column(name="torque_nm",precision=7,scale=2) private BigDecimal torqueNm;
    @Column(name="torque_rpm") private Integer torqueRpm;
    @Column(length=20) private String drivetrain;
    @Column(name="length_mm") private Integer lengthMm;
    @Column(name="width_mm") private Integer widthMm;
    @Column(name="height_mm") private Integer heightMm;
    @Column(name="fuel_tank_l",precision=6,scale=2) private BigDecimal fuelTankL;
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
    public BigDecimal getPowerBhp(){return powerBhp;} public void setPowerBhp(BigDecimal powerBhp){this.powerBhp=powerBhp;}
    public Integer getPowerRpm(){return powerRpm;} public void setPowerRpm(Integer powerRpm){this.powerRpm=powerRpm;}
    public BigDecimal getTorqueNm(){return torqueNm;} public void setTorqueNm(BigDecimal torqueNm){this.torqueNm=torqueNm;}
    public Integer getTorqueRpm(){return torqueRpm;} public void setTorqueRpm(Integer torqueRpm){this.torqueRpm=torqueRpm;}
    public String getDrivetrain(){return drivetrain;} public void setDrivetrain(String drivetrain){this.drivetrain=drivetrain;}
    public Integer getLengthMm(){return lengthMm;} public void setLengthMm(Integer lengthMm){this.lengthMm=lengthMm;}
    public Integer getWidthMm(){return widthMm;} public void setWidthMm(Integer widthMm){this.widthMm=widthMm;}
    public Integer getHeightMm(){return heightMm;} public void setHeightMm(Integer heightMm){this.heightMm=heightMm;}
    public BigDecimal getFuelTankL(){return fuelTankL;} public void setFuelTankL(BigDecimal fuelTankL){this.fuelTankL=fuelTankL;}
}
