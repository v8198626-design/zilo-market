package com.cardekho.entity;

import jakarta.persistence.*;

@Entity
@Table(name="cities")
public class City {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false,unique=true,length=80) private String name;
    @Column(name="state_name",nullable=false,length=80) private String stateName;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getStateName(){return stateName;} public void setStateName(String stateName){this.stateName=stateName;}
}
