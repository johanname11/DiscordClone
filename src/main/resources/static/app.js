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

$(function () {
    $("form").on('submit', (e) => e.preventDefault());
    $( "#connect" ).click(() => connect());
    $( "#disconnect" ).click(() => disconnect());
    $( "#send" ).click(() => sendName());
});