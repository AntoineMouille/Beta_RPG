public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public void checkTile(Entity entity) {
        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftWorldX / gp.TILE_SIZE;
        int entityRightCol = entityRightWorldX / gp.TILE_SIZE;
        int entityTopRow = entityTopWorldY / gp.TILE_SIZE;
        int entityBottomRow = entityBottomWorldY / gp.TILE_SIZE;

        int tileNum1, tileNum2;

        if(gp.keyH.upPressed) {
            entityTopRow = (entityTopWorldY - entity.speed) / gp.TILE_SIZE;
            tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
            tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
            if(isSolid(tileNum1) || isSolid(tileNum2)) entity.collisionOn = true;
        }
        if(gp.keyH.downPressed) {
            entityBottomRow = (entityBottomWorldY + entity.speed) / gp.TILE_SIZE;
            tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
            tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
            if(isSolid(tileNum1) || isSolid(tileNum2)) entity.collisionOn = true;
        }
        if(gp.keyH.leftPressed) {
            entityLeftCol = (entityLeftWorldX - entity.speed) / gp.TILE_SIZE;
            tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
            tileNum2 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
            if(isSolid(tileNum1) || isSolid(tileNum2)) entity.collisionOn = true;
        }
        if(gp.keyH.rightPressed) {
            entityRightCol = (entityRightWorldX + entity.speed) / gp.TILE_SIZE;
            tileNum1 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
            tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
            if(isSolid(tileNum1) || isSolid(tileNum2)) entity.collisionOn = true;
        }
    }

    private boolean isSolid(int tileNum) {
        if(tileNum >= gp.tileM.tile.length) return false;
        return gp.tileM.tile[tileNum].collision;
    }

    public int checkEntity(Entity entity, Entity[] target) {
        int index = 999;

        for(int i = 0; i < target.length; i++) {
            if(target[i] != null) {

                entity.solidArea.x = entity.worldX + entity.solidArea.x;
                entity.solidArea.y = entity.worldY + entity.solidArea.y;

                target[i].solidArea.x = target[i].worldX + target[i].solidArea.x;
                target[i].solidArea.y = target[i].worldY + target[i].solidArea.y;

                // MODIF : AJOUT DE LA PRÉDICTION
                // C'est ce qui rend le PNJ solide AVANT qu'on ne rentre dedans
                if(entity instanceof Player) {
                    if(gp.keyH.upPressed) entity.solidArea.y -= entity.speed;
                    if(gp.keyH.downPressed) entity.solidArea.y += entity.speed;
                    if(gp.keyH.leftPressed) entity.solidArea.x -= entity.speed;
                    if(gp.keyH.rightPressed) entity.solidArea.x += entity.speed;
                }
                else {
                    switch(entity.direction) {
                        case "up": entity.solidArea.y -= entity.speed; break;
                        case "down": entity.solidArea.y += entity.speed; break;
                        case "left": entity.solidArea.x -= entity.speed; break;
                        case "right": entity.solidArea.x += entity.speed; break;
                    }
                }

                if(entity.solidArea.intersects(target[i].solidArea)) {
                    if(target[i] != entity) {
                        entity.collisionOn = true; // IMPORTANT
                        index = i;
                    }
                }

                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;
                target[i].solidArea.x = target[i].solidAreaDefaultX;
                target[i].solidArea.y = target[i].solidAreaDefaultY;
            }
        }
        return index;
    }
}