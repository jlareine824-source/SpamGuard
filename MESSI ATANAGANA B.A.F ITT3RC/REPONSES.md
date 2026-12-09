# Réponses — questions de cours et TD API hébergée

## 1. Exactitude trompeuse d'un classificateur toujours `ham`

Un classificateur qui prédit toujours `ham` peut obtenir une exactitude élevée
lorsque les SMS légitimes sont majoritaires. Cependant, son rappel sur la classe
`spam` est égal à zéro : il ne détecte aucune arnaque. L'exactitude seule masque
donc ce défaut et ne suffit pas pour évaluer un filtre anti-spam.

## 2. Priorité entre rappel et précision pour une arnaque

Pour un filtre anti-arnaque, un faux négatif laisse passer un SMS frauduleux.
Le rappel de la classe `spam` est donc prioritaire, car il mesure la proportion
d'arnaques correctement bloquées. La précision reste aussi importante pour
éviter de bloquer trop de SMS légitimes.

## 3. Persistance de l'historique Android

Lorsqu'on ferme entièrement l'application puis qu'on la relance, l'historique
disparaît. Les analyses sont conservées en mémoire dans `SpamGuardRepository`
avec des objets LiveData. Cette mémoire est détruite lorsque le processus
Android s'arrête. Pour conserver l'historique entre plusieurs ouvertures, il
faudrait ajouter une persistance locale avec Room : un DAO enregistrerait les
textes, verdicts, confiances et horodatages dans une base SQLite, et le
Repository chargerait ensuite les enregistrements sous forme de LiveData.

## Test d'un SMS d'arnaque en français

SMS testé :

> Félicitations, vous avez gagné 5000 euros. Cliquez immédiatement sur ce lien pour régler les frais de livraison.

La requête POST `/api/analyser` retourne HTTP 200 avec `spam: true`, `label:
spam` et une probabilité de 93,87 %. Ce test confirme que le pipeline peut
traiter du français, mais les scores français synthétiques ne constituent pas
une validation sur des SMS réels.

## Partie A — Explorer l'API hébergée

Réponses vérifiées sur `https://spamguard.sikapal.org` lors de l'intégration.

| Méthode | URL | Corps envoyé (JSON) | Code HTTP | Réponse reçue (JSON) |
|---|---|---|---:|---|
| GET | `/api/sante` | Aucun | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | Aucun | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| POST | `/api/analyser` | `{"texte":"Congratulations! You won a free iPhone. Click here to claim"}` | 200 | `{"spam":true,"label":"spam","probabilite_spam":0.9906}` |
| POST | `/api/analyser` (texte vide) | `{"texte":""}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

L'interface Retrofit est `SpamGuardApiService` et le modèle de la réponse
d'analyse est `AnalysisResponse`.

## Partie B — URL et configuration

L'URL de base par défaut est `https://spamguard.sikapal.org/` dans
`android/app/build.gradle`. Elle se termine par `/`, comme l'exige Retrofit.
Sans cette barre oblique finale, Retrofit lève une
`IllegalArgumentException` au moment de créer le client (`baseUrl must end in
/`). L'APK a également une icône bouclier déclarée dans le manifeste.

L'application vérifie l'état du serveur à la reprise de l'écran principal.
L'appui sur la pastille relance le contrôle. `10.0.2.2` est une adresse
spéciale de l'émulateur Android qui redirige vers l'ordinateur hôte ; elle ne
permet pas à un téléphone réel de joindre le PC. Celui-ci doit utiliser une
adresse accessible, par exemple le domaine public en HTTPS.

Une configuration de sécurité réseau peut autoriser le HTTP en clair pour les
adresses locales. Cette branche l'autorisait avec
`usesCleartextTraffic="true"` dans le manifeste ; cet accès a été retiré.
L'API utilisée est en HTTPS, déjà autorisé et vérifié par Android ; seule la
permission Internet reste nécessaire.

## Partie D — Erreurs réseau

Les appels HTTP vers les routes valides ont été vérifiés depuis le poste de
travail. Les scénarios qui nécessitent un téléphone (mode avion et refus du
trafic HTTP clair) ne peuvent pas être mesurés ici : les exemples de messages
ci-dessous sont ceux généralement fournis par Android et peuvent varier selon
la version du système.

| Situation | Méthode appelée | Message ou réponse attendue | Explication |
|---|---|---|---|
| Téléphone en mode avion | `onFailure` | `UnknownHostException` ou erreur de connexion, avec le message système | Aucun réseau ne permet d'établir une connexion au serveur. |
| Faute de frappe dans le domaine | `onFailure` | `UnknownHostException: Unable to resolve host …` | Le DNS ne peut pas résoudre le nom d'hôte erroné. |
| URL `http://` au lieu de `https://` | `onFailure` | `UnknownServiceException` / `CLEARTEXT communication … not permitted` | Android bloque le HTTP clair, aucune réponse HTTP n'est reçue. |
| Chemin erroné `/api/sant` | `onResponse` | HTTP 404, généralement `{"detail":"Not Found"}` | Le serveur est joignable, mais cette route n'existe pas. |
| Texte composé uniquement d'espaces, envoyé sans validation Android | `onResponse` | HTTP 422, `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` | L'API retire les espaces puis refuse le texte vide. |

L'application affiche le nom et le message des exceptions `onFailure`, les
enregistre dans Logcat et conserve les messages d'erreur HTTP renvoyés par
l'API.

## Vérification sur téléphone

La compilation et les tests automatisés sont vérifiables depuis le dépôt.
L'installation, l'essai en Wi-Fi/4G et les deux captures (serveur en ligne et
mode avion) doivent être réalisés sur un vrai téléphone ; aucune capture de
téléphone n'est jointe car aucun appareil n'était disponible pendant cette
vérification.
