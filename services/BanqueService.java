package services;

import interfaces.IClient;
import entities.Client;
import java.util.ArrayList;
import java.util.List;

public class BanqueService implements IClient {
    private List<Client> clients;
    private static int compteurId = 1;

    public BanqueService() {
        this.clients = new ArrayList<>();
    }

    @Override
    public void ajouterClient(Client client) {
        client.setId(compteurId++);
        clients.add(client);
        System.out.println("Client ajouté avec succès. ID: " + client.getId());
    }

    @Override
    public void modifierClient(int id, Client nouveauClient) {
        for (Client client : clients) {
            if (client.getId() == id) {
                client.setNom(nouveauClient.getNom());
                client.setPrenom(nouveauClient.getPrenom());
                client.setEmail(nouveauClient.getEmail());
                client.setTelephone(nouveauClient.getTelephone());
                client.setAdresse(nouveauClient.getAdresse());
                System.out.println("Client modifié avec succès");
                return;
            }
        }
        System.out.println("Client non trouvé");
    }

    @Override
    public void supprimerClient(int id) {
        clients.removeIf(client -> client.getId() == id);
        System.out.println("Client supprimé avec succès");
    }

    @Override
    public Client rechercherClient(int id) {
        for (Client client : clients) {
            if (client.getId() == id) {
                return client;
            }
        }
        return null;
    }

    @Override
    public List<Client> listerClients() {
        return new ArrayList<>(clients);
    }
}