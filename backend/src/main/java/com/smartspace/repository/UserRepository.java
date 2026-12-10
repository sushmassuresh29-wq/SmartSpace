package com.smartspace.repository;
import com.smartspace.entity.AppUser; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface UserRepository extends JpaRepository<AppUser,UUID>{ Optional<AppUser> findByEmailIgnoreCase(String email); }
