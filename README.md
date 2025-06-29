<div align="center">
    <img src="readmeFiles/images/logo-icon.png" alt="Galaxy Trucker" width="500" style="margin-top: 10px">
</div>
<h2 align="center">
    Software Engineering Project 2025
</h2>
<h4 align="center">
    POLITECNICO DI MILANO
</h4>
<p align="center">
    <em>A digital implementation of Galaxy Trucker made by</em><br>
    <a href="https://github.com/RiccardoPaleari">Riccardo Paleari</a><br>
    <a href="https://github.com/j-maio">Jessica Maio</a><br>
    <a href="https://github.com/matteo-mariano00">Matteo Mariano</a><br>
    <a href="https://github.com/clanciano">Christian Lanciano</a>
</p>

## 🕹️ Project


This project is a `Java 23` version of [**Galaxy Trucker**](https://www.craniocreations.it/prodotto/galaxy-trucker) game by [**Cranio Creations**](https://www.craniocreations.it)
- Working with **Client-Server** architecture 🌐
- Supports **2 - 4 players** 👥
- Based on `MVC` design pattern (`Model-View-Controller`) 💻

**It contains**:
- Server and Client `.jar files`
- Implementation and tests `source code`
- `Java Documentation`
- Complete [**`UML` class diagram**](deliverables/final/model-class-diagram.png)
- **`UML` sequence diagram** of following actions:
  - [Join a game](deliverables/sd-1-game-access.png)
  - [Draw a components from table](deliverables/sd-2-attach-component.png)
  - [Attach component to spaceship](deliverables/sd-3-draw-component.png)

All players can use a **Terminal User Interface** (`TUI`) or a **Graphic User Interface** (`GUI`).

A game can also host `TUI` clients and `GUI` clients **together**.

### ⚙️ Tools


| Library  | Utility                                              |
|----------|------------------------------------------------------|
| `Maven`  | Java **build** automation and project **management** |
| `JUnit`  | Unit **testing** framework                           |
| `JavaFX` | UI toolkit to support **GUI**                        |

## 🛸 Features


We've implemented the main **basic** features and **3 additional** features:

| Feature                              | Implemented |
|--------------------------------------|:-----------:|
| Complete Rules                       |      ✅      |
| RMI Connection                       |      ✅      |
| TCP Connection                       |      ✅      |
| TUI                                  |      ✅      |
| GUI                                  |      ✅      |
| First Flight                         |      ✅      |
| Multiple Games                       |      ✅      |
| Resilience to Clients disconnections |      ✅      |
| Server Persistence                   |      ⛔      |

[Project Requirements PDF](readmeFiles/documents/requirements.pdf)

## 🔧 How to Use

The project was made using **Java 23**: it is required to run the application jars.

**From Intellij IDEA (Maven required)**

1. Open Terminal on project directory
2. Run `mvn clean`
3. Run `mvn package`
4. Go to directory `/target`
5. Launch Server:
   ```bash
   java -jar PSP52-1.0-server.jar
   ```
   Options:
    - `--rmi-port`: sets custom RMI port (default 1099)
    - `--socket-port`: sets custom TCP port (default 45000)
6. Launch Client (`TUI`):
   ```bash
   java -jar PSP52-1.0-client.jar --cli
   ```
7. Launch Server (`GUI`):
   ```bash
   java -jar PSP52-1.0-client.jar
   ```

**From Repo clone**

1. Download Server, CLI and GUI jar files from `/deliverables/final/jar` folder
2. Open Terminal on project directory
3. Launch Server:
   ```bash
   java -jar PSP52-1.0-server.jar
   ```
   Options:
  - `--rmi-port`: sets custom RMI port (default 1099)
  - `--socket-port`: sets custom TCP port (default 45000)
4. Launch Client (`TUI`):
   ```bash
   java -jar PSP52-1.0-client.jar --cli
   ```
5. Launch Server (`GUI`):
   ```bash
   java -jar PSP52-1.0-client.jar
   ```

[**Game Rules (EN)**](readmeFiles/documents/galaxy-trucker-rules-en.pdf) - [**Regole del Gioco (IT)**](readmeFiles/documents/galaxy-trucker-rules-it.pdf)


## 📸 Game Screenshots


Here some **screenshots** from `TUI` and `GUI` during game phases:
- Connection
<div style="display: flex; justify-content: center; gap: 20px;">
    <img src="readmeFiles/images/logo-icon.png" alt="GUI connection" width="200">
    <img src="readmeFiles/images/logo-icon.png" alt="TUI connection" width="200">
</div>

- Login / Sing Up
<div style="display: flex; justify-content: center; gap: 20px;">
    <img src="readmeFiles/images/logo-icon.png" alt="GUI login / sing up" width="200">
    <img src="readmeFiles/images/logo-icon.png" alt="TUI login / sing up" width="200">
</div>

- Lobby
<div style="display: flex; justify-content: center; gap: 20px;">
    <img src="readmeFiles/images/logo-icon.png" alt="GUI lobby / sing up" width="200">
    <img src="readmeFiles/images/logo-icon.png" alt="TUI lobby / sing up" width="200">
</div>

- Building Spaceship
<div style="display: flex; justify-content: center; gap: 20px;">
    <img src="readmeFiles/images/logo-icon.png" alt="GUI building spaceship / sing up" width="200">
    <img src="readmeFiles/images/logo-icon.png" alt="TUI building spaceship / sing up" width="200">
</div>

- Adventure
<div style="display: flex; justify-content: center; gap: 20px;">
    <img src="readmeFiles/images/logo-icon.png" alt="GUI adventure / sing up" width="200">
    <img src="readmeFiles/images/logo-icon.png" alt="TUI adventure / sing up" width="200">
</div>

- End Game
<div style="display: flex; justify-content: center; gap: 20px;">
    <img src="readmeFiles/images/logo-icon.png" alt="GUI end game / sing up" width="200">
    <img src="readmeFiles/images/logo-icon.png" alt="TUI end gam / sing up" width="200">
</div>