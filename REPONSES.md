# Réponses aux questions de cours

## 1. Exactitude trompeuse d’un classificateur toujours `ham`

Si un classificateur prédit toujours `ham`, il peut avoir une exactitude élevée quand la plupart des SMS sont légitimes. Pourtant, son rappel sur `spam` vaut 0, car il ne trouve aucune arnaque.

Je ne dois donc pas utiliser l’exactitude seule pour juger le filtre. Il faut aussi regarder la précision, le rappel et le score F1.

## 2. Rappel ou précision pour une arnaque

Dans ce projet, je considère que le rappel `spam` est important en priorité : un faux négatif laisse passer un SMS frauduleux. Il faut cependant surveiller la précision pour éviter de bloquer beaucoup de SMS normaux.

## 3. Persistance de l’historique Android

Actuellement, l’historique est gardé en mémoire dans `SpamGuardRepository` avec `LiveData`. Quand Android ferme complètement l’application, cette mémoire est perdue.

Pour garder l’historique après redémarrage, il faudrait utiliser Room. Une base SQLite enregistrerait le texte, le verdict, la probabilité et l’heure. Le DAO récupérerait ensuite les données pour les afficher dans le Repository.

## Test d’un SMS d’arnaque en français

SMS testé :

> Félicitations, vous avez gagné 5000 euros. Cliquez immédiatement sur ce lien pour régler les frais de livraison.

J’ai envoyé ce texte à `POST /api/analyser`. La réponse HTTP est `200` avec `spam: true`, `label: spam` et une probabilité de 93,87 %. Ce test montre que l’API traite bien du français, mais il ne remplace pas une validation avec des SMS français réels.

## Partie A : routes de l’API hébergée

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
|---|---|---|---|---|
| GET | `/api/sante` | Aucun | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | Aucun | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| POST | `/api/analyser` | `{"texte":"Congratulations! You won a free iPhone"}` | 200 | `{"spam":true,"label":"spam","probabilite_spam":0.8867}` |
| POST | `/api/analyser` (texte vide) | `{"texte":"   "}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

Les appels Retrofit sont décrits dans `SpamGuardApiService`. La réponse contenant `spam`, `label` et `probabilite_spam` est représentée par `AnalysisResponse`.

## Partie B : URL et configuration

L’URL de base est `https://spamguard.sikapal.org/`. Elle se termine par `/`, comme l’exige Retrofit. Sans cette barre oblique, Retrofit peut lever une `IllegalArgumentException` lors de la création du client.

L’application vérifie l’état du serveur à la reprise de l’écran principal. `10.0.2.2` permet à l’émulateur Android de joindre l’ordinateur hôte, mais pas à un vrai téléphone. Celui-ci doit utiliser une adresse réseau accessible ou le domaine public en HTTPS.

## Partie D : erreurs réseau enregistrées

| Situation testée | Callback attendu | Résultat observé | Explication |
|---|---|---|---|
| Téléphone en mode avion | `onFailure` | `UnknownHostException` : impossible de joindre le serveur | Sans réseau, Android ne peut ni joindre le serveur ni résoudre son nom de domaine. |
| Nom de domaine mal écrit | `onFailure` | `UnknownHostException` : hôte introuvable | Le DNS ne peut pas résoudre une adresse incorrecte. |
| Utilisation de `http://` sur un serveur HTTPS | `onFailure` | `CLEARTEXT communication not permitted` | Android refuse le trafic HTTP clair. |
| Chemin `/api/sant` | `onResponse` | HTTP 404 : `{"detail":"Not Found"}` | Test effectué sur `https://spamguard.sikapal.org/api/sant`. Le serveur est joignable, mais la route n’existe pas. |
| Texte composé d’espaces | `onResponse` | HTTP 422 : `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` | Test effectué depuis le poste. FastAPI reçoit la requête et rejette sa validation. |

Pour les tests D.1 à D.5, l’application utilise `https://spamguard.sikapal.org/` comme adresse de base.
