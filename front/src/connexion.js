import { seConnecter } from './api.js';
import { afficherMessage, masquerMessage, texteErreur } from './message.js';

// Les éléments de la page
const formulaire = document.querySelector('#formulaire-connexion');
const message = document.querySelector('#message-connexion');
const bouton = formulaire.querySelector('.bouton');

// On arrive ici quand on n’est pas connecté
if (new URLSearchParams(window.location.search).get('session') === 'expiree') {
  afficherMessage(message, 'Connectez-vous pour accéder au catalogue.', 'info');
}

// Quand on envoie le formulaire
formulaire.addEventListener('submit', async (evenement) => {
  // La page ne se recharge pas
  evenement.preventDefault();
  masquerMessage(message);
  // On bloque le bouton pendant l’attente
  bouton.disabled = true;

  const { username, password } = formulaire.elements;

  try {
    // C’est bon : on va au catalogue
    if (await seConnecter(username.value, password.value)) {
      window.location.assign('/catalogue.html');
      return;
    }
    // C’est refusé : on vide le mot de passe
    afficherMessage(message, 'Nom d’utilisateur ou mot de passe incorrect.', 'erreur');
    password.value = '';
    password.focus();
  } catch (erreur) {
    // Il y a un problème : on le montre
    afficherMessage(message, texteErreur(erreur), 'erreur');
  } finally {
    // On débloque le bouton
    bouton.disabled = false;
  }
});
