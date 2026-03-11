package services;

import interfaces.ICompte;
import interfaces.IOperationBancaire;
import entities.Compte;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GestionCompte implements ICompte, IOperationBancaire {
    private List<Compte> comptes;

    public GestionCompte() {
        this.comptes = new ArrayList<>();
    }

    @Override
    public void ouvrirCompte(Compte compte) {
        comptes.add(compte);
        System.out.println("Compte ouvert avec succès. Numéro: " + compte.getNumeroCompte());
    }

    @Override
    public void fermerCompte(String numeroCompte) {
        comptes.removeIf(compte -> compte.getNumeroCompte().equals(numeroCompte));
        System.out.println("Compte fermé avec succès");
    }

    @Override
    public Compte consulterCompte(String numeroCompte) {
        return comptes.stream()
                .filter(c -> c.getNumeroCompte().equals(numeroCompte))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Compte> listerComptes() {
        return new ArrayList<>(comptes);
    }

    @Override
    public List<Compte> listerComptesParClient(int idClient) {
        return comptes.stream()
                .filter(c -> c.getProprietaire().getId() == idClient)
                .collect(Collectors.toList());
    }

    @Override
    public boolean deposer(String numeroCompte, double montant) {
        Compte compte = consulterCompte(numeroCompte);
        if (compte != null && montant > 0) {
            compte.setSolde(compte.getSolde() + montant);
            System.out.println("Dépôt effectué. Nouveau solde: " + compte.getSolde());
            return true;
        }
        return false;
    }

    @Override
    public boolean retirer(String numeroCompte, double montant) {
        Compte compte = consulterCompte(numeroCompte);
        if (compte != null && montant > 0 && compte.getSolde() >= montant) {
            compte.setSolde(compte.getSolde() - montant);
            System.out.println("Retrait effectué. Nouveau solde: " + compte.getSolde());
            return true;
        }
        System.out.println("Solde insuffisant ou montant invalide");
        return false;
    }

    @Override
    public boolean transferer(String compteSource, String compteDestination, double montant) {
        if (retirer(compteSource, montant)) {
            deposer(compteDestination, montant);
            System.out.println("Transfert effectué avec succès");
            return true;
        }
        return false;
    }

    @Override
    public boolean payer(String numeroCompte, String beneficiaire, double montant) {
        Compte compte = consulterCompte(numeroCompte);
        if (compte != null && montant > 0 && compte.getSolde() >= montant) {
            compte.setSolde(compte.getSolde() - montant);
            System.out.println("Paiement de " + montant + " DH à " + beneficiaire + " effectué. Nouveau solde: "
                    + compte.getSolde());
            return true;
        }
        System.out.println("Solde insuffisant ou montant invalide");
        return false;
    }

    @Override
    public double consulterSolde(String numeroCompte) {
        Compte compte = consulterCompte(numeroCompte);
        return compte != null ? compte.getSolde() : -1;
    }
}