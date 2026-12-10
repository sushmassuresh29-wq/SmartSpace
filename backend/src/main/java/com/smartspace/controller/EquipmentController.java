package com.smartspace.controller;

import com.smartspace.entity.Equipment;
import com.smartspace.repository.EquipmentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {
    private final EquipmentRepository equipment;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    public EquipmentController(EquipmentRepository equipment, org.springframework.jdbc.core.JdbcTemplate jdbc) { this.equipment=equipment; this.jdbc=jdbc; }

    public record EquipmentRequest(@NotBlank @Size(max=120) String name, @NotBlank @Size(max=60) String type,
        UUID buildingId, @Size(max=100) String serialNumber, @Size(max=120) String model,
        @Size(max=120) String manufacturer, String description, @Min(0) @Max(100000) Integer quantity,
        @Min(0) @Max(100000) Integer availableQuantity, String condition, String status,
        @Size(max=180) String location, @Size(max=500) String imageUrl) {}

    @GetMapping public List<Equipment> list(@RequestParam(required=false) String q,
        @RequestParam(required=false) String category, @RequestParam(required=false) String availability) {
        return equipment.findAll().stream()
            .filter(e -> q == null || e.getName().toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT)) || (e.getSerialNumber()!=null && e.getSerialNumber().toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))))
            .filter(e -> category == null || e.getType().equalsIgnoreCase(category))
            .filter(e -> availability == null || e.getStatus().equalsIgnoreCase(availability))
            .sorted(Comparator.comparing(Equipment::getName, String.CASE_INSENSITIVE_ORDER)).toList();
    }
    @GetMapping("/{id}") public Equipment get(@PathVariable UUID id) { return equipment.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','FACILITY_MANAGER')")
    @ResponseStatus(HttpStatus.CREATED) public Equipment create(@Valid @RequestBody EquipmentRequest x) {
        Equipment e = new Equipment(); apply(e,x); if (e.getBuildingId()==null) e.setBuildingId(defaultBuilding()); return equipment.save(e);
    }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','FACILITY_MANAGER')")
    public Equipment update(@PathVariable UUID id, @Valid @RequestBody EquipmentRequest x) {
        Equipment e = get(id); apply(e,x); return equipment.save(e);
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','FACILITY_MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT) public void deactivate(@PathVariable UUID id) {
        Equipment e=get(id); e.setStatus("INACTIVE"); e.setAvailableQuantity(0); equipment.save(e);
    }
    private UUID defaultBuilding() { UUID id=jdbc.queryForObject("select id from buildings order by name limit 1",UUID.class); if(id==null) throw new ResponseStatusException(HttpStatus.CONFLICT,"No building is configured"); return id; }
    private void apply(Equipment e, EquipmentRequest x) {
        int quantity=x.quantity()==null?1:x.quantity(); int available=x.availableQuantity()==null?quantity:x.availableQuantity();
        if (available>quantity) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Available quantity cannot exceed total quantity");
        e.setName(x.name().trim()); e.setType(x.type().trim().toUpperCase(Locale.ROOT));
        if(x.buildingId()!=null)e.setBuildingId(x.buildingId()); e.setSerialNumber(x.serialNumber()); e.setModel(x.model());
        e.setManufacturer(x.manufacturer()); e.setDescription(x.description()); e.setQuantity(quantity); e.setAvailableQuantity(available);
        e.setCondition(x.condition()==null?"GOOD":x.condition().toUpperCase(Locale.ROOT));
        e.setStatus(x.status()==null?(available>0?"AVAILABLE":"UNAVAILABLE"):x.status().toUpperCase(Locale.ROOT));
        e.setLocation(x.location()); e.setImageUrl(x.imageUrl());
    }
}
