# Réponses — TD final de développement mobile

**Étudiant : MESSI ATANAGANA B.A.F — ITT3RC**

## Partie A — Explorer l’API

Réponses vérifiées sur `https://spamguard.sikapal.org`.

| Méthode | URL | Corps envoyé (JSON) | HTTP | Réponse reçue (JSON) |
|---|---|---|---:|---|
| GET | `/api/sante` | Aucun | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | Aucun | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| POST | `/api/analyser` | `{"texte":"Congratulations! You won a free iPhone. Click here to claim"}` | 200 | `{"spam":true,"label":"spam","probabilite_spam":0.9906}` |
| POST | `/api/analyser` (texte vide) | `{"texte":""}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

Dans le projet, `SpamGuardApiService` décrit les routes Retrofit. La réponse d’analyse est la classe `AnalysisResponse`.

## Partie B — Pointer l’application vers le serveur

L’URL par défaut `https://spamguard.sikapal.org/` est définie dans `android/app/build.gradle`, puis utilisée par `RetrofitClient`. La barre finale est obligatoire : sans elle, Retrofit lève `IllegalArgumentException: baseUrl must end in /`.

Le manifeste garde la permission `INTERNET`. La configuration pour autoriser le HTTP local n’est plus nécessaire avec l’API en HTTPS. Une icône est déclarée dans le manifeste (`@drawable/ic_launcher`).

La compilation est vérifiable dans le projet, mais l’installation et les essais Wi-Fi/4G ainsi que les captures demandées doivent être faits sur un vrai téléphone; ils ne sont pas confirmés ici.

## Partie C — Vérifier l’état du serveur

`EtatServeur` représente le JSON de santé avec le champ `statut`. `SpamGuardApiService.getHealth()` appelle `GET /api/sante`; `SpamGuardRepository` fournit l’appel au `AnalysisViewModel`. Celui-ci publie un état de chargement, puis le résultat ou l’erreur dans un `LiveData`. `MainActivity` observe cet état, relance la vérification dans `onResume()` et au toucher de la pastille.

| État | Texte attendu | Couleur attendue |
|---|---|---|
| Chargement | Vérification… | Neutre |
| Succès (`statut` = `ok`) | Serveur en ligne | Vert |
| Erreur | Serveur hors ligne | Rouge |

À noter : le serveur vérifié renvoie actuellement `{"statut":"ok"}` sans champ `langues`, alors que l’écran vérifie aussi la présence du français avant d’afficher l’état vert. Ce point peut donc afficher un avertissement au lieu du vert attendu.

## Partie D — Erreurs réseau

Les messages exacts peuvent varier selon Android. Les erreurs réseau ci-dessous sont les résultats attendus; les essais sur téléphone ne sont pas confirmés ici.

| Situation | Méthode appelée | Message ou exception attendue | Explication |
|---|---|---|---|
| Téléphone en mode avion | `onFailure` | `UnknownHostException` ou erreur de connexion | Le téléphone ne peut pas joindre le serveur. |
| Faute de frappe dans le domaine | `onFailure` | `UnknownHostException: Unable to resolve host …` | Le DNS ne trouve pas le nom de domaine. |
| URL `http://` au lieu de `https://` | `onFailure` | `CLEARTEXT communication … not permitted` ou `UnknownServiceException` | Android bloque le HTTP non sécurisé. |
| Route `api/sant` | `onResponse` | HTTP 404, `{"detail":"Not Found"}` | Le serveur répond, mais la route est inconnue. |
| Texte composé d’espaces, sans validation côté app | `onResponse` | HTTP 422, `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` | L’API retire les espaces puis refuse le texte vide. |

L’application affiche le type et le message des erreurs réseau et les écrit dans Logcat avec `Log.e`. Une réponse 404 ou 422 passe par `onResponse`, car le serveur a bien répondu.

## Questions de compréhension

1. Seule l’adresse du serveur change : les routes et le format JSON restent identiques. Retrofit et Gson peuvent donc réutiliser les mêmes interfaces et modèles.
2. `10.0.2.2` est une adresse spéciale de l’émulateur qui redirige vers le PC hôte. Sur un téléphone réel, elle ne désigne pas ce PC.
3. `onFailure` signifie qu’aucune réponse HTTP n’a été reçue (réseau, DNS ou TLS). `onResponse` est appelé dès qu’une réponse arrive, même avec un code 404 ou 422.
4. `network_security_config.xml` servait à autoriser le HTTP local. L’API utilise HTTPS, donc cette exception n’est plus utile; la permission `INTERNET` reste nécessaire.
