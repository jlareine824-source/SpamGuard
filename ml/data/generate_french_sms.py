"""Generate a deterministic, synthetic French SMS dataset without personal data."""

import csv
from pathlib import Path


DATA_FILE = Path(__file__).with_name("french_sms.csv")

SPAM_OPENINGS = (
    "Votre colis est bloqué",
    "Alerte livraison : votre paquet est en attente",
    "Votre compte bancaire est suspendu",
    "Une opération suspecte a été détectée sur votre compte",
    "Votre portefeuille mobile est temporairement bloqué",
    "Un transfert Mobile Money est en attente",
    "Félicitations, votre numéro a été tiré au sort",
    "Vous avez gagné un cadeau exceptionnel",
    "Une offre d'emploi rémunérée vous est réservée",
    "Votre candidature a été présélectionnée",
    "Votre abonnement arrive à expiration",
    "Un remboursement vous est dû",
    "Votre facture présente un impayé",
    "Une prime spéciale vous est accordée",
    "Votre accès au service sera désactivé",
    "Un paiement est requis pour confirmer votre réservation",
    "Votre carte cadeau gratuite est disponible",
    "Votre dossier a été sélectionné pour une aide",
    "Une récompense vous attend",
    "Le service client a signalé un problème avec votre compte",
)

SPAM_ACTIONS = (
    "Payez immédiatement les frais demandés en suivant le lien reçu.",
    "Confirmez vos informations personnelles pour éviter la fermeture.",
    "Transmettez votre code secret afin de débloquer le service.",
    "Réglez les frais de traitement aujourd'hui pour recevoir le gain.",
    "Cliquez sur le lien du message et validez votre identité sans attendre.",
    "Répondez avec votre mot de passe pour récupérer l'accès.",
    "Effectuez un petit paiement pour libérer le transfert.",
    "Agissez dans l'heure, sinon votre récompense sera annulée.",
    "Envoyez vos coordonnées bancaires pour obtenir le remboursement.",
    "Ouvrez le lien et payez maintenant pour éviter une pénalité.",
    "Votre compte sera fermé si vous ne confirmez pas vos données.",
    "Fournissez le code reçu par SMS pour valider la demande.",
    "Des frais sont nécessaires avant l'envoi du colis.",
    "Versez une avance pour commencer le travail à domicile.",
    "Ne contactez pas votre banque, la vérification se fait ici.",
    "Réclamez votre cadeau en saisissant vos informations de paiement.",
    "Le transfert sera perdu si vous ne communiquez pas votre code.",
    "Payez les frais de dossier pour recevoir votre aide.",
    "Suivez le lien non vérifié pour rétablir votre accès.",
    "La dernière étape exige votre identifiant et votre code secret.",
)

HAM_OPENINGS = (
    "Salut, tu es libre ce soir",
    "Bonjour, on se retrouve devant la fac",
    "Je suis dans le bus, j'arrive bientôt",
    "Tu peux m'envoyer les notes du cours",
    "On révise ensemble après les cours",
    "N'oublie pas notre rendez-vous de demain",
    "Je passe au marché en rentrant",
    "Le repas est prêt à la maison",
    "Merci pour ton aide hier",
    "Le professeur a déplacé le cours",
    "On se retrouve à la bibliothèque",
    "Je t'appelle après la réunion",
    "Le train a quelques minutes de retard",
    "Tu veux prendre un café à midi",
    "J'ai terminé le devoir de réseau",
    "La réunion commence à quinze heures",
    "Pense à prendre ton cahier",
    "Je suis bien arrivé au campus",
    "On peut reporter notre sortie à samedi",
    "Bonne chance pour ton examen demain",
)

HAM_ENDINGS = (
    "Dis-moi quand tu peux.",
    "À tout à l'heure !",
    "Merci et bonne journée.",
    "Je te tiens au courant.",
    "À demain au campus.",
    "On en reparle tranquillement.",
    "Pas de souci, prends ton temps.",
    "Je t'attends près de l'entrée.",
    "Bon courage pour la suite.",
    "Tu me diras ce que tu en penses.",
    "Je confirmerai l'heure plus tard.",
    "À bientôt, passe le bonjour à la famille.",
    "Je garde une place pour toi.",
    "On fera ça après les cours.",
    "Merci, à tout de suite.",
    "Le document est dans le groupe de classe.",
    "Je serai là vers dix-huit heures.",
    "On partage les frais comme prévu.",
    "Bonne soirée et repose-toi bien.",
    "Préviens-moi quand tu es arrivé.",
)


def build_messages(openings: tuple[str, ...], endings: tuple[str, ...]) -> list[str]:
    messages = [
        f"{opening}. {ending}"
        for opening in openings
        for ending in endings
    ]
    if len(set(messages)) != len(messages):
        raise ValueError("Les gabarits ont produit des messages dupliqués.")
    return messages


def main() -> None:
    messages = [
        (label, text)
        for label, openings, endings in (
            ("spam", SPAM_OPENINGS, SPAM_ACTIONS),
            ("ham", HAM_OPENINGS, HAM_ENDINGS),
        )
        for text in build_messages(openings, endings)
    ]
    with DATA_FILE.open("w", encoding="utf-8", newline="") as output:
        writer = csv.writer(output, delimiter=";")
        writer.writerow(("label", "texte"))
        writer.writerows(messages)
    print(f"{len(messages)} messages synthétiques écrits dans {DATA_FILE}")


if __name__ == "__main__":
    main()
