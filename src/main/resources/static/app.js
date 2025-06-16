

let currentUser = "";
let currentRoomId = null;
let currentRoomName = null;
let stompClient = null;

// STOMP/WebSocket-Verbindung aufbauen
function connectWebSocket() {
  

  const username = encodeURIComponent(currentUser);  // Hier Usernamen URL-encoden
  const socket = new SockJS(`/ws?username=${username}`);  // Username als Query-Parameter an den WS-Endpunkt

  stompClient = Stomp.over(socket);

  stompClient.connect({ login: currentUser }, function (frame) {
  console.log("Connected: " + frame);

  // Alle Nachrichten für den aktuellen User abonnieren
  stompClient.subscribe(`/user/${currentUser}/queue/messages`, function (message) {
    const msg = JSON.parse(message.body);
    displayMessage(msg);


  });

});
}

// Registrierung von register.html
function handleRegisterSubmit(event) {
  event.preventDefault();

  const formData = new FormData(event.target);
  const username = formData.get("username");

  fetch("/register", {
    method: "POST",
    body: formData
  }).then(response => {
    if (response.redirected) {
      window.location.href = response.url;
    } else {
      // z. B. Fehlermeldung anzeigen
      alert("Registrierung fehlgeschlagen.");
    }
  });
}

// Auf der Startseite (index.html) aufrufen nach erfolgreichem Login
function initChat(username) {
  currentUser = username;
  document.getElementById("currentUser").textContent = username;

  // UI: Zeige HomePage und verstecke andere ggf.
  document.getElementById("homePage").classList.remove("hidden");

  // Wenn du noch eine Login-Seite oder ein Formular hast, diese verstecken, z.B.:
  // document.getElementById("loginForm").classList.add("hidden");

  connectWebSocket();
  loadChats();
}

window.onload = function() {
  const params = new URLSearchParams(window.location.search);
  const username = params.get("username");
  if (username) {
    initChat(username);
  } else {
    // Zeige Login oder Registrierungs-UI
    // z.B. document.getElementById("loginForm").classList.remove("hidden");
  }
};


// Chats für den User laden
function loadChats() {
  fetch(`/api/chat/user-chats?username=${currentUser}`)
    .then(res => res.json())
    .then(chats => {
      const container = document.getElementById("chatrooms");
      container.innerHTML = "";
      chats.forEach(chat => {
        const btn = document.createElement("button");
        btn.textContent = chat.chatroomName;
        btn.onclick = () => openChat(chat.id, chat.chatroomName);
  
     container.appendChild(btn);
      });
    });
}

// Chat öffnen und Nachrichten laden


function openChat(roomId, roomName) {
 
  currentRoomId = roomId;
  currentRoomName = roomName;
  document.getElementById("chatTitle").textContent = roomName;
  document.getElementById("chatInterface").classList.remove("hidden");

  fetch(`/api/chat/${roomId}/messages`)
    .then(res => {
      if (!res.ok) {
        return res.json().then(err => {
          throw new Error(err.error || `HTTP error! status: ${res.status}`);
        });
      }
      return res.json();
    })
    .then(messages => {
      const msgBox = document.getElementById("chatMessages");
      msgBox.innerHTML = "";
      messages.forEach(displayMessage);
    })
    .catch(err => {
      console.error("Fehler beim Laden der Nachrichten:", err.message);
      alert("Nachrichten konnten nicht geladen werden: " + err.message);
    });
}




// Nachricht anzeigen
function displayMessage(msg) {
  const msgBox = document.getElementById("chatMessages");
  const div = document.createElement("div");
  div.textContent = `${msg.sender}: ${msg.content}`;
  msgBox.appendChild(div);
  msgBox.scrollTop = msgBox.scrollHeight;
}

// Nachricht senden
function sendMessage() {
  const content = document.getElementById("messageInput").value;

  if (!currentRoomId || !stompClient) return;

  stompClient.send(`/app/chat/${currentRoom}`, {}, JSON.stringify({
    sender: currentUser,
    content: content,
    timestamp: new Date().toISOString()
  }));

  document.getElementById("messageInput").value = "";

}



// Gruppenchat erstellen
function createGroup() {
  const name = document.getElementById("groupName").value;
  const users = document.getElementById("groupUser").value.split(",").map(u => u.trim());
  users.push(currentUser);

  fetch("/api/chat/create", {
    method: "POST",
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ roomName: name, users: users })


  }).then(() => {
    document.getElementById("createGroup").classList.add("hidden");
    loadChats();
  });
}

function createDirectChatWithUser(otherUser) {
  const users = [currentUser, otherUser];

  fetch("/api/chat/direct", {
    method: "POST",
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(users)
  }).then(response => response.text())
    .then(chatroomName => {
      document.getElementById("directChat").classList.add("hidden");
      document.getElementById("homePage").classList.remove("hidden");
      openChat(chatroomName);
    });
}


// Direktchat öffnen: Alle User holen und anzeigen
function showDirectChat() {
  document.getElementById("directChat").classList.remove("hidden");
  document.getElementById("homePage").classList.add("hidden");

  fetch('/api/users/all')
    .then(res => res.json())
    .then(users => {
      const userList = document.getElementById("userList");
      userList.innerHTML = "";

      users = users.filter(u => u !== currentUser); // sich selbst ausblenden

      users.forEach(user => {
        const btn = document.createElement("button");
        btn.textContent = user;
        btn.onclick = () => createDirectChatWithUser(user);
        userList.appendChild(btn);
      });
    });
}


// Direktchat abbrechen
function closeDirectChat() {
  document.getElementById("directChat").classList.add("hidden");
  document.getElementById("homePage").classList.remove("hidden");
}




// Suche
function searchRoom() {
  const query = document.getElementById("searchRoom").value.toLowerCase();
  const buttons = document.getElementById("chatrooms").querySelectorAll("button");
  buttons.forEach(btn => {
    btn.style.display = btn.textContent.toLowerCase().includes(query) ? "block" : "none";
  });
}

function searchUser() {
  const query = document.getElementById("searchUser").value;
  fetch(`/api/users/search?query=${query}`)
    .then(res => res.json())
    .then(users => alert("Found users: " + users.join(", ")));
}

