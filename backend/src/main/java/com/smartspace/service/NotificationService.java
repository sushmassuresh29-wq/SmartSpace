package com.smartspace.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class NotificationService {
    private final JdbcTemplate jdbc;
    public NotificationService(JdbcTemplate jdbc){this.jdbc=jdbc;}

    public void notifyUser(UUID userId,String type,String title,String body){
        if(userId==null)return;
        jdbc.update("insert into notifications(user_id,type,title,body) values(?,?,?,?)",userId,type,title,body);
    }
    public void notifyAllExcept(UUID excluded,String type,String title,String body){
        jdbc.update("insert into notifications(user_id,type,title,body) select id,?,?,? from users where enabled=true and id<>?",type,title,body,excluded);
    }
    public void notifyRoles(Collection<String> roles,UUID excluded,String type,String title,String body){
        if(roles==null||roles.isEmpty())return;
        String placeholders=String.join(",",Collections.nCopies(roles.size(),"?"));
        List<Object> args=new ArrayList<>();args.add(type);args.add(title);args.add(body);args.addAll(roles);args.add(excluded);
        jdbc.update("insert into notifications(user_id,type,title,body) select id,?,?,? from users where enabled=true and role in ("+placeholders+") and id<>?",args.toArray());
    }
    public void notifyEventRegistrants(UUID eventId,String type,String title,String body){
        jdbc.update("insert into notifications(user_id,type,title,body) select user_id,?,?,? from event_registrations where event_id=? and status='REGISTERED'",type,title,body,eventId);
    }
    public void notifyEventCreator(UUID eventId,UUID excluded,String type,String title,String body){
        jdbc.update("insert into notifications(user_id,type,title,body) select created_by,?,?,? from campus_events where id=? and created_by<>?",type,title,body,eventId,excluded);
    }
}
