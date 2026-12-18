package com.cardekho.entity;
import jakarta.persistence.*;
@Entity @Table(name="plans")
public class Plan {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=80) private String name;
 @Column(name="monthly_price",nullable=false) private Long monthlyPrice;
 @Column(name="listing_limit",nullable=false) private Integer listingLimit;
 @Column(name="lead_limit",nullable=false) private Integer leadLimit;
 @Column(nullable=false,length=1000) private String features;
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getName(){return name;} public void setName(String name){this.name=name;}
 public Long getMonthlyPrice(){return monthlyPrice;} public void setMonthlyPrice(Long monthlyPrice){this.monthlyPrice=monthlyPrice;}
 public Integer getListingLimit(){return listingLimit;} public void setListingLimit(Integer listingLimit){this.listingLimit=listingLimit;}
 public Integer getLeadLimit(){return leadLimit;} public void setLeadLimit(Integer leadLimit){this.leadLimit=leadLimit;}
 public String getFeatures(){return features;} public void setFeatures(String features){this.features=features;}
}
