package com.cardekho.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="models")
public class CarModel {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="brand_id")
    private Brand brand;
    @Column(nullable=false,length=120) private String name;
    @Column(nullable=false,unique=true,length=140) private String slug;
    @Column(name="body_type",nullable=false,length=40) private String bodyType;
    @Column(name="launch_year",nullable=false) private Integer launchYear;
    @Column(name="image_status",nullable=false,length=40) private String imageStatus="COMING_SOON";
    @OneToMany(mappedBy="model") @JsonIgnore private List<Variant> variants=new ArrayList<>();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Brand getBrand(){return brand;} public void setBrand(Brand brand){this.brand=brand;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getSlug(){return slug;} public void setSlug(String slug){this.slug=slug;}
    public String getBodyType(){return bodyType;} public void setBodyType(String bodyType){this.bodyType=bodyType;}
    public Integer getLaunchYear(){return launchYear;} public void setLaunchYear(Integer launchYear){this.launchYear=launchYear;}
    public String getImageStatus(){return imageStatus;} public void setImageStatus(String imageStatus){this.imageStatus=imageStatus;}
    public List<Variant> getVariants(){return variants;} public void setVariants(List<Variant> variants){this.variants=variants;}
}
