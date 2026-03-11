package interfaces;

public interface IOperationBancaire {
    boolean deposer(String numeroCompte, double montant);

    boolean retirer(String numeroCompte, double montant);

    boolean transferer(String compteSource, String compteDestination, double montant);

    double consulterSolde(String numeroCompte);

    // AJOUTEZ CETTE LIGNE
    boolean payer(String numeroCompte, String beneficiaire, double montant);
}