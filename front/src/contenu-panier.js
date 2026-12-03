// Le panier est gardé dans le navigateur : il reste après un rechargement
const CLE = 'donjon-panier';

export const QUANTITE_MAX = 99;

export function quantiteValide(quantite) {
  return Number.isInteger(quantite) && quantite >= 1 && quantite <= QUANTITE_MAX;
}

// Donne les lignes du panier : [{ id, quantite }]
export function lirePanier() {
  try {
    const lignes = JSON.parse(localStorage.getItem(CLE)) ?? [];
    // On ignore ce qui a été mal écrit (par exemple modifié à la main)
    return Array.isArray(lignes)
      ? lignes.filter((l) => Number.isInteger(l?.id) && quantiteValide(l.quantite))
      : [];
  } catch {
    return [];
  }
}

function enregistrer(lignes) {
  localStorage.setItem(CLE, JSON.stringify(lignes));
}

export function nombreArticles() {
  return lirePanier().reduce((total, ligne) => total + ligne.quantite, 0);
}

export function quantiteDe(id) {
  return lirePanier().find((ligne) => ligne.id === id)?.quantite ?? 0;
}

// Ajoute 1 objet, sans dépasser le maximum. Donne la nouvelle quantité
export function ajouterAuPanier(id) {
  const lignes = lirePanier();
  const ligne = lignes.find((l) => l.id === id);
  if (!ligne) lignes.push({ id, quantite: 1 });
  else ligne.quantite = Math.min(ligne.quantite + 1, QUANTITE_MAX);
  enregistrer(lignes);
  return ligne?.quantite ?? 1;
}

export function changerQuantite(id, quantite) {
  enregistrer(lirePanier().map((l) => (l.id === id ? { ...l, quantite } : l)));
}

export function retirerDuPanier(id) {
  enregistrer(lirePanier().filter((l) => l.id !== id));
}

export function viderPanier() {
  localStorage.removeItem(CLE);
}
