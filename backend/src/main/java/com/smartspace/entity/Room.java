package com.smartspace.entity;
import jakarta.persistence.*; import java.util.*;
@Entity @Table(name="rooms") public class Room {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(nullable=false,unique=true) private String name;
 @Column(name="room_type",nullable=false) private String type;
 private Integer capacity; private Integer floor; private String status;
 @Column(name="building_id") private UUID buildingId;
 private Double latitude; private Double longitude;
 @Column(columnDefinition="text[]") private String[] features;
 public UUID getId(){return id;} public String getName(){return name;} public String getType(){return type;} public Integer getCapacity(){return capacity;} public Integer getFloor(){return floor;} public String getStatus(){return status;} public UUID getBuildingId(){return buildingId;} public Double getLatitude(){return latitude;} public Double getLongitude(){return longitude;} public String[] getFeatures(){return features;}
 public void setName(String v){name=v;} public void setType(String v){type=v;} public void setCapacity(Integer v){capacity=v;} public void setFloor(Integer v){floor=v;} public void setStatus(String v){status=v;} public void setBuildingId(UUID v){buildingId=v;} public void setLatitude(Double v){latitude=v;} public void setLongitude(Double v){longitude=v;} public void setFeatures(String[] v){features=v;}
}
