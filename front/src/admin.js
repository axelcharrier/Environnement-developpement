import {
  changerStatut,
  chargerCommandes,
  chargerUtilisateur,
  creerObjet,
  estAdmin,
  supprimerCommande,
  supprimerLigne,
} from './api.js';
import { afficherMenu } from './entete.js';
import { afficherMessage, allerALaConnexion, masquerMessage, traiterErreur } from './message.js';
import { formaterPrix } from './prix.js';

const messageAdmin = document.querySelector('#message-admin');
const sectionAjout = document.querySelector('#section-ajout');
const formulaire = document.querySelector('#formulaire-objet');
const messageAjout = document.querySelector('#message-ajout');
const boutonAjout = formulaire.querySelector('.bouton');

const sectionCommandes = document.querySelector('#section-commandes');
const messageCommandes = document.querySelector('#message-commandes');
const listeCommandes = document.querySelector('#liste-commandes');
const modeleCommande = document.querySelector('#modele-commande');
const modeleLigne = document.querySelector('#modele-ligne-commande');

// Les statuts du back : le texte affiché et la classe CSS de l’étiquette
const STATUTS = {
  EN_ATTENTE: { texte: 'En attente', classe: 'attente' },
  EN_PREPARATION: { texte: 'En préparation', classe: 'preparation' },
  EN_COURS_LIVRAISON: { texte: 'En cours de livraison', classe: 'livraison' },
  LIVRE: { texte: 'Livrée', classe: 'livree' },
};

const formatDate = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'short', timeStyle: 'short' });

// Les commandes ouvertes restent ouvertes quand on recharge la liste
const commandesOuvertes = new Set();

function formaterDate(texte) {
  const date = new Date(texte);
  return Number.isNaN(date.getTime()) ? '' : formatDate.format(date);
}

function totalCommande(commande) {
  return commande.lignes.reduce((total, ligne) => total + ligne.objetDto.prix * ligne.quantite, 0);
}

// Fait une action sur une commande, puis recharge la liste pour montrer le résultat
async function agir(bouton, action, texteSucces) {
  bouton.disabled = true;
  try {
    await action();
    await afficherCommandes();
    afficherMessage(messageCommandes, texteSucces, 'succes');
  } catch (erreur) {
    traiterErreur(erreur, messageCommandes);
    bouton.disabled = false;
  }
}

// Copie le modèle de admin.html pour une ligne de la commande
function construireLigne(commande, ligne) {
  const { nom, prix } = ligne.objetDto;
  const element = modeleLigne.content.cloneNode(true);
  // textContent : on écrit du texte, jamais du code
  element.querySelector('.ligne-commande__nom').textContent = nom;
  element.querySelector('.ligne-commande__quantite').textContent = `${ligne.quantite} × ${formaterPrix(prix)}`;
  element.querySelector('.ligne-commande__total').textContent = formaterPrix(prix * ligne.quantite);

  const bouton = element.querySelector('.ligne-commande__supprimer');
  bouton.setAttribute('aria-label', `Supprimer ${nom} de la commande n° ${commande.id}`);
  // Le back refuse de supprimer la dernière ligne : il faut supprimer toute la commande
  bouton.disabled = commande.lignes.length < 2;
  bouton.addEventListener('click', () =>
    agir(bouton, () => supprimerLigne(commande.id, ligne.id), `${nom} retiré de la commande n° ${commande.id}.`),
  );
  return element;
}

// Copie le modèle de admin.html pour une commande : le résumé, puis le détail
function construireCommande(commande) {
  const element = modeleCommande.content.cloneNode(true);
  const statut = STATUTS[commande.statut] ?? { texte: commande.statut, classe: 'attente' };

  const details = element.querySelector('.commande');
  details.open = commandesOuvertes.has(commande.id);
  details.addEventListener('toggle', () => {
    if (details.open) commandesOuvertes.add(commande.id);
    else commandesOuvertes.delete(commande.id);
  });

  element.querySelector('.commande__numero').textContent = `Commande n° ${commande.id}`;
  element.querySelector('.commande__client').textContent = commande.client;
  element.querySelector('.commande__date').textContent = formaterDate(commande.createdAt);
  const etiquette = element.querySelector('.commande__statut');
  etiquette.textContent = statut.texte;
  etiquette.classList.add(`commande__statut--${statut.classe}`);
  element.querySelector('.commande__total').textContent = formaterPrix(totalCommande(commande));

  element.querySelector('.commande__lignes').replaceChildren(...commande.lignes.map((ligne) => construireLigne(commande, ligne)));
  element.querySelector('.commande__aide').hidden = commande.lignes.length > 1;

  const formulaireStatut = element.querySelector('.commande__formulaire');
  const choix = formulaireStatut.querySelector('.commande__choix');
  choix.replaceChildren(
    ...Object.entries(STATUTS).map(([valeur, { texte }]) => new Option(texte, valeur, false, valeur === commande.statut)),
  );
  formulaireStatut.addEventListener('submit', (evenement) => {
    evenement.preventDefault();
    const nouveau = choix.value;
    agir(
      formulaireStatut.querySelector('[type="submit"]'),
      () => changerStatut(commande.id, nouveau),
      `Commande n° ${commande.id} : statut « ${STATUTS[nouveau].texte} » enregistré.`,
    );
  });

  const boutonSupprimer = element.querySelector('.commande__supprimer');
  boutonSupprimer.addEventListener('click', () => {
    if (!window.confirm(`Supprimer la commande n° ${commande.id} ? Cette action est définitive.`)) return;
    commandesOuvertes.delete(commande.id);
    agir(boutonSupprimer, () => supprimerCommande(commande.id), `Commande n° ${commande.id} supprimée.`);
  });
  return element;
}

async function afficherCommandes() {
  const commandes = await chargerCommandes();
  // Les plus récentes en premier
  commandes.sort((a, b) => b.id - a.id);
  listeCommandes.replaceChildren(...commandes.map(construireCommande));

  if (commandes.length === 0) afficherMessage(messageCommandes, 'Aucune commande pour le moment.', 'info');
  else masquerMessage(messageCommandes);
}

async function ouvrirSectionCommandes() {
  sectionCommandes.hidden = false;
  try {
    await afficherCommandes();
  } catch (erreur) {
    traiterErreur(erreur, messageCommandes);
  }
}

function afficherErreurChamp(champ, texte) {
  const erreur = document.querySelector(`#erreur-${champ.name}`);
  erreur.textContent = texte;
  erreur.hidden = !texte;
  if (texte) champ.setAttribute('aria-invalid', 'true');
  else champ.removeAttribute('aria-invalid');
}

async function ouvrirPage() {
  try {
    const utilisateur = await chargerUtilisateur();

    if (!utilisateur) {
      allerALaConnexion();
      return;
    }

    afficherMenu(utilisateur, messageAdmin);

    // Pas admin : on cache le formulaire et les commandes (le back bloque aussi)
    if (!estAdmin(utilisateur)) {
      afficherMessage(messageAdmin, 'Accès refusé : cette page est réservée aux admins.', 'erreur');
      return;
    }

    masquerMessage(messageAdmin);
    sectionAjout.hidden = false;
    ouvrirSectionCommandes();
  } catch (erreur) {
    traiterErreur(erreur, messageAdmin);
  }
}

formulaire.addEventListener('submit', async (evenement) => {
  evenement.preventDefault();
  masquerMessage(messageAjout);

  const { nom, prix } = formulaire.elements;
  afficherErreurChamp(nom, '');
  afficherErreurChamp(prix, '');

  // Sinon le back change 1,5 en 1 sans le dire
  if (prix.validity.badInput || prix.validity.stepMismatch) {
    afficherErreurChamp(prix, 'Le prix doit être un nombre entier.');
    prix.focus();
    return;
  }

  boutonAjout.disabled = true;
  let champAFocaliser = nom;

  try {
    await creerObjet({
      nom: nom.value.trim(),
      prix: prix.value === '' ? null : Number(prix.value),
    });
    formulaire.reset();
    afficherMessage(messageAjout, 'Objet ajouté au catalogue.', 'succes');
  } catch (erreur) {
    const champsRefuses = [nom, prix].filter((champ) => erreur.erreurs?.[champ.name]);
    champsRefuses.forEach((champ) => afficherErreurChamp(champ, erreur.erreurs[champ.name]));

    if (champsRefuses.length > 0) {
      afficherMessage(messageAjout, 'L’objet n’a pas pu être ajouté : corrigez les champs indiqués.', 'erreur');
      [champAFocaliser] = champsRefuses;
    } else {
      traiterErreur(erreur, messageAjout);
    }
  } finally {
    boutonAjout.disabled = false;
    champAFocaliser.focus();
  }
});

ouvrirPage();
