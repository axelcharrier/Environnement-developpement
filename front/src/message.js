import { ApiError } from './api.js';

// Montre un message (erreur, succes ou info)
export function afficherMessage(element, texte, variante) {
  element.className = `message message--${variante}`;
  element.textContent = texte;
  element.hidden = false;
}

// Cache le message
export function masquerMessage(element) {
  element.hidden = true;
}

// Choisit le texte à montrer
export function texteErreur(erreur) {
  if (erreur instanceof ApiError) return erreur.message;

  // Erreur pas prévue : on la note dans la console
  console.error(erreur);
  return 'Une erreur inattendue est survenue. Réessayez plus tard.';
}
