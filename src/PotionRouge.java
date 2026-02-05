
public class PotionRouge extends Item{
    public PotionRouge() {
        name = "Potion de Soin";
        description = "Rend 5 PV";
    }

    @Override
    public void use(GamePanel gp) {
        gp.player.hp += 5;
        // On empêche de dépasser la vie max
        if(gp.player.hp > gp.player.maxHP) {
            gp.player.hp = gp.player.maxHP;
        }
        gp.battle.combatMessage = "Tu bois une potion (+5 PV) !";
    }
}
