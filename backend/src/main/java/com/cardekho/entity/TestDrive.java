package com.cardekho.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="test_drives")
public class TestDrive {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column private Long leadId, dealerId, variantId, usedCarId;
 @Column(name="customer_name",nullable=false,length=100) private String customerName;
 @Column(nullable=false,length=20) private String phone;
 @Column(nullable=false,length=80) private String city;
 @Column(name="scheduled_at",nullable=false) private Instant scheduledAt;
 @Column(nullable=false,length=30) private String status="REQUESTED";
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public Long getLeadId(){return leadId;} public void setLeadId(Long leadId){this.leadId=leadId;}
 public Long getDealerId(){return dealerId;} public void setDealerId(Long dealerId){this.dealerId=dealerId;}
 public Long getVariantId(){return variantId;} public void setVariantId(Long variantId){this.variantId=variantId;}
 public Long getUsedCarId(){return usedCarId;} public void setUsedCarId(Long usedCarId){this.usedCarId=usedCarId;}
 public String getCustomerName(){return customerName;} public void setCustomerName(String customerName){this.customerName=customerName;}
 public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
 public String getCity(){return city;} public void setCity(String city){this.city=city;}
 public Instant getScheduledAt(){return scheduledAt;} public void setScheduledAt(Instant scheduledAt){this.scheduledAt=scheduledAt;}
 public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
}
