package com.ceccopause.nightclub.data;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ceccopause.nightclub.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByUsername(String username);

}
