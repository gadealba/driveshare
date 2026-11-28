package com.term.driveshare.message;

import org.springframework.stereotype.Service;

import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.session.SessionService;
import com.term.driveshare.user.UserModel;
import com.term.driveshare.user.UserService;
import java.util.List;
@Service 
public class MessageService {
    private MessageRepo repo;
    private UserService userService;
    private SessionService sessionService;
    private CurrentUserModel user;
    public MessageService(MessageRepo repo,UserService userService,SessionService sessionService){
        this.repo = repo;
        this.userService = userService;
        this.sessionService = sessionService;
    }
    //Create
    public MessageModel sendMessage(MessageRecord mr){
        user = sessionService.getCurrentUserModel();
        if(user == null){
            return null;
        }
        UserModel sender = userService.getById(user.getUserId());
        UserModel receiver = userService.getById(mr.recipientId());
        MessageModel message = new MessageModel();
        message.setReceiver(receiver);
        message.setSender(sender);
        message.setContent(mr.content());

        return repo.save(message);
    }
    //Read
    public List<MessageModel> readConversation(Long otherUserId){
        user = sessionService.getCurrentUserModel();
        if(user == null){
            return null;
        }
        Long currentUserId = user.getUserId();
        
        return repo.getConversation(currentUserId,otherUserId);
    }
    //Update

    //Delete

    

}
