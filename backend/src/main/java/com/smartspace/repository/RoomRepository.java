package com.smartspace.repository;

import com.smartspace.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Locale;

public interface RoomRepository extends JpaRepository<Room, UUID>, JpaSpecificationExecutor<Room> {
    default List<Room> search(String type, UUID building, Integer capacity, String q) {
        Specification<Room> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.<String>get("status"), "AVAILABLE"));
            if (type != null && !type.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.<String>get("type")), type.trim().toLowerCase(Locale.ROOT)));
            }
            if (building != null) predicates.add(cb.equal(root.<UUID>get("buildingId"), building));
            if (capacity != null) predicates.add(cb.greaterThanOrEqualTo(root.<Integer>get("capacity"), capacity));
            if (q != null && !q.isBlank()) {
                predicates.add(cb.like(cb.lower(root.<String>get("name")), "%" + q.trim().toLowerCase(Locale.ROOT) + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return findAll(specification);
    }
}
