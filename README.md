# IS1 Audio Playback System

This is a university project developed for the **Information Systems 1 (IS1)** course.  
The system is built using Java EE technologies and follows a modular client-server architecture.  
It enables management and playback of audio recordings with support for user interactions and background worker processing.

---

## 📁 Project Structure

- `Server/` – Java EE server-side logic. Handles business logic, database access, and JMS messaging.
- `Klijent/` – Java Swing client application used by end-users to interact with the system.
- `radnik1/`, `radnik2/`, `radnik3/` – Worker applications that simulate background tasks (e.g., listening to audio).
- `baze/` – (Optional) SQL scripts or database exports.

---

## ⚙️ Technologies Used

- **Java EE (Jakarta)** – Enterprise Java APIs
- **JPA (Java Persistence API)** – For ORM and database interaction
- **JMS (Java Message Service)** – For messaging between server and workers
- **GlassFish Server** – Java EE application server
- **NetBeans** – Recommended IDE
- **MySQL** – (or any relational DB, depending on your setup)

---

## 🚀 How to Run the Project

1. **Import all projects** into NetBeans (Server, Klijent, radnici).
2. **Set up the database**: create tables and populate initial data if necessary.
3. **Deploy `Server/` to GlassFish.**
4. **Configure JMS resources** on the GlassFish server (queues for workers).
5. **Run `Klijent/`** to use the main interface.
6. **Run `radnik1`, `radnik2`, `radnik3`** as background workers (each connects to its own queue).

---

## 🧩 Features

- User login and interaction through the client application
- Audio recording management and playback tracking
- Favorite audio recordings
- Real-time background processing with JMS and workers
- Server-side logging and stat tracking

---

## ✅ Requirements

- JDK 8 or higher
- GlassFish 5 or Payara
- MySQL or other RDBMS
- NetBeans (or other IDE supporting Java EE)

---

## 📚 License

This project was developed for educational purposes.  
Feel free to explore, fork, or adapt the code with credit.

---

## ✍️ Author

Dusan Grabovic  
University course: Information Systems 1 (IS1)  
Year: 2025
