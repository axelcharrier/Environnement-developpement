import { estAdmin } from './api.js';

const nomUtilisateur = document.querySelector('#menu-utilisateur');
const lienAdmin = document.querySelector('#menu-admin');
const lienConnexion = document.querySelector('#menu-connexion');

// le bon menu (utilisateur = null si personne n’est connecté)
export function afficherMenu(utilisateur) {
  nomUtilisateur.textContent = utilisateur ? utilisateur.username : '';
  nomUtilisateur.hidden = !utilisateur;
  lienAdmin.hidden = !estAdmin(utilisateur);
  lienConnexion.hidden = Boolean(utilisateur);
}
