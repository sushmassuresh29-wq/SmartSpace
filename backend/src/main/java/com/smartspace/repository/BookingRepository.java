package com.smartspace.repository;
import com.smartspace.entity.Booking; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.time.OffsetDateTime; import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,UUID> {
 @Query("select b from Booking b where b.roomId=:room and b.status in ('PENDING','CONFIRMED') and b.startTime < :end and b.endTime > :start") List<Booking> conflicts(@Param("room") UUID room,@Param("start") OffsetDateTime start,@Param("end") OffsetDateTime end);
 List<Booking> findByUserIdOrderByStartTimeDesc(UUID userId);
 @Query("select count(b) from Booking b where b.startTime >= :from and b.startTime <= :to and b.status in ('PENDING','CONFIRMED','COMPLETED')") long countBetween(@Param("from") OffsetDateTime from,@Param("to") OffsetDateTime to);
}
