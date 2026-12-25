package com.wipro.placement.student.repository;

import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.security.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Integer> {

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRole(Role role);

    List<AppUser> findByRoleInOrderByEmailAsc(Collection<Role> roles);

    List<AppUser> findAllByOrderByRoleAscEmailAsc();

    void deleteByStudentId(Integer studentId);
}
