package com.cardekho.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column private Long dealerId, variantId, usedCarId;
 @Column(name="customer_name",nullable=false,length=100) private String customerName;
 @Column(nullable=false,length=20) private String phone;
 @Column(nullable=false) private Long amount;
 @Column(nullable=false,length=30) private String status="PENDING";
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public Long getDealerId(){return dealerId;} public void setDealerId(Long dealerId){this.dealerId=dealerId;}
 public Long getVariantId(){return variantId;} public void setVariantId(Long variantId){this.variantId=variantId;}
 public Long getUsedCarId(){return usedCarId;} public void setUsedCarId(Long usedCarId){this.usedCarId=usedCarId;}
 public String getCustomerName(){return customerName;} public void setCustomerName(String customerName){this.customerName=customerName;}
 public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
 public Long getAmount(){return amount;} public void setAmount(Long amount){this.amount=amount;}
 public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
}
