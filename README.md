# DentalTech

Application Java Swing pour la gestion d'un cabinet dentaire : patients, rendez-vous, dossiers medicaux, utilisateurs, caisse et statistiques.
<img width="900" height="600" alt="login" src="https://github.com/user-attachments/assets/52af7249-9a09-42c4-9fd2-a7fe5ca4fbf8" />
<img width="1614" height="1006" alt="dashboard" src="https://github.com/user-attachments/assets/4c12f0b9-dd45-45d7-8e1f-2860a2651c0e" />
<img width="1612" height="1005" alt="patients" src="https://github.com/user-attachments/assets/b680cddd-a616-481f-99b6-68b60e75d096" />


## Telechargement

Une version executable Windows (Java embarque) est disponible dans l'onglet **Releases** du depot.
Seul prerequis : un serveur MySQL demarre sur `localhost:3306`. La base `dentaldb` est creee automatiquement au premier lancement.

Pour un utilisateur ou mot de passe MySQL different, creer `C:\Users\<vous>\.dentalTech\db.properties` :

```properties
datasource.user=root
datasource.password=VOTRE_MOT_DE_PASSE
```

## Technologies

- Java 23+
- Maven
- Swing
- MySQL
- JDBC
- Lombok
- BCrypt

## Prerequis

1. Installer JDK 23 ou une version compatible entre 23 et 26.
2. Installer Maven.
3. Installer MySQL et demarrer le serveur local.
4. Verifier la configuration dans `src/main/resources/config/db.properties` (ou la surcharger via `~/.dentalTech/db.properties`).

Configuration par defaut :

```properties
datasource.driver=com.mysql.cj.jdbc.Driver
datasource.url=jdbc:mysql://localhost:3306/dentaldb
datasource.user=root
datasource.password=
```

## Lancement

Compiler et verifier le projet :

```bash
mvn test
```

Generer le fichier JAR :

```bash
mvn package
```

Lancer l'application depuis Maven :

```bash
mvn exec:java -Dexec.mainClass=ma.project.dentalTech.App
```

Ou lancer la classe principale depuis l'IDE :

```text
ma.project.dentalTech.App
```

## Base de donnees

Au demarrage, l'application utilise `src/main/resources/dataBase/setup.sql` pour initialiser la base si les tables principales n'existent pas encore.

Comptes de demonstration crees par le script :

- Admin : `admin` / `Admin@2025`
- Medecin : `dr.fatima` / `Medecin@2025`
- Secretaire : `sec.laila` / `Sec@2025`

## Structure

- `src/main/java/ma/project/dentalTech/entities` : entites metier
- `src/main/java/ma/project/dentalTech/repository` : acces aux donnees JDBC
- `src/main/java/ma/project/dentalTech/service` : logique metier
- `src/main/java/ma/project/dentalTech/mvc` : controllers, DTOs et interface Swing
- `src/main/resources` : configuration, scripts SQL et assets

## Notes

- Le projet utilise Lombok. L'annotation processor est configure dans `pom.xml`.
- Les fichiers generes dans `target/` ne doivent pas etre versionnes.
- Les informations de connexion MySQL doivent etre adaptees selon la machine de demonstration.
