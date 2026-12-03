const formatNombre = new Intl.NumberFormat('fr-FR');

export function formaterPrix(prix) {
  return `${formatNombre.format(prix)} ${prix > 1 ? 'pièces' : 'pièce'} d’or`;
}
