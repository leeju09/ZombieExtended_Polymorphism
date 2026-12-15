/**
 * **NEW**
 * DemolitionsExpert extends Person.
 * 
 * Design:
 *  - NEW state: limited grenade supply.
 *  - NEW behavior: throwGrenade(Zombie[]) - AoE that kills 1-5 living zombies.
 *  - OVERRIDES specialAbility() to throw a grenade once per day.
 * 
 * (No combatUpate override neede - no per-round state to tick.)
 * DemolitionsExpert
 */

public class DemolitionsExpert extends Person {

    private int grenades;

    public DemolitionsExpert(String name) {
        super(name);
        this.grenades = GameConfig.DEMO_STARTING_GRENADES;
    }

    /**
     * Throws one grenade at the given zombie array.
     * 
     * @param zombies the full horde array
     */
    @Override 
    public void specialAbility(Zombie[] horde) {
        if (grenades > 0) {
            throwGrenade(horde);
        }
    }

    /**
     * Throws one grenade at the given zombie array.
     * 
     * @param zombies the full horde array
     * @return number of zombies actually killed by this throw
     */
    public int throwGrenade(Zombie[] zombies) {
        if (grenades <= 0) return 0;

        int livingCount = 0;
        for (Zombie z : zombies) if (z.isLiving()) livingCount++;
        if (livingCount == 0) return 0;


        grenades--;

        int roll  = RandomUtil.randomInRange(GameConfig.DEMO_MIN_KILLS, GameConfig.DEMO_MAX_KILLS);
        int kills = Math.min(roll, livingCount);

        System.out.println(" [DemolitionsExpert] " + getName()
                + " throws a grenade! (rolled " + roll
                + ", killing " + kills + " | " + grenades + " grenades left)");
        
        
        int killed = 0;
        for (Zombie z: zombies) {
            if (killed >= kills) break;
            z.setHealth(0);
            z.setLiving(false);
            killed++;
        }
        System.out.println(" [DemolitionsExpert] " + killed + " zombie(s) destroyed.");
        return killed;
    }

    public int getGrenades()        { return grenades; }
    
}
