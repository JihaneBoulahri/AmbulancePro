# Base de données AmbulancePro (MySQL / MariaDB)

| Fichier | Rôle |
|---|---|
| `01_creer_base.sql` | Crée la base `ambulancepro` et l'utilisateur `ambulancepro` (à lancer une fois, en root) |
| `../src/main/resources/db/schema.sql` | Crée les 28 tables, une par classe du diagramme, avec clés étrangères et contraintes. Exécuté automatiquement à chaque démarrage (`IF NOT EXISTS`) |

Repartir d'une base vide :

```bash
sudo mariadb -e "DROP DATABASE ambulancepro; CREATE DATABASE ambulancepro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

Consulter les données :

```bash
mariadb -u ambulancepro -p ambulancepro
```
