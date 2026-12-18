package com.cardekho.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="leads")
public class Lead {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=30) private String type;
 @Column(name="full_name",nullable=false,length=100) private String fullName;
 @Column(length=180) private String email;
 @Column(nullable=false,length=20) private String phone;
 @Column(length=80) private String city;
 @Column(name="variant_id") private Long variantId;
 @Column(name="used_car_id") private Long usedCarId;
 @Column(length=2000) private String message;
 @Column(nullable=false,length=30) private String status="NEW";
 @Column(name="dealer_id") private Long dealerId;
 @Column(name="assigned_to") private Long assignedTo;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getType(){return type;} public void setType(String type){this.type=type;}
 public String getFullName(){return fullName;} public void setFullName(String fullName){this.fullName=fullName;}
 public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
 public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
 public String getCity(){return city;} public void setCity(String city){this.city=city;}
 public Long getVariantId(){return variantId;} public void setVariantId(Long variantId){this.variantId=variantId;}
 public Long getUsedCarId(){return usedCarId;} public void setUsedCarId(Long usedCarId){this.usedCarId=usedCarId;}
 public String getMessage(){return message;} public void setMessage(String message){this.message=message;}
 public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
 public Long getDealerId(){return dealerId;} public void setDealerId(Long dealerId){this.dealerId=dealerId;}
 public Long getAssignedTo(){return assignedTo;} public void setAssignedTo(Long assignedTo){this.assignedTo=assignedTo;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
}
