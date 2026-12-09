# Réponses — TD final SpamGuard

## Questions de cours

1. Un classificateur qui répond toujours `ham` peut avoir une bonne exactitude si les messages légitimes sont majoritaires. Mais son rappel `spam` est nul : il ne détecte aucune arnaque.
2. Le rappel `spam` est prioritaire, car un faux négatif laisse passer une arnaque. La précision compte aussi pour éviter de bloquer des messages légitimes.
3. L’historique est gardé en mémoire par `SpamGuardRepository`; il disparaît à la fermeture complète de l’application. Pour le conserver, on peut utiliser Room.

## Test d’un SMS en français

SMS : « Félicitations, vous avez gagné 5000 euros. Cliquez sur ce lien pour régler les frais de livraison. »

L’API répond `spam: true` avec une probabilité de 93,87 %. Le test fonctionne, mais le corpus français étant synthétique, ce résultat ne garantit pas les performances sur de vrais SMS.

## Partie A — API hébergée

Tests effectués sur `https://spamguard.sikapal.org`.

| Méthode et route | Requête | HTTP | Résultat |
|---|---|---:|---|
| `GET /api/sante` | Aucune | 200 | `{"statut":"ok"}` |
| `GET /api/modele` | Aucune | 200 | Naive Bayes; exactitude 0,9874; précision spam 0,9927; rappel spam 0,9128; F1 0,951 |
| `POST /api/analyser` | `{"texte":"Congratulations! You won a free iPhone. Click here to claim"}` | 200 | `spam: true`, probabilité 0,9906 |
| `POST /api/analyser` | `{"texte":""}` | 422 | Le texte doit contenir entre 1 et 1000 caractères |

Retrofit utilise `SpamGuardApiService` et le résultat d’analyse est représenté par `AnalysisResponse`.

## Partie B — URL et configuration

L’URL de base est `https://spamguard.sikapal.org/`. La barre finale est obligatoire pour Retrofit. Si l’URL et le format JSON de l’API ne changent pas, les routes et les modèles Android restent les mêmes.

`10.0.2.2` fonctionne pour joindre l’ordinateur depuis l’émulateur, pas depuis un téléphone réel. Le téléphone doit utiliser une adresse accessible, comme le domaine HTTPS. Android autorise déjà HTTPS; il ne faut donc pas activer le HTTP en clair pour cette API.

## Partie D — Erreurs réseau

| Situation | Callback | Réponse ou erreur attendue | Explication |
|---|---|---|---|
| Téléphone en mode avion | `onFailure` | Erreur de connexion ou `UnknownHostException` | Le téléphone n’a pas accès au réseau. |
| Nom de domaine incorrect | `onFailure` | `UnknownHostException` | Le DNS ne trouve pas le serveur. |
| URL en `http://` au lieu de `https://` | `onFailure` | Erreur `CLEARTEXT ... not permitted` ou `UnknownServiceException` | Android bloque le HTTP non sécurisé. |
| Route `/api/sant` incorrecte | `onResponse` | HTTP 404, `{"detail":"Not Found"}` | Le serveur répond, mais la route n’existe pas. |
| Texte composé d’espaces | `onResponse` | HTTP 422, texte invalide | L’API refuse le texte vide après suppression des espaces. |

`onFailure` indique qu’aucune réponse HTTP n’a été reçue. `onResponse` est appelé dès qu’une réponse HTTP arrive, même si son code est une erreur. L’application affiche et journalise les erreurs.

Les tests en mode avion et le blocage HTTP doivent être vérifiés sur un téléphone; les messages exacts peuvent varier selon Android.
