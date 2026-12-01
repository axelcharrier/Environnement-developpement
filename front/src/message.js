import { ApiError, SessionExpireeError } from './api.js';

// Montre un message (erreur, succes ou info)
export function afficherMessage(element, texte, variante) {
  element.className = `message message--${variante}`;
  element.textContent = texte;
  element.hidden = false;
}

export function masquerMessage(element) {
  element.hidden = true;
}

export function texteErreur(erreur) {
  if (erreur instanceof ApiError) return erreur.message;

  // Erreur pas prévue : on la note dans la console
  console.error(erreur);
  return 'Une erreur inattendue est survenue. Réessayez plus tard.';
}

export function traiterErreur(erreur, element) {
  // Pas connecté : on va à la connexion
  if (erreur instanceof SessionExpireeError) {
    window.location.replace('/connexion.html?session=expiree');
    return;
  }
  afficherMessage(element, texteErreur(erreur), 'erreur');
}
