import { chargerUtilisateur } from '../api/auth.js';
import { chargerObjets } from '../api/objets.js';
import { afficherMenu, afficherNombrePanier } from '../composants/entete.js';
import { afficherMessage, masquerMessage, traiterErreur } from '../composants/message.js';
import { formaterPrix } from '../outils/format.js';
import { ajouterAuPanier, QUANTITE_MAX, quantiteDe } from '../services/panier.js';

const liste = document.querySelector('#liste-objets');
const modele = document.querySelector('#modele-objet');
const messageCatalogue = document.querySelector('#message-catalogue');

function afficherQuantite(element, quantite) {
  if (quantite === 0) element.textContent = '';
  else element.textContent = `Dans le panier : ${quantite}${quantite === QUANTITE_MAX ? ' (maximum)' : ''}`;
}

function construireObjet({ id, nom, prix }) {
  const element = modele.content.cloneNode(true);
  element.querySelector('.objet__nom').textContent = nom;
  element.querySelector('.objet__prix').textContent = formaterPrix(prix);

  const quantite = element.querySelector('.objet__panier');
  const bouton = element.querySelector('.objet__ajout');
  bouton.setAttribute('aria-label', `Ajouter ${nom} au panier`);
  afficherQuantite(quantite, quantiteDe(id));

  bouton.addEventListener('click', () => {
    afficherQuantite(quantite, ajouterAuPanier(id));
    afficherNombrePanier();
  });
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
    afficherMenu(await chargerUtilisateur(), messageCatalogue);
  } catch {
    afficherMenu(null, messageCatalogue);
  }
}

afficherCatalogue();
chargerMenu();
