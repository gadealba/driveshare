package com.term.driveshare.user;

import org.springframework.data.jpa.repository.JpaRepository;




public interface UserRepo extends JpaRepository <UserModel,Long> {
    // UserModel findByEmail(String email);
    // UserModel findByPassword(String password);
    UserModel findByEmailAndPassword(String email, String password);
}
