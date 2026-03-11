package entities;

import java.time.LocalDate;

public abstract class Compte {
    protected String numeroCompte;
    protected double solde;
    protected LocalDate dateCreation;
    protected Client proprietaire;

    public Compte() {
    }

    public Compte(String numeroCompte, double solde, Client proprietaire) {
        this.numeroCompte = numeroCompte;
        this.solde = solde;
        this.dateCreation = LocalDate.now();
        this.proprietaire = proprietaire;
    }

    // Getters et Setters
    public String getNumeroCompte() {
        return numeroCompte;
    }

    public void setNumeroCompte(String numeroCompte) {
        this.numeroCompte = numeroCompte;
    }

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Client getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(Client proprietaire) {
        this.proprietaire = proprietaire;
    }

    public abstract String getTypeCompte();

    @Override
    public String toString() {
        return "Compte{" +
                "numero='" + numeroCompte + '\'' +
                ", solde=" + solde +
                ", proprietaire=" + proprietaire.getNom() +
                '}';
    }
}