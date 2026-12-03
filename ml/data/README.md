# SMS datasets

## Anglais — `SMSSpamCollection`

Le fichier anglais conserve le corpus UCI original, sans ajout de colonne ni
modification :

- Source : Almeida, T. & Hidalgo, J. (2011), *SMS Spam Collection*, UCI Machine
  Learning Repository, https://doi.org/10.24432/C5CC84.
- Licence : CC BY 4.0.
- Exemples : 5 574 (4 827 `ham`, 747 `spam`).
- Après le nettoyage des doublons exacts : 5 159 (4 517 `ham`, 642 `spam`).

## Français — `french_sms.csv`

Ce fichier contient 800 messages **synthétiques** (400 `ham`, 400 `spam`),
produits par `generate_french_sms.py` à partir de gabarits rédigés pour ce projet.
Ils ne proviennent pas de conversations réelles et ne contiennent ni vrais noms,
ni numéros de téléphone, ni coordonnées personnelles. Les gabarits couvrent des
échanges ordinaires et des scénarios de fraude courants. La source est le
générateur du projet ; aucune licence de corpus tiers ne s'applique.

Pour recréer le fichier de façon déterministe :

```powershell
python ml/data/generate_french_sms.py
```

Format CSV UTF-8, séparateur `;`, colonnes `label` et `texte`. Les deux fichiers
sources ne contiennent pas de colonne de langue : `ml/train.py` l'ajoute au
chargement (`en` ou `fr`).

## Nettoyage et équilibre

Avant le découpage entraînement/test, le chargement retire les lignes vides, les
labels autres que `ham`/`spam`, les textes de plus de 1 000 caractères et les
doublons dont le texte est identique après `strip` et passage en minuscules.
Les effectifs ham/spam sont affichés séparément par langue. Le corpus anglais
UCI reste volontairement inchangé et déséquilibré ; la régression logistique
utilise `class_weight="balanced"`. Le corpus français synthétique est équilibré.

Le jeu de test français garde ensemble les messages issus d'un même gabarit
pour limiter les fuites entre entraînement et test. Malgré cette précaution,
les scores restent une mesure sur des exemples synthétiques ; ils ne remplacent
pas une évaluation indépendante sur des SMS français réels et consentis.
