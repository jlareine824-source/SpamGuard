# Reponses aux questions de cours

## 1. Exactitude trompeuse d'un classificateur toujours `ham`

Un classificateur qui predit toujours `ham` peut obtenir une exactitude elevee lorsque les SMS legitimes sont majoritaires. Cependant, son rappel sur la classe `spam` est egal a zero : il ne detecte aucune arnaque.

L'exactitude seule masque donc ce defaut et ne suffit pas pour evaluer le filtre anti-spam.

## 2. Priorite entre rappel et precision pour une arnaque

Pour un filtre anti-arnaque, un faux negatif laisse passer un SMS frauduleux. Le rappel de la classe `spam` est donc prioritaire, car il mesure la proportion d'arnaques correctement bloquees. La precision reste aussi importante : elle evite de bloquer trop de SMS legitimes.

## 3. Persistance de l'historique Android

Lorsqu'on ferme entièrement l'application puis qu'on la relance, l'historique disparaît. Les analyses sont conservees en memoire dans `SpamGuardRepository` avec des objets LiveData. Cette memoire est detruite lorsque le processus Android s'arrete.

Pour conserver l'historique entre plusieurs ouvertures, il faudrait ajouter une persistance locale avec Room. Un DAO enregistrerait les textes, verdicts, confiances et horodatages dans une base SQLite. Le Repository chargerait ensuite les enregistrements sous forme de LiveData.

## Test d'un SMS d'arnaque en français

SMS teste :

> Félicitations, vous avez gagné 5000 euros. Cliquez immédiatement sur ce lien pour régler les frais de livraison.

La requête POST `/api/analyser` retourne HTTP 200 avec `spam: true`, `label: spam` et une probabilité de 93,87 %. Ce test confirme que le pipeline peut traiter du français, mais les scores français synthétiques ne constituent pas une validation sur des SMS réels.
## Partie A : routes de l'API hébergée

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
|---|---|---|---|---|
| GET | /api/sante | aucun | 200 | {"statut": "ok"} |
| GET | /api/modele | aucun | 200 | {"algorithme": "Naive Bayes", "exactitude": 0.9874, "precision_spam": 0.9927, "rappel_spam": 0.9128, "f1_spam": 0.951, "nb_entrainement": 4459, "nb_test": 1115, "date_entrainement": "2026-11-11 19:17"} |
| POST | /api/analyser | {"texte": "Congratulations! You won a free iPhone"} | 200 | {"spam": true, "label": "spam", "probabilite_spam": 0.8867} |
| POST | /api/analyser (texte vide) | {"texte": "   "} | 422 | {"status": 422, "message": "Le texte doit contenir entre 1 et 1000 caractères."} |

Interface Java qui décrit les appels : SpamGuardApiService
Classe Java de la réponse de /api/analyser : AnalysisResponse

## Partie D : erreurs réseau observées

| # | Situation provoquée | Méthode attendue | Résultat obtenu / méthode observée | Explication |
|---|---|---|---|---|
| 1 | Téléphone en mode avion | onFailure | **À tester sur le téléphone réel avec Logcat.** Résultat attendu : UnknownHostException ou autre exception réseau. | Le téléphone ne peut joindre ni résoudre le domaine tant que ses réseaux sont désactivés. |
| 2 | Faute de frappe dans le nom de domaine | onFailure | **À tester sur le téléphone réel avec Logcat.** Résultat attendu : erreur DNS/UnknownHostException. | Le domaine mal orthographié ne correspond à aucun nom connu ou à un enregistrement inaccessible. |
| 3 | Utilisation de http:// avec le trafic clair désactivé | onFailure | **À tester sur le téléphone réel avec Logcat.** Résultat attendu : CLEARTEXT communication non autorisée. | Le manifeste n’autorise plus le HTTP clair et l’application doit utiliser HTTPS. |
| 4 | Chemin erroné `/api/sant` | onResponse | HTTP 404, réponse `{"detail":"Not Found"}`. Test effectué depuis le poste sur `https://spamguard.sikapal.org/api/sant` le 9 décembre 2026. | Le serveur a été joint et a répondu que la route n’existe pas. |
| 5 | Texte composé d’espaces | onResponse | HTTP 422, `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}`. Test effectué depuis le poste le 9 décembre 2026. | Le serveur a reçu la requête puis a refusé sa validation côté FastAPI. |

Pendant les tests D.1 à D.5, le code doit être remis à `https://spamguard.sikapal.org/` après chaque modification. Les captures des situations physiques restent à prendre sur un vrai téléphone avec la pastille verte ou rouge.

## Bonus

- Temps de réponse Wi-Fi : **à mesurer sur le téléphone réel**.
- Temps de réponse 4G : **à mesurer sur le téléphone réel**.