\# Real-Time Chat Application



A full-stack real-time chat application built using Spring Boot, WebSocket, STOMP, MySQL, JWT authentication, HTML, CSS, and JavaScript.



\## Features



\- User Registration and Login

\- JWT Authentication and Authorization

\- Secure Password Encryption

\- Real-Time Messaging using WebSocket and STOMP

\- One-to-One Private Chat

\- Persistent Chat History

\- Message Delivery Status

\- Read Receipts

\- User Search

\- Online and Offline User Status

\- Automatic WebSocket Reconnection

\- Responsive Chat Interface

\- Secure REST APIs



\## Technologies Used



\### Backend

\- Java 21

\- Spring Boot

\- Spring Data JPA

\- Spring Security

\- WebSocket

\- STOMP

\- JWT Authentication

\- Hibernate

\- Maven



\### Database

\- MySQL



\### Frontend

\- HTML

\- CSS

\- JavaScript

\- Fetch API

\- SockJS

\- STOMP.js



\## Project Architecture



The application follows a layered architecture:



\- Controller Layer - Handles HTTP and WebSocket requests

\- Service Layer - Contains business logic

\- Repository Layer - Handles database operations

\- Entity Layer - Represents database tables

\- DTO Layer - Transfers request and response data

\- Security Layer - Handles JWT authentication and authorization

\- WebSocket Layer - Handles real-time communication



\## Main Features Explanation



\### Real-Time Messaging



The application uses WebSocket and STOMP for instant communication between users.



When a user sends a message:



1\. The frontend publishes the message to the WebSocket server.

2\. The backend authenticates the user using JWT.

3\. The message is processed by the service layer.

4\. The message is stored in MySQL.

5\. The receiver gets the message instantly through a private WebSocket queue.



\### Message Status



Messages support different statuses:



\- ✓ Sent

\- ✓✓ Delivered

\- ✓✓ Read



\### Security



The application uses JWT-based authentication.



Users must log in to receive a JWT token. The token is used to access protected REST APIs and authenticate WebSocket connections.



\## Database



The application uses MySQL to store:



\- Users

\- Conversations

\- Conversation Participants

\- Messages

\- Message Status



\## How to Run the Project



\### Prerequisites



\- Java 21

\- MySQL

\- Maven

\- Git



\### Steps



1\. Clone the repository.



```bash

git clone YOUR\_GITHUB\_REPOSITORY\_URL

