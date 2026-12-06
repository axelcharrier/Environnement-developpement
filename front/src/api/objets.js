import { requete, verifier } from './client.js';

const ROUTES = {
  objets: '/api/objet',
  creation: '/api/objet/create',
};

export async function chargerObjets() {
  const reponse = await verifier(await requete(ROUTES.objets));
  return reponse.json();
}

export async function creerObjet(objet) {
  await verifier(
    await requete(ROUTES.creation, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(objet),
    }),
    'L’objet n’a pas pu être ajouté.',
  );
}
