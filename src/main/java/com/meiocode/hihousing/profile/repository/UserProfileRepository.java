package com.meiocode.hihousing.profile.repository;

import com.meiocode.hihousing.profile.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository
        extends JpaRepository<UserProfile, Long> {
}