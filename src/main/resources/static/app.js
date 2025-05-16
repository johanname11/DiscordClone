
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


const stompClient = new StompJs.Client({
    brokerURL: 'ws://localhost:8080/messaging-websocket'
});

stompClient.onConnect = (frame) => {
    console.log("✅ Connected to WebSocket");

    // Subscribe to personal queue (Spring adds /user prefix automatically)
    stompClient.subscribe('/user/queue/messages', (message) => {
        const msg = JSON.parse(message.body);
        displayMessage(msg);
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

// Wait for page load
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

        // Send message to backend
        stompClient.publish({
            destination: "/app/direct",
            body: JSON.stringify(message)
        });

        // Optional: show sent message from "Me"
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
    ul.scrollTop = ul.scrollHeight;
}
