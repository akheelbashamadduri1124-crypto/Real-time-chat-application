const token = localStorage.getItem("token");
const currentUserId = localStorage.getItem("userId");
const currentUsername = localStorage.getItem("username");

if (!token || !currentUserId) {
    window.location.href = "/login.html";
}

document.getElementById("currentUsername").textContent =
    currentUsername || "";


/* =========================
   DOM ELEMENTS
========================= */

const userList = document.getElementById("userList");
const searchUsers = document.getElementById("searchUsers");
const messageContainer = document.getElementById("messageContainer");
const messageInput = document.getElementById("messageInput");
const sendButton = document.getElementById("sendButton");
const chatUsername = document.getElementById("chatUsername");
const chatStatus = document.getElementById("chatStatus");
const logoutButton = document.getElementById("logoutButton");


/* =========================
   VARIABLES
========================= */

let users = [];
let selectedUser = null;
let stompClient = null;


/* =========================
   LOAD USERS
========================= */

async function loadUsers() {

    try {

        const response = await fetch(
            "/api/users",
            {
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        if (!response.ok) {
            throw new Error("Unable to load users");
        }

        users = await response.json();

        users = users.filter(
            user =>
                String(user.id) !== String(currentUserId)
        );

        displayUsers(users);

    } catch (error) {

        console.error(
            "Unable to load users:",
            error
        );

        userList.innerHTML =
            "<p>Unable to load users.</p>";
    }
}


/* =========================
   DISPLAY USERS
========================= */

function displayUsers(userArray) {

    userList.innerHTML = "";

    if (userArray.length === 0) {

        userList.innerHTML =
            "<p class='text-muted'>No users found.</p>";

        return;
    }

    userArray.forEach(user => {

        const userElement =
            document.createElement("div");

        userElement.className =
            "user-item";

        userElement.innerHTML = `
            <div class="user-name">
                ${escapeHtml(user.username)}
            </div>

            <div class="user-status">
                ${user.status || "OFFLINE"}
            </div>
        `;

        userElement.addEventListener(
            "click",
            () => selectUser(user, userElement)
        );

        userList.appendChild(userElement);
    });
}


/* =========================
   SEARCH USERS
========================= */

searchUsers.addEventListener(
    "input",
    function () {

        const searchText =
            this.value.toLowerCase().trim();

        const filteredUsers =
            users.filter(
                user =>
                    user.username
                        .toLowerCase()
                        .includes(searchText)
            );

        displayUsers(filteredUsers);
    }
);


/* =========================
   SELECT USER
========================= */

async function selectUser(user, element) {

    selectedUser = user;

    document
        .querySelectorAll(".user-item")
        .forEach(
            item =>
                item.classList.remove("active")
        );

    element.classList.add("active");

    chatUsername.textContent =
        user.username;

    chatStatus.textContent =
        user.status || "OFFLINE";

    messageInput.disabled = false;

    sendButton.disabled = false;

    await loadChatHistory(user.id);
}


/* =========================
   LOAD CHAT HISTORY
========================= */

async function loadChatHistory(userId) {

    messageContainer.innerHTML = "";

    try {

        const response = await fetch(
            "/api/messages/" + userId,
            {
                headers: {
                    "Authorization":
                        "Bearer " + token
                }
            }
        );

        if (!response.ok) {
            throw new Error(
                "Unable to load messages"
            );
        }

        const messages =
            await response.json();

        messages.forEach(
            message => {

                displayMessage(message);

                /*
                 * If this message was sent by
                 * the other user and is visible
                 * in the currently opened chat,
                 * mark it as READ.
                 */

                if (
                    String(message.senderId) !==
                    String(currentUserId) &&

                    message.messageStatus !==
                    "READ"
                ) {

                    markMessageAsRead(
                        message.id
                    );
                }
            }
        );

        scrollToBottom();

    } catch (error) {

        console.error(
            "Unable to load chat history:",
            error
        );

        messageContainer.innerHTML =
            "<p>Unable to load chat history.</p>";
    }
}


/* =========================
   DISPLAY MESSAGE
========================= */

function displayMessage(message) {

    /*
     * Prevent duplicate messages
     */

    if (
        message.id &&
        document.querySelector(
            `[data-message-id="${message.id}"]`
        )
    ) {

        updateMessageStatus(message);

        return;
    }


    const wrapper =
        document.createElement("div");


    const isSent =
        String(message.senderId) ===
        String(currentUserId);


    wrapper.className =
        "message " +
        (
            isSent
                ? "sent"
                : "received"
        );


    /*
     * Save message ID in HTML
     */

    if (message.id) {

        wrapper.dataset.messageId =
            message.id;
    }


    /*
     * Message time
     */

    const time =
        message.createdAt
            ? new Date(
                message.createdAt
            ).toLocaleTimeString(
                [],
                {
                    hour: "2-digit",
                    minute: "2-digit"
                }
            )
            : "";


    /*
     * Status only for messages
     * sent by current user
     */

    const statusHtml =
        isSent
            ? `
                <span
                    class="message-status"
                    data-status
                    data-message-status="${message.messageStatus || "SENT"}"
                >
                    ${getStatusSymbol(
                        message.messageStatus
                    )}
                </span>
            `
            : "";


    wrapper.innerHTML = `

        <div class="message-bubble">

            <span class="message-content">
                ${escapeHtml(message.content)}
            </span>

            <span class="message-meta">

                <span class="message-time">
                    ${time}
                </span>

                ${statusHtml}

            </span>

        </div>

    `;


    messageContainer.appendChild(
        wrapper
    );
}


/* =========================
   MESSAGE STATUS SYMBOL
========================= */

function getStatusSymbol(status) {

    if (status === "READ") {

        return "✓✓";
    }


    if (status === "DELIVERED") {

        return "✓✓";
    }


    return "✓";
}


/* =========================
   UPDATE MESSAGE STATUS
========================= */

function updateMessageStatus(message) {

    if (!message.id) {

        return;
    }


    const wrapper =
        document.querySelector(
            `[data-message-id="${message.id}"]`
        );


    if (!wrapper) {

        return;
    }


    const statusElement =
        wrapper.querySelector(
            "[data-status]"
        );


    if (!statusElement) {

        return;
    }


    const status =
        message.messageStatus ||
        "SENT";


    statusElement.textContent =
        getStatusSymbol(status);


    statusElement.dataset.messageStatus =
        status;


    /*
     * Optional CSS classes
     * for styling DELIVERED / READ
     */

    statusElement.classList.remove(
        "status-sent",
        "status-delivered",
        "status-read"
    );


    if (status === "READ") {

        statusElement.classList.add(
            "status-read"
        );

    } else if (status === "DELIVERED") {

        statusElement.classList.add(
            "status-delivered"
        );

    } else {

        statusElement.classList.add(
            "status-sent"
        );
    }
}


/* =========================
   MARK MESSAGE AS DELIVERED
========================= */

function markMessageAsDelivered(messageId) {

    if (!messageId) {

        return;
    }


    if (
        !stompClient ||
        !stompClient.connected
    ) {

        return;
    }


    console.log(
        "Sending DELIVERED for message:",
        messageId
    );


    stompClient.publish(
        {
            destination:
                "/app/chat.delivered",

            /*
             * Backend expects:
             * Long messageId
             */

            body:
                JSON.stringify(messageId)
        }
    );
}


/* =========================
   MARK MESSAGE AS READ
========================= */

function markMessageAsRead(messageId) {

    if (!messageId) {

        return;
    }


    if (
        !stompClient ||
        !stompClient.connected
    ) {

        return;
    }


    console.log(
        "Sending READ for message:",
        messageId
    );


    stompClient.publish(
        {
            destination:
                "/app/chat.read",

            /*
             * Backend expects:
             * Long messageId
             */

            body:
                JSON.stringify(messageId)
        }
    );
}


/* =========================
   SEND MESSAGE
========================= */

sendButton.addEventListener(
    "click",
    sendMessage
);


messageInput.addEventListener(
    "keydown",
    function (event) {

        if (event.key === "Enter") {

            event.preventDefault();

            sendMessage();
        }
    }
);


function sendMessage() {

    if (!selectedUser) {

        console.warn(
            "No user selected."
        );

        return;
    }


    const content =
        messageInput.value.trim();


    if (!content) {

        return;
    }


    if (
        !stompClient ||
        !stompClient.connected
    ) {

        console.error(
            "WebSocket is not connected."
        );

        return;
    }


    const messageRequest = {

        receiverId:
            selectedUser.id,

        content:
            content
    };


    stompClient.publish(
        {
            destination:
                "/app/chat.send",

            body:
                JSON.stringify(
                    messageRequest
                )
        }
    );


    messageInput.value = "";
}


/* =========================
   WEBSOCKET CONNECTION
========================= */

function connectWebSocket() {

    const socket =
        new SockJS(
            "/ws?token=" +
            encodeURIComponent(token)
        );


    stompClient =
        new StompJs.Client(
            {

                webSocketFactory:
                    () => socket,


                connectHeaders: {
                    Authorization:
                        "Bearer " + token
                },


                debug:
                    function (message) {

                        console.log(
                            "STOMP:",
                            message
                        );
                    },


                onConnect:
                    function () {

                        console.log(
                            "===== STOMP CONNECTED ====="
                        );

                        console.log(
                            "Connected user:",
                            currentUsername
                        );


                        /* =========================
                           RECEIVE MESSAGES
                        ========================= */

                        stompClient.subscribe(

                            "/user/queue/messages",

                            function (message) {

                                const receivedMessage =
                                    JSON.parse(
                                        message.body
                                    );


                                console.log(
                                    "Message received:",
                                    receivedMessage
                                );


                                /*
                                 * Check whether this message
                                 * belongs to the currently
                                 * selected chat.
                                 */

                                const belongsToSelectedChat =
                                    selectedUser &&
                                    (
                                        String(
                                            receivedMessage.senderId
                                        ) ===
                                        String(
                                            selectedUser.id
                                        )

                                        ||

                                        String(
                                            receivedMessage.senderId
                                        ) ===
                                        String(
                                            currentUserId
                                        )

                                        &&

                                        String(
                                            selectedUser.id
                                        ) !==
                                        String(
                                            currentUserId
                                        )
                                    );


                                /*
                                 * Display the message
                                 * only in the active chat
                                 */

                                if (
                                    belongsToSelectedChat
                                ) {

                                    displayMessage(
                                        receivedMessage
                                    );

                                    scrollToBottom();
                                }


                                /*
                                 * If current user is NOT
                                 * the sender:
                                 *
                                 * 1. Message reached receiver
                                 * 2. Mark as DELIVERED
                                 */

                                if (
                                    String(
                                        receivedMessage.senderId
                                    ) !==
                                    String(
                                        currentUserId
                                    )
                                ) {

                                    markMessageAsDelivered(
                                        receivedMessage.id
                                    );


                                    /*
                                     * If sender's chat is
                                     * currently open,
                                     * mark message as READ
                                     */

                                    if (
                                        selectedUser &&
                                        String(
                                            receivedMessage.senderId
                                        ) ===
                                        String(
                                            selectedUser.id
                                        )
                                    ) {

                                        markMessageAsRead(
                                            receivedMessage.id
                                        );
                                    }
                                }
                            }
                        );


                        /* =========================
                           RECEIVE STATUS UPDATES
                        ========================= */

                        stompClient.subscribe(

                            "/user/queue/message-status",

                            function (message) {

                                const statusUpdate =
                                    JSON.parse(
                                        message.body
                                    );


                                console.log(
                                    "Status update:",
                                    statusUpdate
                                );


                                updateMessageStatus(
                                    statusUpdate
                                );
                            }
                        );
                    },


                onStompError:
                    function (frame) {

                        console.error(
                            "STOMP broker error:",
                            frame.headers["message"]
                        );

                        console.error(
                            "Details:",
                            frame.body
                        );
                    },


                onWebSocketError:
                    function (error) {

                        console.error(
                            "WebSocket error:",
                            error
                        );
                    },


                reconnectDelay:
                    5000
            }
        );


    stompClient.activate();
}


/* =========================
   LOGOUT
========================= */

logoutButton.addEventListener(
    "click",
    function () {

        localStorage.removeItem(
            "token"
        );

        localStorage.removeItem(
            "userId"
        );

        localStorage.removeItem(
            "username"
        );

        localStorage.removeItem(
            "email"
        );


        if (
            stompClient &&
            stompClient.connected
        ) {

            stompClient.deactivate();
        }


        window.location.href =
            "/login.html";
    }
);


/* =========================
   UTILITIES
========================= */

function scrollToBottom() {

    messageContainer.scrollTop =
        messageContainer.scrollHeight;
}


function escapeHtml(value) {

    const div =
        document.createElement("div");

    div.textContent =
        value || "";

    return div.innerHTML;
}


/* =========================
   START APPLICATION
========================= */

loadUsers();

connectWebSocket();