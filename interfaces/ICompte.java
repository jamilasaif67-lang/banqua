package interfaces;

import entities.Compte;
import java.util.List;

public interface ICompte {
    void ouvrirCompte(Compte compte);

    void fermerCompte(String numeroCompte);

    Compte consulterCompte(String numeroCompte);

    List<Compte> listerComptes();

    List<Compte> listerComptesParClient(int idClient);
}