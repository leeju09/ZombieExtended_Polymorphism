/**
 * **NEW**
 * ShiledBearer extends Person
 * Design:
 *  - NEW state: shields rounds, absorbed damage, cooldown.
 *  - New Behavior: deployShield() - a defensive ability Person lacks.
 *  - OVERRIDES combatUpdate() to regen + tick the shield/cooldown.
 *  - OVERRIDES takeDamage() so incoming damage hits the shield first.
 *  - OVERRIDES specialAbility() to deploy the shield proactively when hurt.
 * 
 *  - Protect for 3 rounds or up to 5 damage, whichever comes first.
 *  - Cannot attack while shielded 
 *  - Heals up to 1 HP per combat tick while shielded.
 * ShieldBearer
 */

public class ShieldBearer extends Person {
    
    private boolean shieldInUse;
    private int roundsRemaining;
    private int damageAbsorbed;
    private int cooldownRemaining;

    public ShieldBearer(String name) { super(name); }

    /**
     * Deploys the shield if not already up and not on cooldown.
     * 
     * @return true if the shield was raised; false if refused
     */
    public boolean deployShield() {
        if (shieldInUse) {
            System.out.println(" [ShieldBearer] " + getName() + " already shielded.");
            return false;
        }
        if (cooldownRemaining > 0) {
            System.out.println(" [ShieldBearer] " + getName() + " on cooldown (" + cooldownRemaining + " round(s) left.");
            return false;
        }
        shieldInUse = true;
        roundsRemaining = GameConfig.SHIELD_ROUNDS;
        damageAbsorbed = 0;
        System.out.println(" [ShieldBearer] " + getName() + " raised shield! ("
                + GameConfig.SHIELD_ROUNDS + " rounds / "
                + GameConfig.SHIELD_DAMAGE_CAP + " dmg cap)");
        return true;
    }

    /* **NEW**
    * ShieldBearer's special ability: raise the shield proactively when hurt and off cooldown. Full-health ShieldBearers wait until they take damage.
    * Called once per day by Main via the polymorphic Person. specialAbility hook.
    */
   @Override 
   public void specialAbility(Zombie[] horde) {
    if (!isShielded() && getCooldownRemaining() == 0) {
                deployShield();
        }
   }

    /**
     * **NEW**
     * Per-tick update. Regen 1 HP and decrement round timer if shielded;
     * decrement cooldown otherwise. Called by Battle at the top of every tick.
     */
    @Override 
    public void combatUpdate() {
        if (shieldInUse) {
            int before = getHealth();
            setHealth(Math.min(getHealth() + GameConfig.SHIELD_HEAL_PER_TICK,
                                GameConfig.PERSON_STARTING_HEALTH));
            if (getHealth() > before) {
                System.out.println(" [ShieldBearer] " + getName()
                        + " regens to " + getHealth() + " HP.");
            }
            roundsRemaining--;
            if (roundsRemaining <= 0) endShield("3 rounds elapsed");
        } else if (cooldownRemaining > 0) {
            cooldownRemaining--;
            if (cooldownRemaining == 0) {
                System.out.println(" [ShieldBearer] " + getName()
                        + "'s shield is ready again.");
            }
        }
    }

    /**
     * Routes incoming damage through the shield first, then HP.
     * Shield absorbs up to SHIELD_DAMAGE_CAP total; overflow hits HP.
     */
    @Override 
    public void takeDamage(int amount) {
        if (!shieldInUse) { super.takeDamage(amount); return;}
        int capacity = GameConfig.SHIELD_DAMAGE_CAP - damageAbsorbed;
        int absorbed = Math.min(amount, capacity);
        damageAbsorbed += absorbed;
        System.out.println(" [ShieldBearer] shield absorbs " + absorbed
                + " dmg (" + damageAbsorbed + "/"
                + GameConfig.SHIELD_DAMAGE_CAP + " used).");
        int overflow = amount - absorbed;
        if (overflow > 0)  super.takeDamage(overflow);
        if (damageAbsorbed >= GameConfig.SHIELD_DAMAGE_CAP) {
            endShield("5 dmg cap reached");
        }
    }

    public boolean isShielded()         { return shieldInUse; }
    public int getRoundsRemaining()     { return roundsRemaining; }
    public int getDamageAbsorbed()      { return damageAbsorbed; }
    public int getCooldownRemaining()   { return cooldownRemaining; }

    private void endShield(String reason) {
        shieldInUse         = false;
        roundsRemaining     = 0;
        damageAbsorbed      = 0;
        cooldownRemaining   = GameConfig.SHIELD_COOLDOWN;
        System.out.println(" [ShieldBearer] " + getName() + "'s shield drops ("
                + reason + "). Cooldown " + GameConfig.SHIELD_COOLDOWN + " rounds.");

    }
}
