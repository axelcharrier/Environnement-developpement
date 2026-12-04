const ROUTE_CSRF = '/api/csrf';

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

  const reponse = await appeler(ROUTE_CSRF);
  if (!reponse.ok || reponse.redirected) {
    throw new ApiError('Le serveur ne répond pas correctement. Réessayez plus tard.');
  }
  return (await reponse.json()).token;
}

export async function requete(url, options = {}) {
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

export async function verifier(reponse, echec = '') {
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
