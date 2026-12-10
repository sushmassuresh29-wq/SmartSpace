package com.smartspace.entity;
import jakarta.persistence.*; import java.time.OffsetDateTime; import java.util.UUID;
@Entity @Table(name="bookings") public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="room_id",nullable=false) private UUID roomId; @Column(name="user_id",nullable=false) private UUID userId;
 @Column(name="start_time",nullable=false) private OffsetDateTime startTime; @Column(name="end_time",nullable=false) private OffsetDateTime endTime;
 private String purpose; private Integer attendees; private String status; @Column(name="recurrence_group_id") private UUID recurrenceGroupId; @Column(name="recurrence_index") private Integer recurrenceIndex; @Column(name="rejection_reason") private String rejectionReason;
 public UUID getId(){return id;} public UUID getRoomId(){return roomId;} public UUID getUserId(){return userId;} public OffsetDateTime getStartTime(){return startTime;} public OffsetDateTime getEndTime(){return endTime;} public String getPurpose(){return purpose;} public Integer getAttendees(){return attendees;} public String getStatus(){return status;} public String getRejectionReason(){return rejectionReason;} public UUID getRecurrenceGroupId(){return recurrenceGroupId;} public Integer getRecurrenceIndex(){return recurrenceIndex;}
 public void setRoomId(UUID v){roomId=v;} public void setUserId(UUID v){userId=v;} public void setStartTime(OffsetDateTime v){startTime=v;} public void setEndTime(OffsetDateTime v){endTime=v;} public void setPurpose(String v){purpose=v;} public void setAttendees(Integer v){attendees=v;} public void setStatus(String v){status=v;} public void setRejectionReason(String v){rejectionReason=v;} public void setRecurrenceGroupId(UUID v){recurrenceGroupId=v;} public void setRecurrenceIndex(Integer v){recurrenceIndex=v;}
}
