// Les adresses du back
const ROUTES = {
  csrf: '/api/csrf',
  login: '/login',
  objets: '/api/objet',
  creationObjet: '/api/objet/create',
};

// Ces demandes ne changent rien : pas besoin de jeton
const METHODES_SANS_CSRF = ['GET', 'HEAD', 'OPTIONS'];

// Une erreur qu’on peut montrer à l’écran
export class ApiError extends Error {}

// L’erreur quand il faut se reconnecter
export class SessionExpireeError extends ApiError {}

// Cherche un cookie par son nom
function lireCookie(nom) {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith(`${nom}=`));
  return cookie ? decodeURIComponent(cookie.slice(nom.length + 1)) : null;
}

// Envoie la demande au back, avec les cookies
async function appeler(url, options) {
  try {
    return await fetch(url, { ...options, credentials: 'same-origin' });
  } catch (erreur) {
    // Le serveur ne répond pas
    throw new ApiError('Impossible de joindre le serveur. Vérifiez votre connexion.', { cause: erreur });
  }
}

// Donne le jeton qui protège nos demandes
async function obtenirJetonCsrf() {
  const jeton = lireCookie('XSRF-TOKEN');
  // On a déjà le jeton
  if (jeton) return jeton;

  // Sinon, on le demande au back
  const reponse = await appeler(ROUTES.csrf);
  if (!reponse.ok || reponse.redirected) {
    throw new ApiError('Le serveur ne répond pas correctement. Réessayez plus tard.');
  }
  return (await reponse.json()).token;
}

// Prépare la demande
async function requete(url, options = {}) {
  const methode = options.method ?? 'GET';
  const headers = new Headers(options.headers);

  // On ajoute le jeton si besoin
  if (!METHODES_SANS_CSRF.includes(methode)) {
    headers.set('X-XSRF-TOKEN', await obtenirJetonCsrf());
  }

  return appeler(url, { ...options, headers });
}

// Lit le message d’erreur du back
async function lireMessage(reponse) {
  try {
    return (await reponse.json()).message;
  } catch {
    return null;
  }
}

// Regarde si la réponse est bonne
async function verifier(reponse) {
  // 401 : pas connecté
  if (reponse.status === 401 || reponse.redirected) {
    throw new SessionExpireeError('Votre session a expiré. Reconnectez-vous.');
  }
  // 403 : pas le droit
  if (reponse.status === 403) {
    throw new ApiError('Accès refusé : vous n’avez pas les droits nécessaires.');
  }
  // 500 et plus : le serveur a un problème
  if (reponse.status >= 500) {
    throw new ApiError('Le serveur a rencontré un problème. Réessayez plus tard.');
  }
  // Autre erreur : on montre le message du back
  if (!reponse.ok) {
    throw new ApiError((await lireMessage(reponse)) || 'La demande est invalide.');
  }
  return reponse;
}

// Se connecter : true si c’est bon, false si c’est refusé
export async function seConnecter(username, password) {
  const reponse = await requete(ROUTES.login, {
    method: 'POST',
    body: new URLSearchParams({ username, password }),
  });

  // Mauvais nom ou mauvais mot de passe
  if (reponse.status === 401) return false;
  // Le back change de page : on regarde s’il y a une erreur
  if (reponse.redirected) return !new URL(reponse.url).searchParams.has('error');
  if (reponse.status === 403) throw new ApiError('Connexion refusée. Rechargez la page, puis réessayez.');
  if (!reponse.ok) throw new ApiError('La connexion est indisponible. Réessayez plus tard.');
  return true;
}

// Demande la liste des objets
export async function chargerObjets() {
  const reponse = await verifier(await requete(ROUTES.objets));
  return reponse.json();
}

// Envoie un nouvel objet
export async function creerObjet(objet) {
  await verifier(
    await requete(ROUTES.creationObjet, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(objet),
    }),
  );
}
