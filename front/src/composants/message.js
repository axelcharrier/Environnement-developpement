import { ApiError, SessionExpireeError } from '../api/client.js';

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

  console.error(erreur);
  return 'Une erreur inattendue est survenue. Réessayez plus tard.';
}

export function allerALaConnexion() {
  const retour = encodeURIComponent(window.location.pathname);
  window.location.replace(`/connexion.html?session=expiree&retour=${retour}`);
}

export function traiterErreur(erreur, element) {
  if (erreur instanceof SessionExpireeError) {
    allerALaConnexion();
    return;
  }
  afficherMessage(element, texteErreur(erreur), 'erreur');
}
