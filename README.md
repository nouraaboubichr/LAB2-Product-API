# LAB 2 – API REST de gestion des produits (Spring Boot)

Projet Maven / Java 21 / Spring Boot 3.5.0. Aucune base de données :
les produits sont stockés dans une collection en mémoire ; ils disparaissent au redémarrage.

## 1. Démarrage

Dans IntelliJ IDEA, ouvrir le dossier du projet (celui qui contient `pom.xml`).
Sélectionner le JDK 21 et attendre la synchronisation Maven.
Lancer la classe `ProductApiApplication`.

Ou, depuis le terminal dans ce dossier :

```bash
mvn clean test
mvn spring-boot:run
```

Le serveur écoute sur http://localhost:8080.

## 2. Architecture en couches

```text
src/main/java/com/example/productapi/
  ProductApiApplication.java
  controller/ProductController.java
  service/ProductService.java
  repository/ProductRepository.java
  model/Product.java
  dto/ProductRequest.java
  dto/ProductResponse.java
  exception/ResourceNotFoundException.java
  exception/GlobalExceptionHandler.java
```

Le Controller reçoit les requêtes, le Service applique les règles métier,
le Repository enregistre les produits en mémoire. Les DTO contrôlent
les données d'entrée et de sortie. Le GlobalExceptionHandler traduit
les exceptions en réponses HTTP JSON.

## 3. Endpoints

| Méthode | URL | Succès |
| --- | --- | --- |
| POST | /api/products | 201 Created |
| GET | /api/products | 200 OK |
| GET | /api/products/{id} | 200 OK |
| PUT | /api/products/{id} | 200 OK |
| DELETE | /api/products/{id} | 204 No Content |

### Création (POST)
```json
{
  "name": "Ordinateur Portable",
  "description": "Laptop 15 pouces",
  "price": 1200.50,
  "quantity": 10
}
```

### Modification (PUT)
```json
{
  "name": "Ordinateur Portable Pro",
  "description": "Laptop 15 pouces amélioré",
  "price": 1300.00,
  "quantity": 8
}
```

### Erreurs
- 400 Bad Request : nom manquant, prix non positif, quantité négative ou JSON malformé.
- 404 Not Found : produit inexistant.

## 4. Tests Postman
1. Démarrer le serveur Spring Boot.
2. Dans Postman, importer les deux fichiers JSON du dossier `postman`.
3. Sélectionner l'environnement **Local Product API**.
4. Envoyer les requêtes du dossier CRUD dans l'ordre. La requête de création stocke
   automatiquement l'identifiant dans la variable `productId`.
5. Exécuter le dossier Erreurs et validation pour vérifier les statuts 400 et 404.

## 5. Tests automatisés
Les tests d'intégration utilisent Spring Boot Test et MockMvc : CRUD, validation,
ressource inexistante, JSON malformé. Exécuter `mvn test`.

## 6. Remarques
- Pas de JPA, de MySQL ni de H2 dans ce LAB 2.
- ConcurrentHashMap et AtomicLong sont utilisés pour le stockage et les identifiants.
- Un PUT remplace les données du produit existant.
- Si le port 8080 est déjà occupé, changer `server.port` dans
  `application.properties` et adapter `baseUrl` dans Postman.
