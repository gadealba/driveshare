package com.term.driveshare.user;

import org.springframework.data.jpa.repository.JpaRepository;



public interface UserRepo extends JpaRepository <UserModel,Long> {
}
