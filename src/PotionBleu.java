public class PotionBleu extends Item{
    public PotionBleu() {
        name = "Potion de Mana";
        description = "Rend 5 Mana";
    }

    @Override
    public void use(GamePanel gp) {
        gp.player.mp += 5;
        // On empêche de dépasser le mana max
        if(gp.player.mp > gp.player.maxMP) {
            gp.player.mp = gp.player.maxMP;
        }
        gp.battle.combatMessage = "Tu récupères 5 Mana !";
    }
}
