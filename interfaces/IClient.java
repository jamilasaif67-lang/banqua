package interfaces;

import entities.Client;
import java.util.List;

public interface IClient {
    void ajouterClient(Client client);

    void modifierClient(int id, Client client);

    void supprimerClient(int id);

    Client rechercherClient(int id);

    List<Client> listerClients();
}