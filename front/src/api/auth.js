import { ApiError, requete, verifier } from './client.js';

const ROUTES = {
  login: '/api/auth/login',
  logout: '/api/auth/logout',
  moi: '/api/auth/me',
};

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
