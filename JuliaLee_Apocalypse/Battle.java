/** Requirement:
 * Battle resolves combat between a Person and a Zombie.
 * SRP: Applies combat rules. Modifies Person and Zombie state, but does NOT store state itself.
 * 
 * Gun rules:
 *  - 1 in 5 chance to hit zombie.
 *  - If hit: 1 in 3 chance instant kill, else 2 damage.
 *  - 2 normal hits or 1 critical = zombie dead
 *  - If miss: 1 in 2 chance zombie instant-kills person, else 1 damage
 *  - Each shot uses 1 ammo
 * 
 * Melee rules:
 *  - 1 in 3 chance to hit zombie
 *  - If hit: 1 in 10 chance instant kill, else 1 damage
 *  - If miss: person dies
 * 
 * Added
 *  - Knife: 1-in-2 hit, instant kill on hit.
 *  - Shotgun: 1-in-3 hit, instant kill on hit, damage on miss.
 *  - Dodge: May cancel any non-critical hit before it lands.
 *  - Armor: reduces non-critical damage (floor 0).
 * 
 * public entry point:
 *  -   fight(Person, Zombie) : boolean - dispatches to the best available weapon
 *      (shotgun -> pistol -> knife -> fists) and returns true if the person wins.
 */

/** **NEW** Unit 9 pattern
 *  - combatUpdate() is called at the top of every weapon loop body for BOTH participants, so subclass state
 * (ShieldBearer shield, Sniper cooldown) ticks per combat round.
 * Damage to a person is routed through p.takeDamage(actual) so
 * ShieldBearer can absorb it with its shield.
 * - A ShieldBearer whose shield is up cannot attack this tick (canAttack guard).
 */


public class Battle {

    /**
     * Main combat dispatcher. Picks the best available weapon and runs the first fight loop until the zombie or the person dies.
     * 
     * Priority:
     * 1. Shotgun (if shells > 0)
     * 2. Pistol  (if ammo > 0)
     * 3. Knife   ( if hasKnife)
     * 4. Fists   (fallback)
     * 
     * @param p the person fighting
     * @param z the zombie being founght
     * @return true if the person kills the zombie (and survives), false if the person dies
     */
    public static boolean fight(Person p, Zombie z) {
        // Priority: 1st: Shotgun 2nd: Pistol 3rd: Knife 4th: Fist
        while (p.isLiving() && z.isLiving()) {
            if (p.getShells() > 0) {
                shotgunBattle(p, z);
            } else if (p.getAmmo() > 0) {
                gunBattle(p, z);
            } else if (p.hasKnife()) {
                knifeBattle(p, z);
            } else {
                fistBattle(p, z);
            }
        }
        return p.isLiving();
    }

    /**
     * Resolves a shotgun battle. Instantly kills the zombie on hit.
     * On miss: dodge check first, then SHOTGUN_MISS_DAMAGE (reduced by armor).
     * Each shot consumes one shell.
     * 
     * @param p the person firing
     * @param z the zombie being fought
     */
    // Shotgun - instant kill on hit
    private static void shotgunBattle(Person p, Zombie z) {
        while (p.isLiving() && z.isLiving() && p.getShells() > 0) {
            z.combatUpdate();

            if (canAttack(p)) {
                p.setShells(p.getShells() - 1);

                boolean hit = RandomUtil.chance(GameConfig.SHOTGUN_HIT_CHANCE);
                p.recordShells(hit);

                if (hit) {
                    z.setHealth(0);
                    z.setLiving(false);
                } else {
                    if (RandomUtil.chance(p.getDodge())) {
                        p.recordDodge();
                    } else {
                        int dealt = applyDamageToPerson(p, GameConfig.SHOTGUN_MISS_DAMAGE, "gun");
                        if (!p.isLiving()) {
                            p.die("killed by zombie (shotgun miss)", dealt);
                        }
                    }
                }
            } else {
                // Shielded ShieldBearer skips its attack, but the zombie still swings/ the shield absorbs via takeDamage.
                if (RandomUtil.chance(p.getDodge())) {
                    p.recordDodge();
                } else {
                    int dealt = applyDamageToPerson(p,GameConfig.SHOTGUN_MISS_DAMAGE, "gun");
                    if (!p.isLiving()) {
                        p.die("killed by zombie (shotgun miss)", dealt);
                    }
                }
            }

            p.combatUpdate();
            // **NEW** per-tick update for the person runs AFTER damage resolution
            // so an active shield is still up during this tick's takeDamage.
        }  
    }

    /**
     * Resolves a pistol battle using rules
     * Loops until one side dies or the person runs out of ammo.
     * Each shot consumes one round(ammo).
     * 
     * @param p the person firing
     * @param z the zombie being fought
     */
    // Pistol
    private static void gunBattle(Person p, Zombie z) {
        while (p.isLiving() && z.isLiving() && p.getAmmo() > 0) {
            z.combatUpdate();

            if (canAttack(p)) {
                p.setAmmo(p.getAmmo() - 1);
                
                boolean hit = RandomUtil.chance(GameConfig.GUN_HIT_CHANCE);
                p.recordShot(hit);
                
                if (hit) {
                    if (RandomUtil.chance(GameConfig.GUN_CRITICAL_CHANCE)) {
                        z.setHealth(0);
                        z.setLiving(false);
                    } else {
                        z.setHealth(z.getHealth() - GameConfig.GUN_DAMAGE);
                        if (z.getHealth() <= 0) {
                            z.setHealth(0);
                            z.setLiving(false);
                        }
                    }
                } else {
                    // dodge
                    if (RandomUtil.chance(p.getDodge())) {
                        p.recordDodge();
                    } else if (RandomUtil.chance(GameConfig.GUN_ZOMBIE_CRIT_CHANCE)) {
                        int dmg = p.getHealth();
                        p.recordDamageTaken(dmg, "gun");
                        p.die("killed by zombie (gun-miss critical)", dmg);
                    } else {
                        int dealt = applyDamageToPerson(p, GameConfig.GUN_ZOMBIE_DAMAGE, "gun");
                        if (!p.isLiving()) {
                            p.die("killed by zombie (gun miss)", dealt);
                        }
                    }
                }
            } else {
                // Shielded ShieldBearer skips its attack, zombie still swings/
                if (RandomUtil.chance(p.getDodge())) {
                    p.recordDodge();
                } else if (RandomUtil.chance(GameConfig.GUN_ZOMBIE_CRIT_CHANCE)) {
                    int dmg = p.getHealth();
                    p.recordDamageTaken(dmg, "gun");
                    p.die("killed by zombie (gun-miss critical)", dmg);
                } else {
                    int dealt = applyDamageToPerson(p, GameConfig.GUN_ZOMBIE_DAMAGE, "gun");
                    if (!p.isLiving()) {
                        p.die("killed by zombie (gun miss)", dealt);
                    }
                }
            }
            p.combatUpdate();
        }
    }

    /**
     * Resolves a knife battle. Instantly kills the zombie on hit.
     * On miss: dodge first, then MELEE_MISS_DEATH_CHANCE (1-in-2 instant death).
     * 
     * @param p the person swinging
     * @param z the zombie being fought
     */
    // knife melee
    private static void knifeBattle(Person p, Zombie z) {
        while (p.isLiving() && z.isLiving()) {
            z.combatUpdate();

            if (canAttack(p)) {
                boolean hit = RandomUtil.chance(GameConfig.KNIFE_HIT_CHANCE);
                p.recordKnifeSwing(hit);

                if (hit) {
                    z.setHealth(0);
                    z.setLiving(false);
                    p.recordKnifeKill();
                } else {
                    if (RandomUtil.chance(p.getDodge())) {
                        p.recordDodge();
                    } else if (RandomUtil.chance(GameConfig.MELEE_MISS_DEATH_CHANCE)) {
                        int dmg = p.getHealth();
                        p.recordDamageTaken(dmg, "melee");
                        p.die("killed by zombie (knife miss)", dmg);
                    }
                }
            } else {
                // Shielded ShieldBearer skips its attack, zombie still swings.
                if (RandomUtil.chance(p.getDodge())) {
                    p.recordDodge();
                } else if (RandomUtil.chance(GameConfig.MELEE_MISS_DEATH_CHANCE)) {
                    int dmg = p.getHealth();
                    p.recordDamageTaken(dmg,"melee");
                    p.die("killed by zombie (knife miss)", dmg);
                }
            }

            p.combatUpdate();
        }
    }

    /**
     * Resolves a fist battle using the melee rules
     * On hit: 1-in-10 chance instant kill, otherwise MELEE_DAMAGE.
     * On miss: dodge first, then MELEE_MISS_DEATH_CHANCE(1-in-2 instant death).
     * 
     * @param p the person swinging
     * @param z the zombie being fought
     */
    // Fist Melee
    private static void fistBattle(Person p, Zombie z) {
        while (p.isLiving() && z.isLiving()) {
            z.combatUpdate();

            if (canAttack(p)) {
                if (RandomUtil.chance(GameConfig.MELEE_HIT_CHANCE)) {
                    if (RandomUtil.chance(GameConfig.MELEE_CRITICAL_CHANCE)) {
                        z.setHealth(0);
                        z.setLiving(false);
                    } else {
                        z.setHealth(z.getHealth() - GameConfig.MELEE_DAMAGE);
                        if (z.getHealth() <= 0) {
                            z.setHealth(0);
                            z.setLiving(false);
                        }
                    }
                } else {
                    // Dodge first
                    if (RandomUtil.chance(p.getDodge())) {
                        p.recordDodge();
                    } else if (RandomUtil.chance(GameConfig.MELEE_MISS_DEATH_CHANCE)) {
                        int dmg = p.getHealth();
                        p.recordDamageTaken(dmg, "melee");
                        p.die("killed by zombie (melee miss)", dmg);
                    }
                }
            } else {
                // Shield ShieldBearer skips its attack, zombie still swings
                if (RandomUtil.chance(p.getDodge())) {
                    p.recordDodge();
                } else if (RandomUtil.chance(GameConfig.MELEE_MISS_DEATH_CHANCE)) {
                    int dmg = p.getHealth();
                    p.recordDamageTaken(dmg, "melee");
                    p.die("killed by zombie (melee miss)", dmg);
                }
            }

            p.combatUpdate();
        }    
        
    }

    /**
     * A ShieldBearer with an active shield spends the tick defending and cannot attack. All other persons can attack.
     */
    private static boolean canAttack(Person p) {
        return !(p instanceof ShieldBearer sb && sb.isShielded());
    }

    /**
     * Applies damage to a person, after armor.
     * Dodge must be handled by the caller BEFORE calling this method.
     * 
     * @param p the person taking damage
     * @param rawDamage raw damage before armor
     * @param source "gun" or "melee" - used for stat tracking
     * @return actual damage dealt after dodge and armor (0 if dodged or absorbed)
     */


    private static int applyDamageToPerson(Person p, int rawDamage, String source) {
        int afterArmor = Math.max(0, rawDamage - p.getArmor());
        int before = p.getHealth();
        p.takeDamage(afterArmor); // routes through ShieldBearer override
        int actual = before - p.getHealth();
        p.recordDamageTaken(actual, source);
        return actual;

    }

}


