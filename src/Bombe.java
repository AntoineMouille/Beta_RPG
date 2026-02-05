public class Bombe extends Item{
    public Bombe() {
        name = "Bombe";
        description = "Explosion ! (10 Dégâts)";
    }

    @Override
    public void use(GamePanel gp) {
        // La bombe touche l'ennemi (gp.enemy)
        gp.enemy.hp -= 10;
        gp.battle.combatMessage = "BOUM ! L'ennemi prend 10 dégâts !";
    }
}
