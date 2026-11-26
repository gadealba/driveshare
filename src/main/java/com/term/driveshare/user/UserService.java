package com.term.driveshare.user;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import org.springframework.dao.DataAccessException;
import com.term.driveshare.exceptions.InputException;
import com.term.driveshare.exceptions.RepositoryException;
@Service 
public class UserService {
    private final UserRepo repo;

    public UserService(UserRepo repo){
        this.repo = repo;
     }

     public boolean createUser(UserModel user){
        try{//if 0-9 appear in the first, middle, and last then creation of user will be false.
             if(digitInInput(user.getFirstName())){throw new InputException("Error, no numbers in name");}
             if(digitInInput(user.getLastName())){throw new InputException("Error, no numbers in name");}
             if(digitInInput(user.getMiddleName())){throw new InputException("Error, no numbers in name");}
        }
        catch(InputException ie){
            return false;
        }
        try{ 
            repo.save(user); // if repository doesnt work then it will return false.
        }catch(DataAccessException dae){
            throw new RepositoryException("Repo was not able to respond", dae); 
            return false;
        }
        return true;
     }
     //-------------------helper--functions--------------------------

     private boolean digitInInput (String s){
        return (!s.matches("^[^0-9]+$")); // returns if it has numbers in the string.
    }
}
