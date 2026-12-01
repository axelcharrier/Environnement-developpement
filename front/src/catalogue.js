import { chargerObjets, chargerUtilisateur } from './api.js';
import { afficherMenu } from './entete.js';
import { afficherMessage, masquerMessage, traiterErreur } from './message.js';

const liste = document.querySelector('#liste-objets');
const modele = document.querySelector('#modele-objet');
const messageCatalogue = document.querySelector('#message-catalogue');

const formatNombre = new Intl.NumberFormat('fr-FR');

function formaterPrix(prix) {
  return `${formatNombre.format(prix)} ${prix > 1 ? 'pièces' : 'pièce'} d’or`;
}

// Copie le modèle de index.html et met le nom et le prix dedans
function construireObjet({ nom, prix }) {
  const element = modele.content.cloneNode(true);
  // textContent : on écrit du texte, jamais du code
  element.querySelector('.objet__nom').textContent = nom;
  element.querySelector('.objet__prix').textContent = formaterPrix(prix);
  return element;
}

async function afficherCatalogue() {
  try {
    const objets = await chargerObjets();
    liste.replaceChildren(...objets.map(construireObjet));

    if (objets.length > 0) masquerMessage(messageCatalogue);
    else afficherMessage(messageCatalogue, 'Aucun objet dans le catalogue pour le moment.', 'info');
  } catch (erreur) {
    traiterErreur(erreur, messageCatalogue);
  }
}

async function chargerMenu() {
  try {
    afficherMenu(await chargerUtilisateur());
  } catch {
    // Le catalogue doit marcher même si on ne sait pas qui est connecté
    afficherMenu(null);
  }
}

afficherCatalogue();
chargerMenu();
