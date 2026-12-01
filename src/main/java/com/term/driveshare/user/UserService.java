package com.term.driveshare.user;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.session.SessionRecord;

import java.util.List;
@Service 
public class UserService {
    private final UserRepo repo;

    public UserService(UserRepo repo){
        this.repo = repo;
     }

     //Create
     public boolean createUser(UserModel user){ 
      // user passed in was not found in the databsae, then we can create a user.
      UserModel createUser = repo.findByEmailAndPassword(user.getEmail(),user.getPassword());
      if ( createUser == null){
            repo.save(user);// if repository doesnt work then it will return false.
            return true;
         }
        return false;
     }

     //Read
     public List<UserModel> getAll(){
        return repo.findAll(); // returns a list of all users in the database
     }
     public UserModel getById(Long id){
         if(id == null){
            return null;
         }
        return repo.findById(id).orElse(null); // should return null if it doesnt exist.
     }
     
     public Long login(SessionRecord sr){ // returns -1 if user is not found. Searched by email and password to ensure its the same user.
        if(repo.findByEmailAndPassword(sr.email(),sr.password())!= null) {
            return repo.findByEmailAndPassword(sr.email(),sr.password()).getUserId(); // return userId
        }
        return -1L;
     }

    //Update
     public UserModel update(UserModel newUser){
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
         e.setBalance(newUser.getBalance());

         return repo.save(e);
     }
     public UserModel addBalance(Double amount){
      //checking if user exists and is the current user as well.
      Long userId = CurrentUserModel.getInstance().getUserId();
      if(userId == null){
         return null;
      }
      UserModel user = repo.findById(userId).orElseThrow();
      // sets the amount to the current and adds amount. 
       user.setBalance(user.getBalance()+amount);
       //saves
       return repo.save(user);
     }
     public UserModel changePassword(UserModel currentUser,String newPassword){
        currentUser.setUserId(currentUser.getUserId());
        currentUser.setPassword(newPassword);
        return repo.save(currentUser);
     }

     //Delete
     public boolean delete(Long id){
        if (!repo.existsById(id)){
            return false;
        }
        repo.deleteById(id);
        return true;
     }
     //-------------------helper--functions--------------------------
}
