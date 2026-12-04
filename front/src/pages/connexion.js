import { seConnecter } from '../api/auth.js';
import { afficherMessage, masquerMessage, texteErreur } from '../composants/message.js';

const formulaire = document.querySelector('#formulaire-connexion');
const message = document.querySelector('#message-connexion');
const bouton = formulaire.querySelector('.bouton');
const parametres = new URLSearchParams(window.location.search);

// On revient seulement sur nos pages : un lien piégé ne peut pas envoyer vers un autre site
const PAGES_RETOUR = ['/', '/panier.html', '/admin.html'];
const retour = PAGES_RETOUR.includes(parametres.get('retour')) ? parametres.get('retour') : '/';

// On arrive ici quand on n’est pas connecté
if (parametres.get('session') === 'expiree') {
  afficherMessage(message, 'Connectez-vous pour continuer.', 'info');
}

formulaire.addEventListener('submit', async (evenement) => {
  evenement.preventDefault();
  masquerMessage(message);
  bouton.disabled = true;

  const { username, password } = formulaire.elements;

  try {
    if (await seConnecter(username.value, password.value)) {
      window.location.assign(retour);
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
