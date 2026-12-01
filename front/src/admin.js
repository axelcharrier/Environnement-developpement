import { chargerUtilisateur, creerObjet, estAdmin } from './api.js';
import { afficherMenu } from './entete.js';
import { afficherMessage, masquerMessage, traiterErreur } from './message.js';

const messageAdmin = document.querySelector('#message-admin');
const sectionAjout = document.querySelector('#section-ajout');
const formulaire = document.querySelector('#formulaire-objet');
const messageAjout = document.querySelector('#message-ajout');
const boutonAjout = formulaire.querySelector('.bouton');

async function ouvrirPage() {
  try {
    const utilisateur = await chargerUtilisateur();

    if (!utilisateur) {
      window.location.replace('/connexion.html?session=expiree');
      return;
    }

    afficherMenu(utilisateur);

    // Pas admin : on cache le formulaire (le back bloque aussi)
    if (!estAdmin(utilisateur)) {
      afficherMessage(messageAdmin, 'Accès refusé : cette page est réservée aux admins.', 'erreur');
      return;
    }

    masquerMessage(messageAdmin);
    sectionAjout.hidden = false;
  } catch (erreur) {
    traiterErreur(erreur, messageAdmin);
  }
}

formulaire.addEventListener('submit', async (evenement) => {
  evenement.preventDefault();
  masquerMessage(messageAjout);

  const { nom, prix } = formulaire.elements;

  // Sinon le back change 1,5 en 1 sans le dire
  if (prix.validity.badInput || prix.validity.stepMismatch) {
    afficherMessage(messageAjout, 'Le prix doit être un nombre entier.', 'erreur');
    prix.focus();
    return;
  }

  boutonAjout.disabled = true;

  try {
    await creerObjet({
      nom: nom.value.trim(),
      prix: prix.value === '' ? null : Number(prix.value),
    });
    formulaire.reset();
    afficherMessage(messageAjout, 'Objet ajouté au catalogue.', 'succes');
  } catch (erreur) {
    traiterErreur(erreur, messageAjout);
  } finally {
    boutonAjout.disabled = false;
    nom.focus();
  }
});

ouvrirPage();
