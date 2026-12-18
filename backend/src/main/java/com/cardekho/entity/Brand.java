package com.cardekho.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "brands")
public class Brand {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false,unique=true,length=80)
    private String name;
    @Column(nullable=false,unique=true,length=100)
    private String slug;
    @OneToMany(mappedBy="brand")
    @JsonIgnore
    private List<CarModel> models = new ArrayList<>();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getSlug(){return slug;} public void setSlug(String slug){this.slug=slug;}
    public List<CarModel> getModels(){return models;} public void setModels(List<CarModel> models){this.models=models;}
}
