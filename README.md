# MEMBRE DU GROUPE
NGOBOGO JULIE ITT3IR
MESSI ATANGANA ITT3RC
# SpamGuard

Détection de SMS frauduleux avec un pipeline scikit-learn exposé par FastAPI.
L’application Android utilise le package `com.supptic.spamguard`.

## Utilisateur A — Partie serveur

Les datasets anglais UCI et français synthétique de `ml/data/`, leurs sources,
licences et limites sont décrits dans [`ml/data/README.md`](ml/data/README.md).

### Installer et entraîner

Sous Windows PowerShell :

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
python ml/train.py
```

Le fichier français déterministe peut être recréé avec
`python ml/data/generate_french_sms.py`. L'entraînement compare un Naive Bayes et
une régression logistique avec TF-IDF de mots et de caractères. Les métriques
globales conservent les clés compatibles avec l'application Android ; les
résultats par langue et matrices de confusion sont également enregistrés dans
`ml/modele/metrics.json`. Les scores français portent sur des exemples
synthétiques et ne représentent pas une validation sur des SMS réels.

Le découpage est stratifié par langue et classe et garde les groupes de gabarits
français séparés entre entraînement et test. Le modèle retenu est ensuite
sauvegardé dans `ml/modele/`.

Dernière évaluation (4 décembre 2026) :

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---:|---:|---:|---:|
| Naive Bayes | 0,9888 | 0,9900 | 0,9466 | 0,9679 |
| Régression logistique | 0,9908 | 0,9805 | 0,9663 | 0,9734 |

| Jeu de test | Exactitude | Précision spam | Rappel spam | F1 spam | Exemples |
|---|---:|---:|---:|---:|---:|
| Global | 0,9908 | 0,9805 | 0,9663 | 0,9734 | 1 192 |
| Français synthétique | 1,0000 | 1,0000 | 1,0000 | 1,0000 | 160 |
| Anglais UCI | 0,9893 | 0,9680 | 0,9453 | 0,9565 | 1 032 |

Les résultats français évaluent des gabarits synthétiques tenus à l'écart de
l'entraînement et ne prédisent pas la performance sur des SMS français réels.
Avant l'ajout du français, le rappel spam anglais était de 0,9128 ; le rappel
français n'avait pas été mesuré. `metrics.json` est régénéré à chaque
entraînement.

### Lancer l’API

Après l’entraînement :

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

Documentation interactive : <http://localhost:8000/docs>

Routes disponibles :

| Méthode | URL | Résultat |
|---|---|---|
| GET | `/api/sante` | `{"statut":"ok"}` |
| GET | `/api/modele` | Métriques enregistrées |
| POST | `/api/analyser` | Verdict pour `{"texte":"..."}` (1 à 1 000 caractères) |

### Limites connues

Le corpus français est synthétique et doit être complété par un corpus réel
licencié avant de tirer des conclusions sur les SMS en français. L’historique
Android est conservé en mémoire pendant la session et disparaît à la fermeture
complète de l’application.

## Utilisateur A — Écran Historique

Les sources Java et ressources de l’écran se trouvent sous
`android/app/src/main/`. Elles utilisent les contrats de `Analyse`,
`ReponseAnalyse` et `AnalyseViewModel` décrits dans le TP Partie 2. L’entrée
Historique est branchée depuis la barre d’outils et l’activité est déclarée
dans le manifeste. Les enregistrements et la commande pour vider l’historique
utilisent `SpamGuardRepository`; fusionner d’abord la branche
`feature/android-network`, qui fournit ce dépôt ainsi que l’enregistrement de
chaque réponse réussie. L’historique est conservé en mémoire pendant la session,
pas après la fermeture complète de l’application.

## Questions de cours

1. Un classifieur qui répond toujours `ham` atteint l’exactitude correspondant à
   la proportion de messages `ham` (environ 87 % dans ce corpus), mais son rappel
   de la classe `spam` est nul. L’exactitude masque donc l’échec sur la classe
   minoritaire.
2. Pour un filtre anti-arnaque, un faux négatif laisse passer une arnaque ; le
   rappel `spam` est donc à surveiller en priorité, tout en suivant la précision
   pour éviter de bloquer trop de messages légitimes.

## Questions de compréhension — API hébergée

1. Retrofit adresse une interface qui décrit les routes et leurs contrats. Tant
   que le serveur hébergé conserve ces routes et le même JSON, changer l’URL de
   base suffit : Gson reconstruit les mêmes modèles et le ViewModel ainsi que
   l’interface restent indépendants de l’hôte.
2. `10.0.2.2` est une adresse spéciale de l’émulateur Android qui redirige vers
   l’ordinateur hôte. Sur un téléphone réel, elle ne désigne pas le PC ; le
   téléphone doit joindre une adresse réellement accessible, ici le domaine
   public en HTTPS.
3. `onFailure` signifie qu’aucune réponse HTTP exploitable n’a été reçue
   (DNS, connexion, TLS ou délai dépassé). `onResponse` est appelé dès qu’une
   réponse HTTP arrive, y compris pour un statut d’erreur comme 404 ou 422.
4. Une configuration de sécurité réseau peut autoriser le HTTP en clair pour
   des adresses locales. Cette branche l’autorisait avec
   `usesCleartextTraffic="true"` dans le manifeste ; cet accès a été retiré.
   L’API utilisée est en HTTPS, déjà autorisé et vérifié par Android ; seule la
   permission Internet reste nécessaire.

## GitHub

```powershell
git add android
git diff --cached --check
git commit -m "feat(android): écran historique des analyses"
git push -u origin feature/android-historique
```

Ouvrir ensuite une Pull Request `feature/android-historique` → `develop`.
Résoudre les éventuels conflits avec les branches Android de l’étudiant B en
gardant les deux entrées de menu et les deux activités dans le manifeste.
