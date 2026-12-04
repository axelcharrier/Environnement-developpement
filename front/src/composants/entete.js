import { estAdmin, seDeconnecter } from '../api/auth.js';
import { nombreArticles, viderPanier } from '../services/panier.js';
import { traiterErreur } from './message.js';

const nombrePanier = document.querySelector('#menu-panier-nombre');
const nomUtilisateur = document.querySelector('#menu-utilisateur');
const lienAdmin = document.querySelector('#menu-admin');
const lienConnexion = document.querySelector('#menu-connexion');
const boutonDeconnexion = document.querySelector('#menu-deconnexion');

// Où montrer une erreur de déconnexion (le message de la page)
let messageErreur = null;

export function afficherNombrePanier() {
  nombrePanier.textContent = nombreArticles();
}

// Montre le bon menu (utilisateur = null si personne n’est connecté)
export function afficherMenu(utilisateur, message) {
  messageErreur = message;
  afficherNombrePanier();
  nomUtilisateur.textContent = utilisateur ? utilisateur.username : '';
  nomUtilisateur.hidden = !utilisateur;
  lienAdmin.hidden = !estAdmin(utilisateur);
  lienConnexion.hidden = Boolean(utilisateur);
  boutonDeconnexion.hidden = !utilisateur;
}

boutonDeconnexion.addEventListener('click', async () => {
  boutonDeconnexion.disabled = true;
  try {
    await seDeconnecter();
    // Le prochain utilisateur de ce navigateur ne doit pas voir ce panier
    viderPanier();
    window.location.assign('/');
  } catch (erreur) {
    traiterErreur(erreur, messageErreur);
    boutonDeconnexion.disabled = false;
  }
});
