package com.term.driveshare.user;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
@Service 
public class UserService {
    private final UserRepo repo;

    public UserService(UserRepo repo){
        this.repo = repo;
     }

     public boolean createUser(UserModel user){ 
        try{ 
            repo.save(user); // if repository doesnt work then it will return false.
        }catch(DataAccessException dae){
            return false; 
        }
        return true;
     }

     public List<UserModel> getAll(){
        return repo.findAll();
     }
     public UserModel getById(Long id){
        return repo.findById(id).orElse(null); // should return null if it doesnt exist.
     }

     public UserModel update(UserModel newUser){ // check that this works.
         UserModel e = repo.findById(newUser.getUserId()).orElse(null);
         e.setAnswer1(newUser.getAnswer1());
         e.setAnswer2(newUser.getAnswer2());
         e.setAnswer3(newUser.getAnswer3());
         e.setQuestion1(newUser.getQuestion1());
         e.setQuestion2(newUser.getQuestion2());
         e.setQuestion3(newUser.getQuestion3());
         e.setEmail(newUser.getEmail());
         e.setPassword(newUser.getPassword());
         e.setUsername(newUser.getUsername());

         return repo.save(e);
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
