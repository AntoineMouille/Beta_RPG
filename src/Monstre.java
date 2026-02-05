public enum Monstre {

    SLIME("slime",15,5,2,1),
    GOBLIN("goblin",15,5,5,3),
    SQUELLETTE("squelette",20,5,10,5),
    DRAGON("dragon",50,5,20,15);

    public final String name;
    public final int pv;
    public final int pm;
    public final int att;
    public final int def;

    Monstre(String name,int pv,int pm, int att, int def){
        this.name = name;
        this.pv = pv;
        this.pm = pm;
        this.att = att;
        this.def = def;
    }
}
