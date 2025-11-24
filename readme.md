# Devil May Crawl

**Devil May Crawl** is a 2D, grid-based dungeon crawler built entirely in Java with JavaFX. Inspired by the *Devil May Cry* series, it combines fast decision-making with strategic, turn-based gameplay. I designed both the game engine and user interface from the ground up using object-oriented principles and design patterns for scalability and clarity.

---

## 🎮 Gameplay Overview
- 💰 **Collect Treasure** to earn +100 points each.
- 💎 **Find Devil Trigger Fragments** for an extra +50 points boost. 
- 👹 **Avoid or confront enemies** — one hit, and it’s game over.  
- 🚪 **Reach the exit** to progress to the next level.  
- ⚔️ **Choose your difficulty:** Easy mode for a slower pace or Hard mode for faster, smarter enemies.

---

## 🧠 Technical Overview
Designed and implemented a full-scale 2D grid-based game using Java and JavaFX. Built a responsive UI and underlying game engine following the **Model–View–Controller (MVC)** and **Observer** design patterns to decouple logic from visuals.

Core features include:
- **Dynamic board updates:** Player movement, enemy AI, and treasure pickups all trigger observer notifications for real-time UI updates.  
- **Collision system:** Each interaction (hero meets enemy, enemy eats treasure, etc.) returns a unique outcome that drives game logic.  
- **Difficulty selection:** Easy vs. Hard mode alters enemy speed and game rules.  
- **Modularity:** Every game piece (Hero, Enemy, Treasure, Wall, Exit, and a custom piece) implements shared interfaces for consistent behavior.  
- **Clean architecture:** Clear separation between backend logic and frontend display for maintainability and scalability.

---

## 📸 Screenshots

<p align="center">
  <img src="https://github.com/user-attachments/assets/efff4326-967c-4ad3-8ff0-9f8c8bb6ee52" width="450" alt="Main Menu">
</p>

<p align="center">
  <img src="https://github.com/user-attachments/assets/134066ab-169e-46ac-a42c-fe9918deb5ff" width="450" alt="Gameplay">
</p>
