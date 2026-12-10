package com.smartspace.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "equipment")
public class Equipment {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "building_id", nullable = false) private UUID buildingId;
    @Column(nullable = false) private String name;
    @Column(name = "equipment_type", nullable = false) private String type;
    @Column(nullable = false) private String status = "AVAILABLE";
    @Column(name = "serial_number") private String serialNumber;
    private String model;
    private String manufacturer;
    private String description;
    @Column(nullable = false) private Integer quantity = 1;
    @Column(name = "available_quantity", nullable = false) private Integer availableQuantity = 1;
    @Column(name = "condition_status", nullable = false) private String condition = "GOOD";
    private String location;
    @Column(name = "image_url") private String imageUrl;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    @PrePersist @PreUpdate void touch() { updatedAt = OffsetDateTime.now(); }
    public UUID getId(){return id;} public UUID getBuildingId(){return buildingId;} public String getName(){return name;}
    public String getType(){return type;} public String getStatus(){return status;} public String getSerialNumber(){return serialNumber;}
    public String getModel(){return model;} public String getManufacturer(){return manufacturer;} public String getDescription(){return description;}
    public Integer getQuantity(){return quantity;} public Integer getAvailableQuantity(){return availableQuantity;} public String getCondition(){return condition;}
    public String getLocation(){return location;} public String getImageUrl(){return imageUrl;} public OffsetDateTime getUpdatedAt(){return updatedAt;}
    public void setBuildingId(UUID v){buildingId=v;} public void setName(String v){name=v;} public void setType(String v){type=v;}
    public void setStatus(String v){status=v;} public void setSerialNumber(String v){serialNumber=v;} public void setModel(String v){model=v;}
    public void setManufacturer(String v){manufacturer=v;} public void setDescription(String v){description=v;} public void setQuantity(Integer v){quantity=v;}
    public void setAvailableQuantity(Integer v){availableQuantity=v;} public void setCondition(String v){condition=v;} public void setLocation(String v){location=v;}
    public void setImageUrl(String v){imageUrl=v;}
}
