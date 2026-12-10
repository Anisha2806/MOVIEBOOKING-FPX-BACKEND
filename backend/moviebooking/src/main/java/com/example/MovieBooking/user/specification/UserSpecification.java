package com.example.MovieBooking.user.specification;

import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.enums.Role;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    public static Specification<User> hasRole(Role role) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("role"), role);
    }

    public static Specification<User> containsText(String search) {

        return (root, query, criteriaBuilder) -> {

            if (search == null || search.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String value = "%" + search.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("firstName")),
                            value
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("lastName")),
                            value
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("email")),
                            value
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("phone")),
                            value
                    )
            );
        };
    }
}
