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
| 1 | `/give @s book`, `/give @s feather`, `/give @s compass`, puis craft sans forme : livre + plume + boussole | Un livre qui brille, nommé « Quillfarer » |
| 2 | Garde-le dans l'inventaire, attends 3 secondes, ouvre-le (clic droit) | Une ligne « first steps in the … » avec le biome où tu es |
| 3 | `/execute in minecraft:the_nether run tp @s 0 100 0`, attends 3 secondes, rouvre le livre | Une nouvelle ligne pour un biome du Nether |
| 4 | `/kill @s`, réapparais, récupère le livre tombé au sol, ouvre-le | Une ligne « died (…) at x, y, z in … » |
| 5 | Passe en survie, tombe d'une hauteur mortelle (`/tp @s ~ 200 ~`) | Une ligne de mort avec « fell from a high place » |
| 6 | `/locate structure village`, téléporte-toi dedans, attends 3 secondes | Une ligne « found … » pour la structure |
| 7 | `/advancement grant @s only minecraft:adventure/adventuring_time` | Une ligne « achieved … » dans les 3 secondes |
| 8 | `/summon minecraft:elder_guardian ~ ~ ~ {Health:1f}` puis frappe-le en survie | Une ligne « defeated … » |
| 9 | `/quillfarer export` | Un message avec le chemin du fichier, et le fichier .txt existe dans le dossier de l'instance |
| 10 | Dans `config/quillfarer.json` mets `"language": "fr_fr"`, redémarre, refais l'étape 4 | La ligne est en français |

## Test serveur (le plus important pour Modrinth)

1. Dans l'application Modrinth, crée un deuxième profil **sans mod**, Minecraft 26.4 vanilla.
2. Lance un serveur local avec le mod (le plus simple : le serveur intégré, « Ouvrir au LAN » depuis ton monde de test).
3. Connecte le profil vanilla à ce monde LAN et refais les étapes 1 à 4. Le livre doit se remplir comme en solo.

## Si quelque chose ne marche pas

Note l'étape, ce que tu attendais, ce que tu as vu, et envoie-moi le fichier `logs/latest.log` de l'instance.
Je ne pourrai pas voir le jeu : seul le texte du log me permet de trouver la cause.
