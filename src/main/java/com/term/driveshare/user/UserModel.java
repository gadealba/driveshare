package com.term.driveshare.user;
import com.term.driveshare.driverLicense.DLModel;
import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.FetchType;


@Data @Entity @Table(name = "users")
public class UserModel {
     @Id @GeneratedValue (strategy = GenerationType.AUTO)
    private Long userId;
    private String username;
    private String password;
    private String email;
    private String firstName;
    private String middleName;
    private String lastName;
    private String phoneNumber;
    
    @JoinColumn (//foreign key to driverLicense table
          name = "driverLicenseNumber",
          referencedColumnName = "driverLicenseNumber"
    ) 
    @OneToOne (fetch = FetchType.LAZY) // retrieved only when needed
     private DLModel driverLicense; 




}
