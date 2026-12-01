import { chargerObjets, creerObjet, SessionExpireeError } from './api.js';
import { afficherMessage, masquerMessage, texteErreur } from './message.js';

// Les éléments de la liste
const liste = document.querySelector('#liste-objets');
const modele = document.querySelector('#modele-objet');
const messageCatalogue = document.querySelector('#message-catalogue');

// Les éléments du formulaire
const formulaire = document.querySelector('#formulaire-objet');
const messageAjout = document.querySelector('#message-ajout');
const boutonAjout = formulaire.querySelector('.bouton');

// Écrit les nombres comme en France : 1 500
const formatNombre = new Intl.NumberFormat('fr-FR');

// Écrit le prix en pièces d’or
function formaterPrix(prix) {
  return `${formatNombre.format(prix)} ${prix > 1 ? 'pièces' : 'pièce'} d’or`;
}

// Crée la carte d’un objet
function construireObjet({ nom, prix }) {
  const element = modele.content.cloneNode(true);
  // textContent : on écrit du texte, jamais du code
  element.querySelector('.objet__nom').textContent = nom;
  element.querySelector('.objet__prix').textContent = formaterPrix(prix);
  return element;
}

// Choisit quoi faire quand il y a une erreur
function traiterErreur(erreur, message) {
  // Pas connecté : retour à la connexion
  if (erreur instanceof SessionExpireeError) {
    window.location.replace('/?session=expiree');
    return;
  }
  afficherMessage(message, texteErreur(erreur), 'erreur');
}

// Charge les objets et les montre
async function afficherCatalogue() {
  try {
    const objets = await chargerObjets();
    // On remplit la liste
    liste.replaceChildren(...objets.map(construireObjet));

    // Si la liste est vide, on le dit
    if (objets.length > 0) masquerMessage(messageCatalogue);
    else afficherMessage(messageCatalogue, 'Aucun objet dans le catalogue pour le moment.', 'info');
  } catch (erreur) {
    traiterErreur(erreur, messageCatalogue);
  }
}

// Quand on ajoute un objet
formulaire.addEventListener('submit', async (evenement) => {
  // La page ne se recharge pas
  evenement.preventDefault();
  masquerMessage(messageAjout);

  const { nom, prix } = formulaire.elements;

  // Le prix doit être un nombre entier
  if (prix.validity.badInput || prix.validity.stepMismatch) {
    afficherMessage(messageAjout, 'Le prix doit être un nombre entier.', 'erreur');
    prix.focus();
    return;
  }

  // On bloque le bouton pendant l’attente
  boutonAjout.disabled = true;

  try {
    // On envoie l’objet au back
    await creerObjet({
      nom: nom.value.trim(),
      prix: prix.value === '' ? null : Number(prix.value),
    });
    // C’est bon : on vide le formulaire
    formulaire.reset();
    afficherMessage(messageAjout, 'Objet ajouté au catalogue.', 'succes');
    // On recharge la liste
    await afficherCatalogue();
  } catch (erreur) {
    traiterErreur(erreur, messageAjout);
  } finally {
    // On débloque le bouton
    boutonAjout.disabled = false;
    nom.focus();
  }
});

// Au début, on charge la liste
afficherCatalogue();
