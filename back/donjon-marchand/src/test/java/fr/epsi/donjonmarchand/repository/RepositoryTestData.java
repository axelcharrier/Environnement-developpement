package fr.epsi.donjonmarchand.repository;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.LigneCommande;
import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.domain.Utilisateur;

final class RepositoryTestData {

    private RepositoryTestData() {}

    static Objet objet(Long id, String nom, int prix) {
        Objet o = new Objet();
        o.setId(id);
        o.setNom(nom);
        o.setPrix(prix);
        return o;
    }

    static Commande commande(Long id, Utilisateur utilisateur, Objet objet, int quantite) {
        Commande c = new Commande();
        c.setId(id);
        c.setUtilisateur(utilisateur);
        LigneCommande l = new LigneCommande();
        l.setId(id * 10);
        l.setObjet(objet);
        l.setQuantite(quantite);
        l.setCommande(c);
        c.getLigneCommande().add(l);
        return c;
    }
}
