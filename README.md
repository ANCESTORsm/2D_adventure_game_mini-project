[WİLDTCHER 1.txt](https://github.com/user-attachments/files/25957279/WILDTCHER.1.txt)
================================================================
WİLDTCHER 1   GAME DOCUMANTATİON
================================================================

---------------------------------------------------------------
B.1  DESIGN DOCUMENT
---------------------------------------------------------------

1. MVC Architecture (high-level)
--------------------------------
Controller
  ├─ GameController
  └─ KeyboardController
        │
        ▼
Model
  └─ GameWorld
       ├─ Player
       │    └─ List<Item> (Weapon, Armor, Potion, CastleKey …)
       └─ … (future entities)

View
  ├─ GameWindow / GamePanel
  └─ ShopPanel

Flow
• Controllers receive keyboard events, mutate the Model
• View queries Model every frame and repaints
• GameController starts / stops Swing Timer loop


2. Threading Strategy
---------------------
Thread / Task                 Purpose
-----------------------------------------------------------------
Swing Event Dispatch Thread   UI painting, input events,
(EDT)                         game loop timer

javax.swing.Timer (10 FPS)    Calls world.update() then repaint()
                              (runs on EDT → no explicit locks)

"save-thread" (background)    SaveManager.save(world)
                              fired when exiting to menu

Race avoidance:
  – Game loop and UI share the EDT
  – Serialization starts only after loop.stop(), so Model is stable


3. Key Class Relationships
--------------------------
GameController  → KeyboardController   (registers callbacks)
KeyboardController → Player, GameWorld (movement & actions)
GameWorld        → Player              (composition)
Player           → List<Item>          (generic inventory)
SaveManager     ⇄ GameWorld            (serialization)
GamePanel       ⇄ GameWorld            (draw HUD & tiles)


4. Java Language Features Used
------------------------------
• Collections : ArrayList for inventory
• Generics    : List<Item>, Weapon / Armor references
• Streams     : inventory.stream().limit(5)… , removeIf(...)
• Serialization: GameWorld & Player implement Serializable


---------------------------------------------------------------
B.2  USER MANUAL
---------------------------------------------------------------

1. Basic Controls
-----------------
W / A / S / D   : Move up / left / down / right
E               : Interact (open shop on 'S' tile)
1 – 5           : Use or equip item in slot 1-5
P               : Pause menu
ESC             : Close dialogs (Swing default)

2. Game Objectives
------------------
1. Explore dungeon, avoid or fight monsters.
2. Collect gold and items.
3. Stand on Merchant tile and press E to open the Shop.
4. Buy Armor and Sword And go fight Dragon
5. Progress is auto-saved when exiting to the menu.
6. When win the dragon go buy Castle Key 
7. You can enter Castle now and go ta bath and press E 
8. Now you win the game

3. Graphical Elements
--------------------------------
[Player sprite]   : controllable hero
[Wall sprite]     : impassable terrain
[Floor sprite]    : walkable tile
[Shop sprite 'S'] : open shop when on tile + E
[Potion icon]     : heals 50 HP
[Armor icon]      : halves incoming damage
[Gold icon]       : game currency


Quick-Start
-----------
1. Run GameLauncher → Start Game.
2. Move with WASD, watch HUD (HP & Gold).
3. Stand on 'S', press E, buy Potion.
4. Press key 1 to drink Potion, HP +50.
5. Press P to pause, Continue to resume.
6. Exit via Pause → Exit to Menu (auto-save).
7. Next launch choose Continue to load save.

Have fun exploring the dungeon!
