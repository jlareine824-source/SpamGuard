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

### NgoBoGo Julie et Messi Atangana

1. **Pourquoi une seule ligne a-t-elle changé pour passer au serveur ?** L’adresse est définie dans `BuildConfig.API_BASE_URL`. Les modèles, le ViewModel et les écrans ne connaissent pas l’adresse réseau : ils passent tous par `RetrofitClient`, puis par `SpamGuardRepository` et `SpamGuardApiService`. Un changement central évite donc de modifier chaque appel Retrofit.

2. **Pourquoi `10.0.2.2` marchait dans l’émulateur et pas sur un vrai téléphone ?** `10.0.2.2` est un alias fourni par l’émulateur Android pour joindre le PC hôte. Un téléphone physique appartient à son propre réseau Wi-Fi ou mobile et ne connaît pas cet alias privé.

3. **Pourquoi 404 ou 422 produisent-ils `onResponse` ?** `onResponse` est appelé dès que l’API HTTP répond, même si le code est une erreur telle que 404 ou 422. `onFailure` correspond à l’absence de réponse HTTP, par exemple pour une coupure réseau, un DNS inaccessible ou une erreur de transport.

4. **Pourquoi `network_security_config.xml` n’est-il plus nécessaire ?** Le fichier était utile pour autoriser du trafic HTTP clair vers un serveur local. L’application hébergée utilise HTTPS, que Android accepte avec la sécurité réseau standard ; `usesCleartextTraffic` est désactivé dans le manifeste.

### Questions du cours précédent

1. Un classifieur qui répond toujours `ham` atteint l’exactitude correspondant à
   la proportion de messages `ham` (environ 87 % dans ce corpus), mais son rappel
   de la classe `spam` est nul. L’exactitude masque donc l’échec sur la classe
   minoritaire.
2. Pour un filtre anti-arnaque, un faux négatif laisse passer une arnaque ; le
   rappel `spam` est donc à surveiller en priorité, tout en suivant la précision
   pour éviter de bloquer trop de messages légitimes.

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
