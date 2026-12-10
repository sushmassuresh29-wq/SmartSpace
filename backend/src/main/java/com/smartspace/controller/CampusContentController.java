
package com.smartspace.controller;

import com.smartspace.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class CampusContentController {

    private final JdbcTemplate jdbc;
    private final NotificationService notifications;

    public CampusContentController(JdbcTemplate jdbc, NotificationService notifications) {
        this.jdbc = jdbc;
        this.notifications = notifications;
    }

    @GetMapping("/events")
    public List<Map<String, Object>> events(Authentication auth) {
        boolean manager = hasAny(auth, "ROLE_ADMIN", "ROLE_FACULTY");

        String sql = """
            select e.id, e.title, e.description, e.event_type as "eventType", e.location,
                   e.start_at as "startAt", e.end_at as "endAt", e.capacity,
                   e.registration_required as "registrationRequired", e.published,
                   e.created_by as "createdBy", u.name as "creatorName", e.created_at as "createdAt",
                   (select count(*) from event_registrations r where r.event_id=e.id and r.status='REGISTERED') as "registrationCount",
                   exists(select 1 from event_registrations r where r.event_id=e.id and r.user_id=? and r.status='REGISTERED') as "registeredByMe"
            from campus_events e join users u on u.id=e.created_by
            where (? = true or (e.published=true and e.end_at >= now()))
            order by e.start_at asc
            """;

        return jdbc.queryForList(sql, UUID.fromString(auth.getName()), manager);
    }

    @PostMapping("/events")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public Map<String, Object> createEvent(
            @RequestBody Map<String, Object> body,
            Authentication auth) {

        String title = required(body, "title", 180);
        String description = required(body, "description", 10000);
        String location = required(body, "location", 180);

        OffsetDateTime start = date(body, "startAt");
        OffsetDateTime end = date(body, "endAt");

        if (!end.isAfter(start)) {
            throw bad("Event end must be after its start");
        }

        Integer capacity = integer(body.get("capacity"));

        if (capacity != null && capacity < 1) {
            throw bad("Capacity must be at least 1");
        }

        UUID actor = UUID.fromString(auth.getName());
        UUID id = UUID.randomUUID();

        jdbc.update(
                "insert into campus_events(id,title,description,event_type,location,start_at,end_at,capacity,registration_required,published,created_by) " +
                "values(?,?,?,?,?,?,?,?,?,?,?)",
                id,
                title,
                description,
                value(body, "eventType", "GENERAL"),
                location,
                start,
                end,
                capacity,
                bool(body, "registrationRequired", true),
                bool(body, "published", true),
                actor
        );

        return eventById(id, actor);
    }

    @PutMapping("/events/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public Map<String, Object> updateEvent(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> body,
            Authentication auth) {

        UUID actor = UUID.fromString(auth.getName());
        ensureEventEditor(id, actor, auth);

        String title = required(body, "title", 180);
        String description = required(body, "description", 10000);
        String location = required(body, "location", 180);

        OffsetDateTime start = date(body, "startAt");
        OffsetDateTime end = date(body, "endAt");

        if (!end.isAfter(start)) {
            throw bad("Event end must be after its start");
        }

        Integer capacity = integer(body.get("capacity"));

        if (capacity != null && capacity < 1) {
            throw bad("Capacity must be at least 1");
        }

        jdbc.update(
                "update campus_events set title=?,description=?,event_type=?,location=?,start_at=?,end_at=?,capacity=?,registration_required=?,published=?,updated_at=now() where id=?",
                title,
                description,
                value(body, "eventType", "GENERAL"),
                location,
                start,
                end,
                capacity,
                bool(body, "registrationRequired", true),
                bool(body, "published", true),
                id
        );

        notifications.notifyEventRegistrants(
                id,
                "EVENT",
                "Campus event updated: " + title,
                "Event details have changed. Please review the latest schedule."
        );

        return eventById(id, actor);
    }

    @DeleteMapping("/events/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public Map<String, Object> deleteEvent(
            @PathVariable UUID id,
            Authentication auth) {

        ensureEventEditor(id, UUID.fromString(auth.getName()), auth);

        notifications.notifyEventRegistrants(
                id,
                "EVENT",
                "Campus event cancelled",
                "An event you registered for has been cancelled."
        );

        jdbc.update("delete from campus_events where id=?", id);

        return Map.of("deleted", true);
    }

    @PostMapping("/events/{id}/register")
    public Map<String, Object> register(
            @PathVariable UUID id,
            Authentication auth) {

        UUID user = UUID.fromString(auth.getName());

        var rows = jdbc.queryForList(
                "select title,capacity,registration_required,published,start_at from campus_events where id=?",
                id
        );

        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }

        var event = rows.get(0);

        if (!Boolean.TRUE.equals(event.get("published"))
                || !Boolean.TRUE.equals(event.get("registration_required"))) {
            throw bad("Registration is not available for this event");
        }

        if (((OffsetDateTime) event.get("start_at")).isBefore(OffsetDateTime.now())) {
            throw bad("Registration has closed for this event");
        }

        Integer capacity = (Integer) event.get("capacity");

        Integer count = jdbc.queryForObject(
                "select count(*) from event_registrations where event_id=? and status='REGISTERED'",
                Integer.class,
                id
        );

        if (capacity != null && count != null && count >= capacity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This event is full");
        }

        jdbc.update(
                "insert into event_registrations(event_id,user_id,status) values(?,?,'REGISTERED') " +
                "on conflict(event_id,user_id) do update set status='REGISTERED',registered_at=now()",
                id,
                user
        );

        notifications.notifyEventCreator(
                id,
                user,
                "EVENT_REGISTRATION",
                "New event registration",
                String.valueOf(event.get("title")) + " has a new attendee."
        );

        return Map.of("registered", true);
    }

    @DeleteMapping("/events/{id}/register")
    public Map<String, Object> cancelRegistration(
            @PathVariable UUID id,
            Authentication auth) {

        int n = jdbc.update(
                "update event_registrations set status='CANCELLED' where event_id=? and user_id=? and status='REGISTERED'",
                id,
                UUID.fromString(auth.getName())
        );

        if (n == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Active registration not found"
            );
        }

        return Map.of("cancelled", true);
    }

    @GetMapping("/events/{id}/registrations")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public List<Map<String, Object>> registrations(
            @PathVariable UUID id,
            Authentication auth) {

        ensureEventEditor(id, UUID.fromString(auth.getName()), auth);

        return jdbc.queryForList(
                "select u.id as \"userId\",u.name,u.email,r.registered_at as \"registeredAt\" " +
                "from event_registrations r join users u on u.id=r.user_id " +
                "where r.event_id=? and r.status='REGISTERED' order by r.registered_at",
                id
        );
    }

    @GetMapping("/notices")
    public List<Map<String, Object>> notices(Authentication auth) {
        boolean manager = hasAny(auth, "ROLE_ADMIN", "ROLE_FACULTY");

        return jdbc.queryForList("""
            select n.id,n.title,n.body,n.category,n.priority,n.pinned,n.published,n.expires_at as "expiresAt",
                   n.created_at as "createdAt",n.created_by as "createdBy",u.name as "creatorName"
            from notice_posts n join users u on u.id=n.created_by
            where (?=true or (n.published=true and (n.expires_at is null or n.expires_at>now())))
            order by n.pinned desc, case n.priority when 'URGENT' then 0 when 'IMPORTANT' then 1 else 2 end, n.created_at desc
            """, manager);
    }

    @PostMapping("/notices")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public Map<String, Object> createNotice(
            @RequestBody Map<String, Object> body,
            Authentication auth) {

        String title = required(body, "title", 180);
        String text = required(body, "body", 10000);

        UUID id = UUID.randomUUID();
        UUID actor = UUID.fromString(auth.getName());

        String priority = value(body, "priority", "NORMAL").toUpperCase(Locale.ROOT);

        if (!Set.of("NORMAL", "IMPORTANT", "URGENT").contains(priority)) {
            throw bad("Invalid notice priority");
        }

        OffsetDateTime expires = optionalDate(body.get("expiresAt"));
        boolean published = bool(body, "published", true);

        jdbc.update(
                "insert into notice_posts(id,title,body,category,priority,pinned,published,expires_at,created_by) values(?,?,?,?,?,?,?,?,?)",
                id,
                title,
                text,
                value(body, "category", "GENERAL"),
                priority,
                bool(body, "pinned", false),
                published,
                expires,
                actor
        );

        if (published) {
            notifications.notifyAllExcept(actor, "NOTICE", "Campus notice: " + title, text);
        }

        return noticeById(id);
    }

    @PutMapping("/notices/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public Map<String, Object> updateNotice(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> body,
            Authentication auth) {

        ensureNoticeEditor(id, UUID.fromString(auth.getName()), auth);

        String priority = value(body, "priority", "NORMAL").toUpperCase(Locale.ROOT);

        if (!Set.of("NORMAL", "IMPORTANT", "URGENT").contains(priority)) {
            throw bad("Invalid notice priority");
        }

        jdbc.update(
                "update notice_posts set title=?,body=?,category=?,priority=?,pinned=?,published=?,expires_at=?,updated_at=now() where id=?",
                required(body, "title", 180),
                required(body, "body", 10000),
                value(body, "category", "GENERAL"),
                priority,
                bool(body, "pinned", false),
                bool(body, "published", true),
                optionalDate(body.get("expiresAt")),
                id
        );

        return noticeById(id);
    }

    @PatchMapping("/notices/{id}/pin")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public Map<String, Object> pinNotice(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> body,
            Authentication auth) {

        ensureNoticeEditor(id, UUID.fromString(auth.getName()), auth);

        jdbc.update(
                "update notice_posts set pinned=?,updated_at=now() where id=?",
                bool(body, "pinned", false),
                id
        );

        return noticeById(id);
    }

    @PatchMapping("/notices/{id}/archive")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public Map<String, Object> archiveNotice(
            @PathVariable UUID id,
            Authentication auth) {

        ensureNoticeEditor(id, UUID.fromString(auth.getName()), auth);

        jdbc.update(
                "update notice_posts set published=false,updated_at=now() where id=?",
                id
        );

        return Map.of("archived", true);
    }

    private Map<String, Object> eventById(UUID id, UUID user) {
        return jdbc.queryForMap(
                "select e.id,e.title,e.description,e.event_type as \"eventType\",e.location," +
                "e.start_at as \"startAt\",e.end_at as \"endAt\",e.capacity," +
                "e.registration_required as \"registrationRequired\",e.published," +
                "e.created_by as \"createdBy\",u.name as \"creatorName\",e.created_at as \"createdAt\"," +
                "(select count(*) from event_registrations r where r.event_id=e.id and r.status='REGISTERED') as \"registrationCount\"," +
                "exists(select 1 from event_registrations r where r.event_id=e.id and r.user_id=? and r.status='REGISTERED') as \"registeredByMe\" " +
                "from campus_events e join users u on u.id=e.created_by where e.id=?",
                user,
                id
        );
    }

    private Map<String, Object> noticeById(UUID id) {
        return jdbc.queryForMap(
                "select id,title,body,category,priority,pinned,published,expires_at as \"expiresAt\"," +
                "created_at as \"createdAt\",created_by as \"createdBy\" from notice_posts where id=?",
                id
        );
    }

    private void ensureEventEditor(UUID id, UUID actor, Authentication auth) {
        ensureOwnerOrAdmin("campus_events", id, actor, auth);
    }

    private void ensureNoticeEditor(UUID id, UUID actor, Authentication auth) {
        ensureOwnerOrAdmin("notice_posts", id, actor, auth);
    }

    private void ensureOwnerOrAdmin(String table, UUID id, UUID actor, Authentication auth) {
        Integer n = jdbc.queryForObject(
                "select count(*) from " + table + " where id=? and (created_by=? or ?=true)",
                Integer.class,
                id,
                actor,
                hasAny(auth, "ROLE_ADMIN")
        );

        if (n == null || n == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Record not found or access denied"
            );
        }
    }

    private static boolean hasAny(Authentication auth, String... roles) {
        return auth.getAuthorities().stream()
                .anyMatch(authority -> Arrays.asList(roles).contains(authority.getAuthority()));
    }

    private static String required(Map<String, Object> body, String key, int max) {
        String value = String.valueOf(body.getOrDefault(key, "")).trim();

        if (value.isEmpty() || value.length() > max) {
            throw bad("Please provide a valid " + key);
        }

        return value;
    }

    private static String value(Map<String, Object> body, String key, String defaultValue) {
        return String.valueOf(body.getOrDefault(key, defaultValue)).trim();
    }

    private static boolean bool(Map<String, Object> body, String key, boolean defaultValue) {
        Object value = body.get(key);

        if (value == null) {
            return defaultValue;
        }

        return value instanceof Boolean
                ? (Boolean) value
                : Boolean.parseBoolean(value.toString());
    }

    private static Integer integer(Object value) {
        return value == null || value.toString().isBlank()
                ? null
                : Integer.valueOf(value.toString());
    }

    private static OffsetDateTime date(Map<String, Object> body, String key) {
        try {
            return OffsetDateTime.parse(String.valueOf(body.get(key)));
        } catch (Exception e) {
            throw bad("Please provide a valid ISO date and time for " + key);
        }
    }

    private static OffsetDateTime optionalDate(Object value) {
        if (value == null || value.toString().isBlank()) {
            return null;
        }

        try {
            return OffsetDateTime.parse(value.toString());
        } catch (Exception e) {
            throw bad("Please provide a valid expiry date");
        }
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
