
/*
const stompClient = new StompJs.Client({
    brokerURL: 'ws://localhost:8080/messaging-websocket'
});

stompClient.onConnect = (frame) => {
    setConnected(true);
    console.log('Connected: ' + frame);
    stompClient.subscribe('/topic/greetings', (greeting) => {
        showGreeting(JSON.parse(greeting.body).content);
    });
};

stompClient.subscribe('/topic/chat/' + selectedChatId, (message) => {
    const msg = JSON.parse(message.body);
    displayChatMessage(msg);
});

stompClient.publish({
    destination: "/app/chat.sendMessage",
    body: JSON.stringify({
        content: messageText,
        chatId: selectedChatId
    })
});


stompClient.onWebSocketError = (error) => {
    console.error('Error with websocket', error);
};

stompClient.onStompError = (frame) => {
    console.error('Broker reported error: ' + frame.headers['message']);
    console.error('Additional details: ' + frame.body);
};

function setConnected(connected) {
    document.getElementById('connect').disabled = connected;
    document.getElementById("disconnect").disabled = !connected;
    if (connected) {
        document.getElementById('conversation').hidden = false;
    }
    else {
        document.getElementById('conversation').hidden = true;
    }
    document.getElementById('greetings').innerHTML = '';
}

function connect() {
    stompClient.activate();
}

function disconnect() {
    stompClient.deactivate();
    setConnected(false);
    console.log("Disconnected");
}

function sendName() {
    let name = document.getElementById('name').value
    stompClient.publish({
        destination: "/app/hello",
        body: JSON.stringify({'name': name})
    });
}

function showGreeting(message) {
    let td = document.createElement('td');
    td.innerHTML = message;
    let tr = document.createElement('tr');
    tr.append(td)
    document.getElementById('greetings').append(tr);
}
const stompClient = new StompJs.Client({
    brokerURL: 'ws://localhost:8080/messaging-websocket'
});

stompClient.onConnect = (frame) => {
    console.log("Connected: " + frame);

    // Subscribe to personal message queue
    stompClient.subscribe('/user/queue/messages', (message) => {
        const msg = JSON.parse(message.body);
        displayMessage(msg);
    });
};

stompClient.activate();

document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("send").addEventListener("click", () => {
        const recipient = document.getElementById("recipient").value;
        const content = document.getElementById("message").value;

        if (!recipient || !content) {
            alert("Please enter a recipient and a message.");
            return;
        }

        const message = {
            recipient: recipient,
            content: content
        };

        stompClient.publish({
            destination: "/app/direct",
            body: JSON.stringify(message)
        });

        // Optionally show your own message
        displayMessage({
            sender: "Me",
            recipient: recipient,
            content: content
        });

        document.getElementById("message").value = "";
    });
});

function displayMessage(message) {
    const ul = document.getElementById("messages");
    const li = document.createElement("li");
    li.textContent = `[${message.sender} ➝ ${message.recipient}]: ${message.content}`;
    ul.appendChild(li);
}


$(function () {
    $("form").on('submit', (e) => e.preventDefault());
    $( "#connect" ).click(() => connect());
    $( "#disconnect" ).click(() => disconnect());
    $( "#send" ).click(() => sendName());
});

 */

document.addEventListener("DOMContentLoaded", () => {
    const params = new URLSearchParams(window.location.search);
    const sender = params.get("username");

    if (!sender) {
        alert("Username missing. Please provide ?username=YourName in the URL.");
        return;
    }

    document.getElementById("greeting").textContent = `Hello ${sender}`;
    console.log("Sender username:", sender);

    // WebSocket setup with username in query
    const stompClient = new StompJs.Client({
        webSocketFactory: () => new SockJS(`/ws?username=${encodeURIComponent(sender)}`)
    });

    stompClient.onConnect = (frame) => {
        console.log("✅ Connected to WebSocket");

        stompClient.subscribe('/user/queue/messages', (message) => {
            const msg = JSON.parse(message.body);
            displayMessage(msg);
        });

        document.getElementById("send").addEventListener("click", () => {
            const recipient = document.getElementById("recipient").value;
            const content = document.getElementById("message").value;

            if (!recipient || !content) {
                alert("Please enter a recipient and a message.");
                return;
            }

            const message = {
                recipient: recipient,
                content: content
            };

            stompClient.publish({
                destination: "/app/direct",
                body: JSON.stringify(message)
            });

            displayMessage({
                sender: sender,
                recipient: recipient,
                content: content
            });

            document.getElementById("message").value = "";
        });
    };

    stompClient.onWebSocketError = (error) => {
        console.error("WebSocket error:", error);
    };

    stompClient.onStompError = (frame) => {
        console.error("STOMP error:", frame.headers['message']);
        console.error("Details:", frame.body);
    };

    stompClient.activate();
});

// Display a chat message
function displayMessage(message) {
    const ul = document.getElementById("messages");
    const li = document.createElement("li");

    li.textContent = `[${message.sender} ➝ ${message.recipient}]: ${message.content}`;
    ul.appendChild(li);
    ul.scrollTop = ul.scrollHeight;
}

// Live user search
document.addEventListener('DOMContentLoaded', function () {
    const input = document.getElementById('searchInput');
    const results = document.getElementById('searchResults');

    if (!input || !results) {
        console.error('Search input or results container not found.');
        return;
    }
    // Chatrooms laden
    function loadChatrooms(username) {
        fetch(`/api/chat/user?username=${encodeURIComponent(username)}`)
            .then(res => res.json())
            .then(rooms => {
                const list = document.getElementById("chatroomList");
                list.innerHTML = '';
                rooms.forEach(room => {
                    const li = document.createElement("li");
                    li.textContent = room.chatroomName;
                    li.style.cursor = 'pointer';
                    li.onclick = () => loadMessages(room.chatroomName);
                    list.appendChild(li);
                });
            })
            .catch(err => console.error("Fehler beim Laden der Chatrooms:", err));
    }

// Nachrichten eines Chatrooms laden
    function loadMessages(roomName) {
        fetch(`/api/chat/${encodeURIComponent(roomName)}/messages`)
            .then(res => res.json())
            .then(messages => {
                const ul = document.getElementById("messages");
                ul.innerHTML = '';
                messages.forEach(msg => {
                    const li = document.createElement("li");
                    li.textContent = msg;
                    ul.appendChild(li);
                });
            })
            .catch(err => console.error("Fehler beim Laden der Nachrichten:", err));
    }

// Chatroom erstellen
    document.getElementById("createRoomBtn").addEventListener("click", () => {
        const roomName = document.getElementById("newRoomName").value.trim();
        if (!roomName) return alert("Bitte gib einen Raumnamen ein.");

        fetch("/api/chat/create", {
            method: "POST",
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ roomName, username: sender })
        })
            .then(res => {
                if (res.ok) {
                    loadChatrooms(sender);
                    alert("Chatroom erstellt.");
                    document.getElementById("newRoomName").value = "";
                } else {
                    alert("Fehler beim Erstellen des Chatrooms.");
                }
            });
    });


    input.addEventListener('input', function () {
        const query = input.value.trim();

        if (query === '') {
            results.innerHTML = '';
            return;
        }

        fetch('/api/users/search?query=' + encodeURIComponent(query))
            .then(response => response.json())
            .then(usernames => {
                results.innerHTML = '';
                if (!Array.isArray(usernames) || usernames.length === 0) {
                    results.innerHTML = '<div>No users found.</div>';
                    return;
                }

                usernames.forEach(username => {
                    const div = document.createElement('div');
                    div.textContent = username;
                    div.className = 'search-result';
                    div.style.cursor = 'pointer';
                    div.style.padding = '4px 8px';
                    div.addEventListener('click', () => {
                        document.getElementById('recipient').value = username;
                    });
                    results.appendChild(div);
                });
            })
            .catch(err => {
                results.innerHTML = '<div>Error loading results.</div>';
                console.error(err);
            });
    });
});
