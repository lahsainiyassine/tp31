# TP 31 — Microservices Spring Boot avec RabbitMQ

[Énoncé du professeur sur MLIAEdu](https://mliaedu.toubkalit.com/student/courses/7/labs/293)

Le TP met en place deux échanges de messages JSON entre services Spring Boot. La tâche 1 vérifie la réception dans la console. La tâche 2 ajoute l’enregistrement dans la table `testdb.user`.

## Prise en main

Clonez le dépôt ou téléchargez-le depuis **Code → Download ZIP** sur GitHub. Ouvrez le dossier du projet dans IntelliJ IDEA avec un JDK 21 ou supérieur.

RabbitMQ doit être accessible sur le port AMQP `5672`. Si vous utilisez Podman et que le conteneur du TP existe déjà, démarrez-le avec `podman start tp31-rabbitmq`. Sinon, créez-le avec la commande suivante.

```bash
podman run -d --name tp31-rabbitmq -p 127.0.0.1:5672:5672 -p 127.0.0.1:15672:15672 docker.io/library/rabbitmq:3.12.9-management
```

## Tâche 1 — Producer et Consumer avec messagerie JSON

### 1.1 Créer le Producer

![Démarrage du Producer de la tâche 1 dans IntelliJ IDEA](Screenshot_20261216_095718.png)

Le projet `spring-rabbitmq-producer` expose `POST /publish` sur le port `8123`. Il ajoute un identifiant et une date au message, puis le publie en JSON.

### 1.2 Créer le Consumer

![Démarrage et connexion RabbitMQ du Consumer de la tâche 1 dans IntelliJ IDEA](Screenshot_20261216_095731.png)

Le projet `spring-rabbitmq-consumer` écoute la file `2ite_micro_message_queue` avec `@RabbitListener` et affiche le message reçu.

### 1.3 Lancer et tester la communication

Lancez `SpringRabbitmqProducerApplication` et `SpringRabbitmqConsumerApplication` avec **Run** dans IntelliJ. Dans Postman, envoyez un objet JSON contenant le champ `message` à `http://localhost:8123/publish`.

![Requête POST /publish et réponse dans Postman](Screenshot_20261216_101645.png)

La réponse HTTP 200 contient `Message Published`. Elle confirme que le Producer a traité la requête.

![Exchange et binding de la tâche 1 dans RabbitMQ Management](Screenshot_20261216_101741.png)

Dans [RabbitMQ Management](http://localhost:15672), l’exchange `2ite_micro_message_exchange` est de type `topic`. Son binding vers la file utilise la clé `message_routingKey`.

![Message reçu dans la console du Consumer de la tâche 1](Screenshot_20261216_101756.png)

Le Consumer affiche le contenu, l’identifiant et la date du `CustomMessage`, ce qui confirme la réception.

## Tâche 2 — Producer, RabbitMQ, Consumer et persistance

La base utilisée pour cette tâche est l’instance MariaDB locale sur le port `3306`. La base `testdb` doit exister avant le démarrage. Hibernate crée la table `user`.

### 2.1 Créer le Producer

![Projet Producer et contrôleur REST dans IntelliJ IDEA](captures/tache-2/01-intellij-producer.png)

Le projet `microservices-messaging-producer` reçoit `userId` et `userName` sur `POST /api/produce` au port `8081`. Il publie l’utilisateur en JSON dans l’exchange `user.exchange`.

### 2.2 Créer le Consumer

![Projet Consumer et écouteur RabbitMQ dans IntelliJ IDEA](captures/tache-2/02-intellij-consumer.png)

Le projet `microservices-messaging-consumer` lit `user.queue` avec `@RabbitListener` et enregistre chaque utilisateur dans `testdb.user` via Spring Data JPA.

### 2.3 Lancer et tester la communication

Dans IntelliJ, démarrez **TP31 Task 2 Producer** et **TP31 Task 2 Consumer** avec **Run**. Pour le Consumer, configurez `MARIADB_USER` et `MARIADB_PASSWORD` avec les identifiants de votre instance locale. Si votre instance utilise un autre port, définissez aussi `MARIADB_PORT`.

![Requête POST /api/produce et réponse HTTP 200 dans Postman](captures/tache-2/05-postman.png)

Postman envoie le JSON à `http://localhost:8081/api/produce`. La réponse HTTP 200 confirme l’envoi de l’utilisateur `101`.

![Console du Producer démarré dans IntelliJ IDEA](captures/tache-2/03-intellij-producer-logs.png)

La console confirme le démarrage sur le port `8081` et affiche les trois événements `User sent` pour les utilisateurs `101`, `102` et `103`.

![Exchange direct user.exchange dans RabbitMQ Management](captures/tache-2/06-rabbitmq-exchange.png)

L’exchange durable de type `direct` route les messages vers `user.queue` avec la clé `user.routingkey`.

![File user.queue dans RabbitMQ Management](captures/tache-2/08-rabbitmq-queue.png)

Après le test, la file affiche un Consumer connecté et aucun message en attente.

![Console du Consumer démarré dans IntelliJ IDEA](captures/tache-2/04-intellij-consumer-logs.png)

Les trois événements `Persisted user` associent les utilisateurs reçus aux identifiants `4`, `5` et `6` générés en base.

![Onglet Structure de la table user dans phpMyAdmin](captures/tache-2/07-phpmyadmin-structure.png)

Dans [phpMyAdmin](http://127.0.0.1/phpMyAdmin/), l’onglet **Structure** montre les colonnes `id`, `user_id` et `user_name`. La colonne `id` est la clé primaire auto-incrémentée.

![Onglet Browse de la table user dans phpMyAdmin](captures/tache-2/09-phpmyadmin-browse.png)

L’onglet **Browse** confirme que `oussama`, `salma` et `Amine É` ont été enregistrés pour les utilisateurs `101`, `102` et `103`. Les trois premières lignes proviennent du premier essai.
