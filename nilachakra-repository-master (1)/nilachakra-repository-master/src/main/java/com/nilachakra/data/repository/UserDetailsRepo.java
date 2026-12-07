package com.nilachakra.data.repository;

import com.nilachakra.data.entity.UserDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserDetailsRepo extends JpaRepository<UserDetails, Long> {
    boolean existsByMailId(String mailId);

    boolean existsByPhoneNo(Long phoneNo);

    boolean existsByUserName(String userName);

    Optional<UserDetails> findByUserName(String userName);

    Optional<UserDetails> findByMailId(String mailId);


}
