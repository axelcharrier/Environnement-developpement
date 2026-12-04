import { requete, verifier } from './client.js';

const ROUTE = '/api/commande';

// lignes : [{ objetId, quantite }]. Donne la commande créée par le back
export async function envoyerCommande(lignes) {
  const reponse = await verifier(
    await requete(ROUTE, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ lignes }),
    }),
    'La commande n’a pas pu être envoyée.',
  );
  return reponse.json();
}

// Un admin reçoit toutes les commandes, avec leurs lignes
export async function chargerCommandes() {
  const reponse = await verifier(await requete(ROUTE));
  return reponse.json();
}

// statut : EN_ATTENTE, EN_PREPARATION, EN_COURS_LIVRAISON ou LIVRE (admin)
export async function changerStatut(idCommande, statut) {
  await verifier(
    await requete(`${ROUTE}/${idCommande}/update-statut`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ statut }),
    }),
    'Le statut n’a pas pu être changé.',
  );
}

// Le back refuse de supprimer la dernière ligne d’une commande (admin)
export async function supprimerLigne(idCommande, idLigne) {
  await verifier(
    await requete(`${ROUTE}/${idCommande}/ligne/${idLigne}/delete`, { method: 'DELETE' }),
    'La ligne n’a pas pu être supprimée.',
  );
}

export async function supprimerCommande(idCommande) {
  await verifier(
    await requete(`${ROUTE}/${idCommande}/delete`, { method: 'DELETE' }),
    'La commande n’a pas pu être supprimée.',
  );
}
