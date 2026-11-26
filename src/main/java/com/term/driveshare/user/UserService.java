package com.term.driveshare.user;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import com.term.driveshare.exceptions.InputException;
import com.term.driveshare.exceptions.RepositoryException;
import java.util.List;
@Service 
public class UserService {
    private final UserRepo repo;

    public UserService(UserRepo repo){
        this.repo = repo;
     }

     public boolean createUser(UserModel user){ //MIGHT NOT NEED THE COMMENTED OUT STUFF.
        // try{//if 0-9 appear in the first, middle, and last then creation of user will be false.
        //      if(digitInInput(user.getFirstName())){throw new InputException("Error, no numbers in First name");}
        //      if(digitInInput(user.getLastName())){throw new InputException("Error, no numbers in Last name");}
        //      if(digitInInput(user.getMiddleName())){throw new InputException("Error, no numbers in Middle name");}
        // }
        // catch(InputException ie){
        //     return false;
        // }

        try{ 
            repo.save(user); // if repository doesnt work then it will return false.
        }catch(DataAccessException dae){
            throw new RepositoryException("Repo was not able to respond", dae); 
        }
        return true;
     }

     public List<UserModel> getAll(){
        return repo.findAll();
     }
     public <Optional>UserModel getById(Long id){
        return repo.findById(id).orElse(null); // should return null if it doesnt exist.
     }

     public UserModel update(UserModel newUser){ // check that this works.
        return repo.save(newUser);
     }
     public boolean delete(Long id){
        if (!repo.existsById(id)){
            return false;
        }
        repo.deleteById(id);
        return true;
     }
     //-------------------helper--functions--------------------------
}
