package org.messagingApp.repositories;

import org.messagingApp.models.Chatroom;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatroomRepository extends MongoRepository<Chatroom, String> {


    Optional<Chatroom> findByChatroomName(String chatroomName);

    Optional<Chatroom> findByChatroomId(long chatroomId);  // <-- Hier suchen wir nach deinem long chatroomId

    Optional<Chatroom> findByUsersContaining(String username);

    Optional<Chatroom> deleteByChatroomId(long chatroomId);



}


