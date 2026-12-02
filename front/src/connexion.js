import { seConnecter } from './api.js';
import { afficherMessage, masquerMessage, texteErreur } from './message.js';

const formulaire = document.querySelector('#formulaire-connexion');
const message = document.querySelector('#message-connexion');
const bouton = formulaire.querySelector('.bouton');

// On arrive ici quand on n’est pas connecté
if (new URLSearchParams(window.location.search).get('session') === 'expiree') {
  afficherMessage(message, 'Connectez-vous pour continuer.', 'info');
}

formulaire.addEventListener('submit', async (evenement) => {
  evenement.preventDefault();
  masquerMessage(message);
  bouton.disabled = true;

  const { username, password } = formulaire.elements;

  try {
    if (await seConnecter(username.value, password.value)) {
      window.location.assign('/');
      return;
    }
    afficherMessage(message, 'Nom d’utilisateur ou mot de passe incorrect.', 'erreur');
    password.value = '';
    password.focus();
  } catch (erreur) {
    afficherMessage(message, texteErreur(erreur), 'erreur');
  } finally {
    bouton.disabled = false;
  }
});
