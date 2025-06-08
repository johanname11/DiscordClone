package org.messagingApp;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.User;

public class ChatManager {
    private static ChatManager instance;

    private static final Logger logger = LoggerFactory.getLogger(ChatManager.class);

    private static final Map<Long, Chatroom> chatRooms = new HashMap<>();
    private static final AtomicLong idGenerator = new AtomicLong();

    //
    private List<Chatroom> chatrooms; //list with rooms
    private UserManager userManager;

    private ChatManager() {
        userManager = UserManager.getInstance();
        chatrooms = List.of(new Chatroom("testRoom", List.of(userManager.getUser("testUser1"), userManager.getUser("testUser2"))));
    }
    public static synchronized ChatManager getInstance() {
        if (instance == null) {
            instance = new ChatManager();
        }
        return instance;
    }

    // Erstelle oder finde bestehenden Direct Chat
    public static Chatroom createDirectChat(List<String> participants) {
        logger.info("Versuche DirectChat zu erstellen für Teilnehmer: {}", participants);

        // Suche, ob Chat zwischen den gleichen zwei Teilnehmern bereits existiert
        for (Chatroom dm : chatRooms.values()) {
            if (!(dm instanceof GroupChatroom) &&
                    new HashSet<>(dm.getUsers()).equals(new HashSet<>(participants))) {
                logger.info("DirectChat existiert bereits: ID {}", dm.getId());
                return dm;
            }
        }

        Long newId = idGenerator.incrementAndGet();
        Chatroom dm = new Chatroom("DirectChat", participants); // oder: new DirectMessage(...)
        chatRooms.put(newId, dm);

        logger.info("Neuer DirectChat erstellt: ID {}, Teilnehmer {}", newId, participants);
        return dm;
    }

    public int createRoom(String roomName,List<User> users) {
        Chatroom room = new Chatroom(roomName, users);//create new object
        this.chatrooms.add(room);//add to list of chatrooms
        return room.getId();//return id
    }


    //all chats for a user
    public List<Chatroom> getAllChatsForUser(String username) {
        logger.info("Hole alle Chats für Benutzer '{}'", username);

        List<Chatroom> result = new ArrayList<>();
        for(Chatroom room : chatrooms) {

            result.add(room);
        }

        logger.info("Gefundene Chats für '{}' : {}", username, result.size());
        return result;
    }


    public Chatroom getRoomByName(String roomName) {

        return chatrooms.stream()
                .filter(room -> room.getChatroomName().equals(roomName))
                .findFirst()
                .orElse(null);
    }

    private void deleteRoom(int roomId) {
        // Logic to delete a chat room
    }


}