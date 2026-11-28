package com.term.driveshare.user;


import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;



@Data @Entity 
@Table(
    name = "users",
    uniqueConstraints = {
        @UniqueConstraint (
            columnNames = {"email","password"}
        )
    }
)
public class UserModel { // add balance
     @Id @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long userId;
    @NotBlank(message = "password cannot be empty")
    private String password;
    @Email(message = "Invalid email address.")
    @NotBlank (message = "email cannot be empty")
    private String email;
    @NotBlank (message = "username cannot be empty")
    private String username;
    @NotBlank (message = "questions cannot be empty")
    private String question1,question2,question3;
    @NotBlank (message = "Answer cannot be empty")
    private String answer1,answer2,answer3;
    @PositiveOrZero (message = "balance cannot be less than 0." )
    private Double balance;
}
