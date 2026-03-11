package entities;

public class CompteCourant extends Compte {
    private double decouvertAutorise;
    private double fraisTenueCompte;

    public CompteCourant() {
    }

    public CompteCourant(String numeroCompte, double solde, Client proprietaire,
            double decouvertAutorise, double fraisTenueCompte) {
        super(numeroCompte, solde, proprietaire);
        this.decouvertAutorise = decouvertAutorise;
        this.fraisTenueCompte = fraisTenueCompte;
    }

    // Getters et Setters
    public double getDecouvertAutorise() {
        return decouvertAutorise;
    }

    public void setDecouvertAutorise(double decouvertAutorise) {
        this.decouvertAutorise = decouvertAutorise;
    }

    public double getFraisTenueCompte() {
        return fraisTenueCompte;
    }

    public void setFraisTenueCompte(double fraisTenueCompte) {
        this.fraisTenueCompte = fraisTenueCompte;
    }

    @Override
    public String getTypeCompte() {
        return "Compte Courant";
    }
}