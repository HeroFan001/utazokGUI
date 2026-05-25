public class utazo {
    public String nev;
    public String varos;
    public int honap;
    public int nap;
    public int ora;
    public int perc;

    public utazo(String sor) {
        String[] tomb = sor.split(";");
        nev = tomb[0].trim();
        varos = tomb[1].trim();
        honap = Integer.parseInt(tomb[2].trim().split("\\.")[1]);
        nap   = Integer.parseInt(tomb[2].trim().split("\\.")[2]);
        ora   = Integer.parseInt(tomb[3].trim().split(":")[0]);
        perc  = Integer.parseInt(tomb[3].trim().split(":")[1]);
    }
}
