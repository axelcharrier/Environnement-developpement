import { ApiError, SessionExpireeError } from '../api/client.js';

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

// Va à la connexion, puis revient sur cette page une fois connecté
export function allerALaConnexion() {
  const retour = encodeURIComponent(window.location.pathname);
  window.location.replace(`/connexion.html?session=expiree&retour=${retour}`);
}

export function traiterErreur(erreur, element) {
  // Pas connecté : on va à la connexion
  if (erreur instanceof SessionExpireeError) {
    allerALaConnexion();
    return;
  }
  afficherMessage(element, texteErreur(erreur), 'erreur');
}
