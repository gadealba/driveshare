package com.term.driveshare.user;
//import com.term.driveshare.driverLicense.DLModel;
import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
// import jakarta.persistence.JoinColumn;
// import jakarta.persistence.OneToOne;
// import jakarta.persistence.FetchType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;



@Data @Entity @Table(name = "users")
public class UserModel {
     @Id @GeneratedValue (strategy = GenerationType.AUTO)
    private Long userId;
    private String password;
    @Email(message = "Invalid email address.")
    @NotBlank (message = "email cannot be empty")
    private String email;
    @NotBlank (message = "username cannot be empty")
    private String username;
    @NotBlank (message = "Answer cannot be empty")
    private String answer1,answer2,answer3;
    
    //MIGHT NOT EVEN NEED THIS STUFF HERE.
//     @JoinColumn (//foreign key to driverLicense table
//           name = "driverLicenseNumber",
//           referencedColumnName = "driverLicenseNumber"
//     ) 
//     @OneToOne (fetch = FetchType.LAZY) // retrieved only when needed
//      private DLModel driverLicense; 
}
