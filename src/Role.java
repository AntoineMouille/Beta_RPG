public enum Role {
    
    CHEVALIER("chevalier",30,10,10,10),
    MAGE("mage",30,15,5,10),
    ARCHER("archer",30,10,15,5),
    BARBARE("barbare",30,5,10,15);

    public final String name;
    public final int pv;
    public final int pm;
    public final int att;
    public final int def;

    Role(String name,int pv,int pm, int att, int def){
        this.name = name;
        this.pv = pv;
        this.pm = pm;
        this.att = att;
        this.def = def;
    }

}
