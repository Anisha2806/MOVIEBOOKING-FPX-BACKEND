package com.example.MovieBooking.user.repository;

import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.enums.Role;
import com.example.MovieBooking.user.specification.UserSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findAllByRole(Role role);

    List<User> findAllByEnabled(boolean enabled);

    long countByRoleAndEnabled(Role role, boolean enabled);


}
