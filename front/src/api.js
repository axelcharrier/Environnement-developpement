const ROUTES = {
  csrf: '/api/csrf',
  login: '/api/auth/login',
  logout: '/api/auth/logout',
  moi: '/api/auth/me',
  objets: '/api/objet',
  creationObjet: '/api/objet/create',
  commandes: '/api/commande',
};


const METHODES_SANS_CSRF = ['GET', 'HEAD', 'OPTIONS'];

// Une erreur qu’on peut montrer à l’écran. erreurs : le message de chaque champ refusé
export class ApiError extends Error {
  constructor(message, { erreurs = {}, ...options } = {}) {
    super(message, options);
    this.erreurs = erreurs;
  }
}

export class SessionExpireeError extends ApiError {}

function lireCookie(nom) {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith(`${nom}=`));
  return cookie ? decodeURIComponent(cookie.slice(nom.length + 1)) : null;
}

// Envoie la demande au back, avec les cookies
async function appeler(url, options) {
  try {
    return await fetch(url, { ...options, credentials: 'same-origin' });
  } catch (erreur) {
    throw new ApiError('Impossible de joindre le serveur. Vérifiez votre connexion.', { cause: erreur });
  }
}

// Donne le jeton qui protège nos demandes
async function obtenirJetonCsrf() {
  const jeton = lireCookie('XSRF-TOKEN');
  if (jeton) return jeton;

  const reponse = await appeler(ROUTES.csrf);
  if (!reponse.ok || reponse.redirected) {
    throw new ApiError('Le serveur ne répond pas correctement. Réessayez plus tard.');
  }
  return (await reponse.json()).token;
}

async function requete(url, options = {}) {
  const methode = options.method ?? 'GET';
  const headers = new Headers(options.headers);

  if (!METHODES_SANS_CSRF.includes(methode)) {
    headers.set('X-XSRF-TOKEN', await obtenirJetonCsrf());
  }

  return appeler(url, { ...options, headers });
}

async function lireErreur(reponse) {
  try {
    const { message, erreurs } = await reponse.json();
    return { message, erreurs: erreurs ?? {} };
  } catch {
    return {};
  }
}

async function verifier(reponse, echec = '') {
  // 401 : pas connecté
  if (reponse.status === 401 || reponse.redirected) {
    throw new SessionExpireeError('Votre session a expiré. Reconnectez-vous.');
  }
  // 403 : pas le droit
  if (reponse.status === 403) {
    throw new ApiError('Accès refusé : vous n’avez pas les droits nécessaires.');
  }
  if (reponse.status >= 500) {
    throw new ApiError(`${echec} Le serveur a rencontré un problème. Réessayez plus tard.`.trim());
  }
  if (!reponse.ok) {
    const { message, erreurs } = await lireErreur(reponse);
    throw new ApiError(`${echec} ${message || 'La demande est invalide.'}`.trim(), { erreurs });
  }
  return reponse;
}

// Se connecter : true si c’est bon, false si c’est refusé
export async function seConnecter(username, password) {
  const reponse = await requete(ROUTES.login, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password }),
  });

  // Mauvais nom ou mauvais mot de passe
  if (reponse.status === 401) return false;
  if (reponse.status === 403) throw new ApiError('Connexion refusée. Rechargez la page, puis réessayez.');
  if (!reponse.ok) throw new ApiError('La connexion est indisponible. Réessayez plus tard.');
  return true;
}

export async function seDeconnecter() {
  await verifier(await requete(ROUTES.logout, { method: 'POST' }));
}

// Donne l’utilisateur connecté, ou null si personne n’est connecté
export async function chargerUtilisateur() {
  const reponse = await requete(ROUTES.moi);
  if (reponse.status === 401) return null;
  await verifier(reponse);
  return reponse.json();
}

export function estAdmin(utilisateur) {
  return Boolean(utilisateur?.roles.includes('ROLE_ADMIN'));
}

export async function chargerObjets() {
  const reponse = await verifier(await requete(ROUTES.objets));
  return reponse.json();
}

export async function creerObjet(objet) {
  await verifier(
    await requete(ROUTES.creationObjet, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(objet),
    }),
    'L’objet n’a pas pu être ajouté.',
  );
}

// lignes : [{ objetId, quantite }]. Donne la commande créée par le back
export async function envoyerCommande(lignes) {
  const reponse = await verifier(
    await requete(ROUTES.commandes, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ lignes }),
    }),
    'La commande n’a pas pu être envoyée.',
  );
  return reponse.json();
}

// Un admin reçoit toutes les commandes, avec leurs lignes
export async function chargerCommandes() {
  const reponse = await verifier(await requete(ROUTES.commandes));
  return reponse.json();
}

// statut : EN_ATTENTE, EN_PREPARATION, EN_COURS_LIVRAISON ou LIVRE (admin)
export async function changerStatut(idCommande, statut) {
  await verifier(
    await requete(`${ROUTES.commandes}/${idCommande}/update-statut`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ statut }),
    }),
    'Le statut n’a pas pu être changé.',
  );
}

// Le back refuse de supprimer la dernière ligne d’une commande (admin)
export async function supprimerLigne(idCommande, idLigne) {
  await verifier(
    await requete(`${ROUTES.commandes}/${idCommande}/ligne/${idLigne}/delete`, { method: 'DELETE' }),
    'La ligne n’a pas pu être supprimée.',
  );
}

export async function supprimerCommande(idCommande) {
  await verifier(
    await requete(`${ROUTES.commandes}/${idCommande}/delete`, { method: 'DELETE' }),
    'La commande n’a pas pu être supprimée.',
  );
}
