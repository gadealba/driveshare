package com.term.driveshare.message;

import org.springframework.stereotype.Service;

import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.session.SessionService;
import com.term.driveshare.user.UserModel;
import com.term.driveshare.user.UserService;

import java.util.ArrayList;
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
    public SentRecord sendMessage(MessageRecord mr){
        user = sessionService.getCurrentUserModel();
        if(user == null){
            return null;
        }
        if(user.getUserId() == mr.recipientId()){ // returns as non null but not saved.
            throw new IllegalStateException("Cannot send message to self.");
        }
        if(user.getUserId() != mr.senderId()){
            throw new IllegalStateException("user is not logged in");
        }
        UserModel receiver = userService.getById(mr.recipientId());
        if(receiver == null){ // does not exist in the database.
            throw new IllegalStateException("Cannot send message to non-existent users.");

        }
        UserModel sender = userService.getById(user.getUserId());

        MessageModel message = new MessageModel();
        message.setReceiver(receiver);
        message.setSender(sender);
        message.setContent(mr.content());
        repo.save(message);

        return setSentRecord(message);
    }
    //Read
    public List<SentRecord> readConversation(Long otherUserId){
        user = sessionService.getCurrentUserModel();
        if(user == null){ // if not logged in returns null to handle exceptions.
            return null;
        }
        Long currentUserId = user.getUserId();
        List<MessageModel> messages = repo.getConversation(currentUserId,otherUserId);
        if(messages.isEmpty()){
            return List.of();
        }
        List<SentRecord> sentRecords = new ArrayList<>();
        for(MessageModel message : messages ){ // converts to sent Records to avoid having cient access to passwords of other users.
            sentRecords.add(new SentRecord(message.getMessageId(),message.getSender().getUserId(),message.getReceiver().getUserId(),message.getContent(),message.getSentAt()));
        }
        return sentRecords;
    }
    //Update

    //Delete

    private SentRecord setSentRecord(MessageModel mm){
        return new SentRecord(mm.getMessageId(),mm.getSender().getUserId(),mm.getReceiver().getUserId(),mm.getContent(),mm.getSentAt());
    }

}
