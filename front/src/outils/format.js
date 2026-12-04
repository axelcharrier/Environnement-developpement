const formatNombre = new Intl.NumberFormat('fr-FR');
const formatDate = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'short', timeStyle: 'short' });

export function formaterPrix(prix) {
  return `${formatNombre.format(prix)} ${prix > 1 ? 'pièces' : 'pièce'} d’or`;
}

export function formaterDate(texte) {
  const date = new Date(texte);
  return Number.isNaN(date.getTime()) ? '' : formatDate.format(date);
}
