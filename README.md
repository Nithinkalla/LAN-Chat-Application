🔹 1. Overview

This project is a Java-based LAN Chat Application that allows multiple people to chat with each other over the same Wi-Fi network.

One person runs the Server → acts as the "Room creator".

Others run the Client → they connect to the server and join the chat room.

Each client provides a username so messages show who sent them.

The UI is built with Java Swing, making it user-friendly and easy to use.

🔹 2. Tech Stack

Language: Java

Libraries:

java.net (for sockets → network communication)

java.io (for input/output streams → send/receive messages)

javax.swing (for UI components → chat window, buttons, text area)

Networking Concept: Socket Programming

ServerSocket → runs on host machine, listens for incoming clients

Socket → each client connects to the server’s socket

Multithreading → server handles multiple clients simultaneously

🔹 3. Features

✅ Create Room (Server)

Run the Server → starts listening on a specific port.

Displays connected users in the console.

✅ Join Room (Client)

User enters:

Server IP (e.g., 192.168.1.100)

Port (e.g., 1234)

Username (e.g., "Nithin")

The client joins the chat room.

✅ Chat with Friends

Messages are broadcast to all connected clients.

Each message shows the username of the sender.

✅ Swing UI

Chat Window with:

Message display area

Input text box

Send button

✅ Same Wi-Fi Support

As long as everyone is connected to the same Wi-Fi network, they can chat using the local IP of the server machine.

🔹 4. System Architecture
      ┌─────────────┐
      │   Server    │
      │ (creates room, 
      │ listens on port) 
      └─────┬───────┘
            │
 ┌──────────┼───────────┐
 │          │           │
 ▼          ▼           ▼
Client A   Client B    Client C
(Nithin)   (Rahul)     (Aisha)


Server: Handles all clients. When a client sends a message, the server relays it to all other clients.

Clients: Connect to the server, send/receive messages in real time.

🔹 5. Steps to Run

Compile both files:

javac ChatServer.java
javac ChatClient.java


Start the Server on one computer (Wi-Fi connected):

java ChatServer


Server starts listening on port 1234.

Shows "Server started..."

On each Client device:

java ChatClient


A UI pops up → enter:

Server IP (e.g., 192.168.1.100)

Port (e.g., 1234)

Your name

Start chatting 🎉

🔹 6. Project Files

ChatServer.java → The main server file (handles all connections & broadcasts messages).

ChatClient.java → The client-side UI (allows users to send/receive messages).

🔹 7. Future Enhancements

✅ Add encryption for secure chats

✅ Add file sharing

✅ Add emoji/sticker support

✅ Add private chat rooms
