## Zombie Apocalypse Simulation - Extended

A Java console-based survival simulation. Ten Survivors that are a mix of ordinary people and three specialized subclasses. That war fighting a random-sized horde of zombies over a series of days. Each day, survivors eat, heals, use their unique special abilities, and fight zombies one-on-one. The simulation ends when either all survivors or zombies are gone.

Built from Unit 9: Inheritance and Polymorphism, extending the Unit 6 Zombie Simulation with new Person subclasses.

Assignment at North Hennepin Community College

Course: CSCI 2001-52 Object Oriented Programming

Fall Semester 2026

----
## Features

- **Polymorphic roster** - A single Person[] holds base Person objects alongside ShieldBearer, Sniper, and DemolitionsExpert subclasses
    - Three specialized classes, each with a new state and behavior:
        - ShieldBearer - deploys a shield that absorbs damage for 3 rounds or 5 damage
        - Sniper - limited rifle ammo and a cooldown, fires high-lethality long shots
        - DemolitionsExpert - limited grenades that kill 1-5 zombies at once
    - Polymorphic ability dispatch - Main calls p.specialAbility(zombies) for every survivor without needing to know their type
    - Per-round and end of run reporting - subclass-specific state(rifle ammo, grenades, shield status) surfaced via instanceof + downcasting
    - No magic numbers - all constants live in GameConfig
    - Clean SRP separation
        - Person - handles state
        - Battle - resolves combat
        - Main - coordinates the simulation
        - RandomUtil - handles randomness

---
### Project Structure

- zombie-apocalypse/
    - Main.java                  - Simulation loop + reporting
    - Person.java                - Base survivor state + polymorphic hooks
    - ShieldBearer.java          - Person subclass — defensive
    - Sniper.java                - Person subclass — ranged
    - DemolitionsExpert.java     - Person subclass — AoE
    - Zombie.java                - Zombie state
    - Battle.java                - Combat rules
    - GameConfig.java            - All game constants
    - RandomUtil.java            - Random number helpers
 
---
### How the simulation works

Each day runs the following phases in order:

  1. Food phase — every living survivor tries to eat. If injured, they eat for healing (+2 HP, costs 1 food). Otherwise they eat normally (1 food). With no food, they take starvation damage.

  2. Medkit phase — injured survivors use a medkit if available (+5 HP).

  3. Special abilities phase — each living survivor fires their subclass-specific ability via the polymorphic Person.specialAbility(zombies) hook:

      - DemolitionsExpert throws a grenade (if any left) at the horde

      - Sniper fires a long shot at the first living zombie (if rifle ammo + off cooldown)

      -  ShieldBearer deploys its shield (if not shielded + off cooldown)

  4. Combat phase — each living survivor fights the first living zombie via Battle.fight(person, zombie).

  5. Status summary — living counts for both sides.

The loop ends when either side is wiped out.

---
### Combat Rules

Each survivor fights a zombie using the best available weapon, in priority order:

| Weapon | Hit Chance | On hit | On Miss
| :--- | :--- | :--- | :--- |
| `Shotgun` | 1 in 3 | instant kill | 5 damage (minus armor)
| `Pistol` | 1 in 5 | 1 in 3 crit (instant kill), else 2 damage | 1 in 2 zombie crit (instant kill), else 1 damage
| `Knife` | 1 in 2 | instant kill | 1 in 2 instant death 
| `Fists` | 1 in 3 | 1 in 10 crit (instant kill), else 1 damage | 1 in 2 instant death


Additional mechanics:

  - Dodge (1 in 3) — cancels a miss-retaliation before it lands
  - Armor (starts at 3) — reduces non-critical damage (floor 0)

Zombies start with 4 HP, so two non-critical pistol hits or one crit kills them.

---

### The Subclasses

- **ShieldBearer** - defensive "I'll protect the group."
  - New State: shieldInUse, roundsRemaining, damageAbsorbed, cooldownRemaining
  - New Behavior: deployShield() - raises a shield for 3 rounds or until it absorbs 5 damage (whichever comes first)
  - Overrides:
    - combatUpdate() - regens 1 HP per shielded tick, ticks the round timer, manages cooldown
    - takeDamage(int) - routes incoming damage through the shield first, overflow hits HP
    - specialAbility(Zombie[]) - deploys proactively when off cooldown
  - Design tradeoff: A shielded ShieldBearer cannot attack that tick (Battle.canAttack returns false), but the zombie still swings, so the shield actually has something to absorb.
 
- **Sniper** - ranged "I'll take the shot from here."
  - New State: rifleAmmo, cooldownRemaining
  - New Behavior: tryLongshot(Zombie) - 1 in 2 hit, 1 in 4 crit, 3 damage otherwise
  - Overrides:
    - combatUpdate() - ticks the rifle cooldown
    - specialAbility(Zombie[]) - fires a long shot at the first living zombie
  - Design tradeoff: High damage and instant-kill potential, but limited ammo (5 shots) and a cooldown between shots.

- **DemolitionsExpert** - AoE "I'll handle the crowd."
  - New State: grenades (starts at 2)
  - New Behavior: throwGrenade(Zombie[]) - kills 1 to 5 living zombies at once
  - Overrides:
    - specialAbility(Zombie[]) - throws a grenade at the horde
  - Design tradeoff: One-shot multi-kill, but only two grenades total per run.
 
---
### Polymorphism - How it's demonstrated

1. Polymorphic collection
  Main Builds a Person[] that holds a mix of base Person and all three subclasses:
<img src="Screenshot 2026-12-15 142940.png" alt="Terminal Output" width="400"/>
The array type stays Person - there is no subclass-specific typing in the collection itself.

2. Runtime type checking with instanceof
  Subclass-specific state is surfaced in the reporting methods:
<img src="Screenshot 2026-12-15 143059.png" alt="Terminal Output" width="400"/>
  and in Battle.canAttack:
<img src="Screenshot 2026-12-15 143130.png" alt="Terminal Output" width="400"/>

3. Polymorphic behavior dispatch
   The coordinator (Main) avoids instanceof entirely by calling a polymorphic hook:
<img src="Screenshot 2026-12-15 143225.png" alt="Terminal Output" width="400"/>

---
### Sample Output

[View Output](Ouput Terminal - Unit 9.txt)

---
## Acknowledgments

- **Specification:** *Intro to Zombie — Person and Zombie Classes* (D2L) and *Unit 6 Study Guide — Classes*
- **Course:** Class lecture notes
- **Textbook:** *Java: How to Program — An Objects Neutral Approach*, 12th Edition, by Paul Deitel and Harvey Deitel. ISBN: 978-0-13-759849-6
- **Language:** Java 17+
- **Libraries:** None — this project uses only the Java Standard Library
