# Procédure de test sur Mac (macOS 13)

À faire pour la 26.4 d'abord, puis refaire un test rapide (étapes 1 à 4) pour 26.3, 26.2 et 26.1.2.

## Installation (une seule fois)

1. Installe l'application **Modrinth App** (modrinth.com/app). Elle gère Fabric, Fabric API et Java toute seule.
2. Crée une instance : Minecraft **26.4**, loader **Fabric**.
3. Dans l'instance, ajoute **Fabric API** (bouton « Ajouter du contenu »).
4. Télécharge le jar `quillfarer-26.4` depuis GitHub (onglet Actions, ou Releases quand il existe), dézippe-le, puis glisse le .jar dans le dossier des mods de l'instance (« Ouvrir le dossier » dans l'application).
5. Lance l'instance. Si le jeu plante au démarrage, essaie dans les options vidéo de passer l'API graphique sur OpenGL si le choix existe, et dis-moi le message d'erreur.

## Tests en jeu (monde créatif, triche activée)

| # | Ce que tu fais | Ce que tu dois voir |
|---|----------------|---------------------|
| 1 | `/give @s book`, `/give @s feather`, `/give @s compass`, puis craft sans forme : livre + plume + boussole | Un carnet **vert** avec une étoile dorée et un ruban rouge, nommé « Carnet Quillfarer » (« Quillfarer Logbook » en anglais), sans halo violet |
| 2 | Garde-le dans l'inventaire, attends 3 secondes, ouvre-le (clic droit) | L'écran **parchemin** s'ouvre (pas le livre vanilla) avec une ligne « first steps in the … » et une petite icône à gauche |
| 3 | `/execute in minecraft:the_nether run tp @s 0 100 0`, attends 3 secondes, rouvre le livre | Une nouvelle ligne pour un biome du Nether |
| 4 | `/kill @s`, réapparais, récupère le livre tombé au sol, ouvre-le | Une ligne « died (…) at x, y, z in … » |
| 5 | Passe en survie, tombe d'une hauteur mortelle (`/tp @s ~ 200 ~`) | Une ligne de mort avec « fell from a high place » |
| 6 | `/locate structure village`, téléporte-toi dedans, attends 3 secondes | Une ligne « found … » pour la structure |
| 7 | `/advancement grant @s only minecraft:adventure/adventuring_time` | Une ligne « achieved … » dans les 3 secondes |
| 8 | `/summon minecraft:elder_guardian ~ ~ ~ {Health:1f}` puis frappe-le en survie | Une ligne « defeated … » |
| 9 | `/quillfarer export` | Un message avec le chemin du fichier, et le fichier .txt existe dans le dossier de l'instance |
| 10 | Dans `config/quillfarer.json` mets `"language": "fr_fr"`, redémarre, refais l'étape 4 | La ligne est en français |

## Tests de l'interface (à faire après l'étape 4, avec 3 ou 4 lignes dans le livre)

| # | Ce que tu fais | Ce que tu dois voir |
|---|----------------|---------------------|
| U1 | Ouvre le carnet | Livre ouvert au centre, ruban rouge en haut au milieu, onglets colorés qui dépassent à droite, textes bien à l'intérieur des pages, rien qui déborde sur la reliure |
| U2 | Clique sur l'onglet vert (biomes), puis sur l'onglet doré (tout) | Le titre de droite change (« Biomes (n) » puis « All entries (n) / Toutes les entrées »), la liste est filtrée |
| U3 | Survole un onglet | Il sort un peu plus du livre |
| U4 | Avec beaucoup de lignes : flèches en bas, molette, touches ← → ou A / D | Les pages tournent avec un bruit de page, les flèches n'apparaissent que si elles servent |
| U5 | Touche Échap | L'écran se ferme |
| U6 | Change la langue du jeu en français | Les titres et le nom des onglets sont en français |
| U7 | Change l'échelle de l'interface (Options > Vidéo) de 2 à 4 | Le livre reste centré. À 4 sur une petite fenêtre il peut dépasser : note la taille de ta fenêtre |
| U8 | Prends un vrai livre signé vanilla (ou un livre écrit) et ouvre-le | Il s'ouvre avec l'écran vanilla, pas celui du carnet |

## Si les textures des mobs sont bizarres

Le mod ne contient aucun modèle, texture ou code de rendu de mob (tu peux le vérifier dans le dépôt : `src/main/resources/assets/quillfarer` ne contient que la langue, le carnet et l'interface). Pour trouver la vraie cause :

1. Crée une instance **Minecraft 26.4 vanilla**, sans Fabric ni mod, et regarde si le problème existe déjà (c'est très probablement le cas si c'est un souci de carte graphique ou de la 26.4 sur macOS 13).
2. Si le problème n'existe pas en vanilla, ajoute **Fabric + Fabric API seuls**. Puis ajoute Quillfarer.
3. Teste aussi sans pack de ressources, et avec une autre API graphique si les options vidéo en proposent une.
4. Envoie-moi une capture et le fichier `logs/latest.log` (les lignes avec « shader », « texture », « Failed » m'intéressent).

## Test serveur (le plus important pour Modrinth)

1. Dans l'application Modrinth, crée un deuxième profil **avec** Fabric, Fabric API et le mod, Minecraft 26.4.
2. Lance un serveur local avec le mod (le plus simple : le serveur intégré, « Ouvrir au LAN » depuis ton monde de test).
3. Connecte le deuxième profil à ce monde LAN et refais les étapes 1 à 4 et U1 à U4. Le carnet doit se remplir et s'afficher comme en solo.
4. Pour un vrai serveur dédié : mets le jar et Fabric API dans le dossier `mods` du serveur, démarre-le, et connecte-toi avec le client qui a le mod.
5. À titre d'information, un client **sans** le mod ne verra pas la texture et l'item peut apparaître comme un bloc violet et noir : c'est attendu, voir README.

## Si quelque chose ne marche pas

Note l'étape, ce que tu attendais, ce que tu as vu, et envoie-moi le fichier `logs/latest.log` de l'instance.
Je ne pourrai pas voir le jeu : seul le texte du log me permet de trouver la cause.
