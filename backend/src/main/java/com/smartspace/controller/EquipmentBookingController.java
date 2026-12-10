package com.smartspace.controller;

import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/equipment-bookings")
public class EquipmentBookingController {
    private final JdbcTemplate jdbc;
    private final SimpMessagingTemplate ws;
    public EquipmentBookingController(JdbcTemplate jdbc, SimpMessagingTemplate ws) { this.jdbc = jdbc; this.ws = ws; }

    public record CreateRequest(UUID equipmentId, OffsetDateTime startTime, OffsetDateTime endTime, Integer quantity, String purpose) {}
    public record Decision(Boolean approved, String reason) {}

    @GetMapping("/mine")
    public List<Map<String,Object>> mine(org.springframework.security.core.Authentication auth) {
        return jdbc.queryForList("""
            select eb.id, eb.equipment_id as \"equipmentId\", e.name as \"equipmentName\", e.equipment_type as category,
                   eb.start_time as \"startTime\", eb.end_time as \"endTime\", eb.quantity, eb.purpose, eb.status, eb.rejection_reason as \"rejectionReason\"
            from equipment_bookings eb join equipment e on e.id=eb.equipment_id
            where eb.user_id=? order by eb.start_time desc
            """, UUID.fromString(auth.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FACILITY_MANAGER')")
    public List<Map<String,Object>> all() {
        return jdbc.queryForList("""
            select eb.id, eb.equipment_id as \"equipmentId\", e.name as \"equipmentName\", eb.user_id as \"userId\",
                   u.name as \"userName\", e.equipment_type as category, eb.start_time as \"startTime\",
                   eb.end_time as \"endTime\", eb.quantity, eb.purpose, eb.status, eb.rejection_reason as \"rejectionReason\"
            from equipment_bookings eb join equipment e on e.id=eb.equipment_id join users u on u.id=eb.user_id
            order by eb.start_time desc
            """);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@RequestBody CreateRequest x, org.springframework.security.core.Authentication auth) {
        if (x == null || x.equipmentId()==null || x.startTime()==null || x.endTime()==null || !x.endTime().isAfter(x.startTime()) || x.quantity()==null || x.quantity()<1 || x.quantity()>1000 || x.purpose()==null || x.purpose().isBlank())
            return ResponseEntity.badRequest().body(Map.of("message", "Enter equipment, valid pickup and return times, quantity and purpose."));
        var equipment = jdbc.query("select id, name, available_quantity, status from equipment where id=? for update", (rs,n)->Map.of("id",rs.getObject("id"),"name",rs.getString("name"),"available",rs.getInt("available_quantity"),"status",rs.getString("status")), x.equipmentId()).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Equipment not found"));
        if (!"AVAILABLE".equalsIgnoreCase(String.valueOf(equipment.get("status"))) && ((Number)equipment.get("available")).intValue()==0)
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","This equipment is not currently available."));
        int baseAvailable=((Number)equipment.get("available")).intValue();
        Integer reserved=jdbc.queryForObject("select coalesce(sum(quantity),0) from equipment_bookings where equipment_id=? and status in ('PENDING','CONFIRMED','ISSUED') and start_time < ? and end_time > ?",Integer.class,x.equipmentId(),x.endTime(),x.startTime());
        int remaining=Math.max(0,baseAvailable-(reserved==null?0:reserved));
        if(x.quantity()>remaining) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Only "+remaining+" unit(s) are available for the selected dates."));
        boolean manager=auth.getAuthorities().stream().anyMatch(a->Set.of("ROLE_ADMIN","ROLE_FACILITY_MANAGER").contains(a.getAuthority()));
        String status=manager?"CONFIRMED":"PENDING";
        UUID id=UUID.randomUUID();
        jdbc.update("insert into equipment_bookings(id,equipment_id,user_id,start_time,end_time,status,quantity,purpose) values(?,?,?,?,?,?,?,?)",id,x.equipmentId(),UUID.fromString(auth.getName()),x.startTime(),x.endTime(),status,x.quantity(),x.purpose().trim());
        publish("EQUIPMENT_BOOKING_CREATED");
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id",id,"equipmentId",x.equipmentId(),"equipmentName",equipment.get("name"),"startTime",x.startTime(),"endTime",x.endTime(),"quantity",x.quantity(),"purpose",x.purpose().trim(),"status",status));
    }

    @PatchMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('ADMIN','FACILITY_MANAGER')")
    @Transactional
    public ResponseEntity<?> decide(@PathVariable UUID id, @RequestBody Decision decision) {
        var rows=jdbc.queryForList("select id,status from equipment_bookings where id=? for update",id);
        if(rows.isEmpty()) return ResponseEntity.notFound().build();
        if(!"PENDING".equals(rows.get(0).get("status"))) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Only pending equipment requests can be reviewed."));
        if(decision==null||decision.approved()==null) return ResponseEntity.badRequest().body(Map.of("message","Choose approve or reject."));
        String status=decision.approved()?"CONFIRMED":"REJECTED";
        jdbc.update("update equipment_bookings set status=?, rejection_reason=? where id=?",status,decision.approved()?null:(decision.reason()==null||decision.reason().isBlank()?"Not approved":decision.reason().trim()),id);
        publish("EQUIPMENT_BOOKING_REVIEWED");
        return ResponseEntity.ok(Map.of("id",id,"status",status));
    }

    @PatchMapping("/{id}/handover")
    @PreAuthorize("hasAnyRole('ADMIN','FACILITY_MANAGER')")
    @Transactional
    public ResponseEntity<?> handover(@PathVariable UUID id, @RequestBody Map<String,String> body) {
        String next=body==null?null:body.get("status");
        if(!Set.of("ISSUED","RETURNED").contains(next)) return ResponseEntity.badRequest().body(Map.of("message","Choose ISSUED or RETURNED."));
        String expected="ISSUED".equals(next)?"CONFIRMED":"ISSUED";
        int changed=jdbc.update("update equipment_bookings set status=? where id=? and status=?",next,id,expected);
        if(changed==0) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","This equipment booking cannot be updated to that status."));
        publish("EQUIPMENT_HANDOVER_UPDATED");
        return ResponseEntity.ok(Map.of("id",id,"status",next));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> cancel(@PathVariable UUID id, org.springframework.security.core.Authentication auth) {
        var rows=jdbc.queryForList("select user_id,status from equipment_bookings where id=? for update",id);
        if(rows.isEmpty()) return ResponseEntity.notFound().build();
        UUID owner=(UUID)rows.get(0).get("user_id");
        boolean manager=auth.getAuthorities().stream().anyMatch(a->Set.of("ROLE_ADMIN","ROLE_FACILITY_MANAGER").contains(a.getAuthority()));
        if(!owner.equals(UUID.fromString(auth.getName()))&&!manager) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        if(!Set.of("PENDING","CONFIRMED").contains(String.valueOf(rows.get(0).get("status")))) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","This equipment booking can no longer be cancelled."));
        jdbc.update("update equipment_bookings set status='CANCELLED' where id=?",id);
        publish("EQUIPMENT_BOOKING_CANCELLED");
        return ResponseEntity.noContent().build();
    }

    private void publish(String type) { ws.convertAndSend("/topic/bookings",Map.of("type",type,"at",OffsetDateTime.now().toString())); }
}
