/**
 * **NEW**
 * Sniper extends Person.
 * 
 * Design:
 *  - NEW state: rifle ammo, cooldown timer.
 *  - New Behavior: tryLongShot(Zombie) - high-lethality, slow-cycling attack.
 *  - OVERRIDES combatUpdate() to tick the cooldown each round.
 *  - OVERRIDES specialAbility() to fire a long shot at the first living zombie.
 * Sniper
 */

public class Sniper extends Person {

    private int rifleAmmo;
    private int cooldownRemaining;

    public Sniper(String name) {
        super(name);
        this.rifleAmmo = GameConfig.SNIPER_STARTING_RIFLE_AMMO;
    }

    /**
     * Attempts a long shot at the given zombie if ammo and cooldown allow.
     * 
     * @param z the target zombie
     * @return true if a shot was fired (hit or miss)
     */
    public boolean tryLongShot(Zombie z) {
        if (rifleAmmo <= 0 || cooldownRemaining > 0) return false;
        rifleAmmo--;
        cooldownRemaining = GameConfig.SNIPER_SHOT_COOLDOWN;

        System.out.println(" [Sniper] " + getName() + " lines up a long shot ("
                + rifleAmmo + " rifle ammo left).");

        boolean hit = RandomUtil.chance(GameConfig.SNIPER_HIT_CHANCE);
        if (!hit) {
            System.out.println(" [Sniper] long shot misses.");
            return true;
        }
        if (RandomUtil.chance(GameConfig.SNIPER_CRIT_CHANCE)) {
            System.out.println(" [Sniper] CRITICAL long shot - instant kill!");
            z.setHealth(0);
            z.setLiving(false);
        } else {
            System.out.println(" [Sniper] long shot hits for "
                    + GameConfig.SNIPER_DAMAGE + " dmg.");
            z.setHealth(z.getHealth() - GameConfig.SNIPER_DAMAGE);
            if (z.getHealth() <= 0) { z.setHealth(0); z.setLiving(false);}
        }
        return true;
    }

    /**    
     * Sniper's special ability: attempt a long shot at the first living zombie.
     * The cooldown tick itself happens in combatUpdate(), not here.
     * Called once per day by Main via the polymorphic Person. specialAbility hook.
     */
    @Override 
    public void specialAbility(Zombie[] horde) {
        for (Zombie z : horde) {
            if (z.isLiving()) {
                tryLongShot(z);
                return;
            }
        }
    }

    /** Decrements the rifle cooldown by one round. */
    @Override 
    public void combatUpdate() {
        if (cooldownRemaining > 0) cooldownRemaining--;
    }

    public int getRifleAmmo()           { return rifleAmmo; }
    public int getCooldownRemaining()   { return cooldownRemaining; }
    
}
