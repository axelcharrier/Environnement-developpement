import { chargerUtilisateur } from '../api/auth.js';
import { envoyerCommande } from '../api/commandes.js';
import { chargerObjets } from '../api/objets.js';
import { afficherMenu, afficherNombrePanier } from '../composants/entete.js';
import { afficherMessage, masquerMessage, traiterErreur } from '../composants/message.js';
import { formaterPrix } from '../outils/format.js';
import {
  changerQuantite,
  lirePanier,
  QUANTITE_MAX,
  quantiteDe,
  quantiteValide,
  retirerDuPanier,
  viderPanier,
} from '../services/panier.js';

const messagePanier = document.querySelector('#message-panier');
const contenu = document.querySelector('#contenu-panier');
const liste = document.querySelector('#liste-panier');
const modele = document.querySelector('#modele-ligne');
const total = document.querySelector('#total-panier');
const aideConnexion = document.querySelector('#aide-connexion');
const boutonVider = document.querySelector('#bouton-vider');
const boutonCommander = document.querySelector('#bouton-commander');

// Les objets du catalogue, rangés par id. Le nom et le prix viennent toujours du back
let objets = new Map();

function lignesDuPanier() {
  return lirePanier().filter((ligne) => objets.has(ligne.id));
}

function afficherTotal() {
  const somme = lignesDuPanier().reduce((s, l) => s + objets.get(l.id).prix * l.quantite, 0);
  total.textContent = formaterPrix(somme);
  afficherNombrePanier();
}

// Copie le modèle de panier.html pour une ligne
function construireLigne({ id, quantite }) {
  const { nom, prix } = objets.get(id);
  const element = modele.content.cloneNode(true);
  element.querySelector('.ligne__nom').textContent = nom;
  element.querySelector('.ligne__prix').textContent = `${formaterPrix(prix)} l’unité`;
  const sousTotal = element.querySelector('.ligne__total');
  sousTotal.textContent = formaterPrix(prix * quantite);

  const saisie = element.querySelector('.ligne__saisie');
  saisie.value = quantite;
  saisie.max = QUANTITE_MAX;
  saisie.setAttribute('aria-label', `Quantité de ${nom}`);
  saisie.addEventListener('change', () => {
    const nouvelle = Number(saisie.value);
    if (!quantiteValide(nouvelle)) {
      afficherMessage(messagePanier, `La quantité doit être un nombre entier entre 1 et ${QUANTITE_MAX}.`, 'erreur');
      saisie.value = quantiteDe(id);
      return;
    }
    masquerMessage(messagePanier);
    changerQuantite(id, nouvelle);
    sousTotal.textContent = formaterPrix(prix * nouvelle);
    afficherTotal();
  });

  const bouton = element.querySelector('.ligne__retirer');
  bouton.setAttribute('aria-label', `Retirer ${nom} du panier`);
  bouton.addEventListener('click', () => {
    retirerDuPanier(id);
    afficherPanier(`${nom} retiré du panier.`);
  });
  return element;
}

function afficherPanier(texte = '') {
  const lignes = lignesDuPanier();
  liste.replaceChildren(...lignes.map(construireLigne));
  contenu.hidden = lignes.length === 0;
  afficherTotal();

  if (lignes.length === 0) afficherMessage(messagePanier, `${texte} Votre panier est vide.`.trim(), 'info');
  else if (texte) afficherMessage(messagePanier, texte, 'info');
  else masquerMessage(messagePanier);
}

boutonVider.addEventListener('click', () => {
  viderPanier();
  afficherPanier();
});

boutonCommander.addEventListener('click', async () => {
  boutonCommander.disabled = true;
  boutonVider.disabled = true;
  masquerMessage(messagePanier);

  try {
    const lignes = lignesDuPanier().map(({ id, quantite }) => ({ objetId: id, quantite }));
    const commande = await envoyerCommande(lignes);
    viderPanier();
    afficherPanier();
    const somme = commande.lignes.reduce((s, l) => s + l.objetDto.prix * l.quantite, 0);
    afficherMessage(messagePanier, `Commande n° ${commande.id} envoyée : ${formaterPrix(somme)} au total. Merci !`, 'succes');
  } catch (erreur) {
    // Pas connecté : on va à la connexion, le panier reste gardé
    traiterErreur(erreur, messagePanier);
  } finally {
    boutonCommander.disabled = false;
    boutonVider.disabled = false;
  }
});

async function chargerMenu() {
  try {
    const utilisateur = await chargerUtilisateur();
    afficherMenu(utilisateur, messagePanier);
    aideConnexion.hidden = Boolean(utilisateur);
  } catch {
    afficherMenu(null, messagePanier);
  }
}

async function ouvrirPage() {
  try {
    objets = new Map((await chargerObjets()).map((objet) => [objet.id, objet]));
  } catch (erreur) {
    traiterErreur(erreur, messagePanier);
    return;
  }

  // Un objet a pu être supprimé du catalogue depuis qu’on l’a ajouté
  const absents = lirePanier().filter((ligne) => !objets.has(ligne.id));
  absents.forEach((ligne) => retirerDuPanier(ligne.id));
  afficherPanier(absents.length > 0 ? 'Des objets ne sont plus en vente : ils ont été retirés du panier.' : '');
}

chargerMenu();
ouvrirPage();
