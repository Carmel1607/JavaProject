
# 1. Présentation du projet

En tant qu'étudiant étranger (ou côtoyant des étudiants internationaux), les démarches en préfecture pour le renouvellement du titre de séjour sont souvent une source de stress : dossiers rejetés pour une pièce manquante, obligation de recommencer toute la démarche à zéro, manque de visibilité sur l'avancement, etc.
SéjourFacile a été développé pour répondre à cette problématique :
Côté Étudiant : Déposer une demande en ligne, suivre l'état d'instruction en direct, recevoir des alertes par notification, et surtout pouvoir régulariser un dossier incomplet en téléversant la pièce manquante directement, sans devoir recréer une nouvelle demande.
Côté Agent Administratif (Préfecture) : Disposer d'un tableau de bord clair avec statistiques en temps réel, filtrer les demandes, consulter les pièces justificatives et notifier la décision (validation, demande de pièce complémentaire, rejet).

# 2. Choix techniques & Bibliothèques d'interface (UI)
Quand on développe en Java Swing de base, on se heurte très vite à un problème majeur : l'apparence par défaut (Metal / Windows 98) est complètement datée et les gestionnaires de placement natifs (GridBagLayout) rendent le positionnement fastidieux dès qu'on veut faire des cartes modernes ou des boutons arrondis.
Voici pourquoi et comment les choix d'interface ont été faits :

# A. Pourquoi FlatLaf (FlatLightLaf) ?

Le problème : Le Look & Feel natif de Swing applique des boutons rectangulaires grisâtres, gère mal les écrans haute résolution (HiDPI / Retina), et bloque la personnalisation des bordures.
La solution : FlatLaf est le standard moderne utilisé par des outils professionnels comme IntelliJ IDEA et NetBeans. Il apporte :
Un support natif du HiDPI et des polices système lissées.
La possibilité d'arrondir facilement les champs texte et les boutons (arc: 12, arc: 999 pour les boutons pilules).
Une cohérence visuelle parfaite entre Windows, Linux et macOS.

# B. Pourquoi s'inspirer de MigLayout, SwingX et JGoodies Forms ?
Au cours du projet, nous nous sommes penchés sur les bibliothèques UI réputées en Java :
MigLayout : Remplace l'incompréhensible GridBagLayout par un système de contraintes en chaîne claires (wrap 2, gap 15, fillx).
SwingX : Connue pour ses composants enrichis (JXSearchField, JXTaskPane, JXBusyLabel).
JGoodies Forms : Idéale pour les séparateurs et alignements stricts de formulaires.

# C. Moteur d'animations 60 FPS & Notifications Toast
Finis les JOptionPane bloquants à répétition : Afficher un popup modal qui bloque toute l'application pour chaque petite action dégrade l'expérience utilisateur.

ToastManager.java : Affiche des bulles de notification élégantes (Toast) dans le coin supérieur droit qui glissent avec fluidité et disparaissent automatiquement après quelques secondes.
AnimationEngine.java : Implémenté avec javax.swing.Timer et une courbe d'atténuation cubique (Ease-Out) pour animer les compteurs de statistiques et créer une secousse (shake) visuelle sur le champ de mot de passe en cas d'erreur.

# 3. Base de données & Persistance (JDBC + SQLite)

Pour respecter les consignes académiques, aucun framework lourd ou ORM magique (comme Hibernate ou Spring Boot) n'a été utilisé. Toute la persistance repose sur du pur JDBC standard.

Pourquoi SQLite ?

Zéro configuration pour le professeur : Aucun serveur MySQL ou PostgreSQL à démarrer manuellement. La base sejourfacile.db est un fichier local auto-généré à la première exécution.
Pilote JDBC utilisé : sqlite-jdbc-3.36.0.3.jar (choisi car autonome, évitant les erreurs de dépendance ClassNotFoundException: LoggerFactory des versions plus récentes).

Schéma relationnel :
utilisateur : Identifiants, mot de passe, rôle (ETUDIANT ou AGENT), numéro étranger / matricule.
dossier : Réf de la demande, type (PREMIERE_DEMANDE, RENOUVELLEMENT, CHANGEMENT_STATUT), statut (EN_ATTENTE, VALIDE, REJETE, PIECE_MANQUANTE), motif / commentaire.
document : Justificatifs attachés (chemin sur disque, nom original, taille).
notification : Alertes individuelles avec statut de lecture (est_lu = 0/1) et horodatage.

# 4. Respect des principes Objet & Architecture (MVC)
Le projet est organisé selon une architecture en couches claire :
code


fr.sejourfacile
├── model/       -> Modèle métier (Classes pures, Héritage, Interfaces)
│   ├── Utilisateur.java (Classe abstraite parent)
│   ├── Etudiant.java (Hérite d'Utilisateur)
│   ├── AgentAdministratif.java (Hérite d'Utilisateur)
│   ├── DossierDemande.java (Agrège les documents, implémente IValidable)
│   ├── DocumentJustificatif.java
│   ├── StatutDossier.java (Enumération)
│   ├── TypeDemande.java (Enumération)
│   ├── IValidable.java (Interface métier)
│   └── IExportable.java (Interface pour export d'attestation)
├── dao/         -> Accès aux données JDBC (Data Access Object)
│   ├── DatabaseConnection.java (Singleton de connexion SQLite)
│   ├── UtilisateurDAO.java
│   ├── DossierDAO.java (avec méthode completerDossier sans doublon)
│   └── NotificationDAO.java
├── util/        -> Composants graphiques modernes & utilitaires
│   ├── AnimationEngine.java (Moteur 60 FPS)
│   ├── ToastManager.java (Toasts flottants)
│   ├── CardPanel.java (Cartes avec ombre douce)
│   ├── SearchFieldModern.java (Inspiré de SwingX)
│   ├── StatusBadge.java
│   ├── DonutChartPanel.java
│   ├── BoutonCloche.java (Centre de notifications)
│   └── FileManager.java
└── view/        -> Vues Swing
    ├── FenetreConnexion.java (Split-screen 50/50 Indigo & Blanc)
    ├── FenetreAgent.java (Tableau de bord, cartes KPI, instruction)
    └── FenetreEtudiant.java (Timeline, suivi, régularisation)

Concepts fondamentaux appliqués :
Héritage & Polymorphisme : Etudiant et AgentAdministratif héritent de la classe de base Utilisateur. Lors de la connexion, le code instancie dynamiquement la bonne fenêtre selon le type réel de l'objet.
Interfaces : IValidable pour standardiser les règles de validation d'un dossier ; IExportable pour l'édition de l'attestation PDF/texte.
Encapsulation : Attributs privés (private), getters/setters, validation des données avant envoi en base.
Singleton : DatabaseConnection garantit une unique instance de connexion ouverte.

# 5. Fonctionnalité clé : Régularisation sans doublon
L'un des défis majeurs demandés était le suivant :
« Quand le dossier de l'étudiant est incomplet, il lui faut ajouter les documents manquants et pas faire une autre demande. »
Dans le code :
L'agent passe le dossier en statut PIECE_MANQUANTE avec un motif explicatif.
Une notification automatique est enregistrée pour l'étudiant concerné avec une pastille rouge sur la cloche.
Dès que l'étudiant ouvre son interface, une bannière d'alerte s'affiche sur ce dossier avec le bouton « Joindre le document manquant ».
La méthode dossierDAO.completerDossier(...) ajoute la pièce au dossier existant et bascule immédiatement son statut en EN_ATTENTE d'instruction, sans jamais créer une nouvelle ligne de dossier dans la table dossier.
