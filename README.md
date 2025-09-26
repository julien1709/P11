# 🚑 Emergency Real-Time System – Proof of Concept

Preuve de concept du **système d’intervention d’urgence en temps réel** développé par le consortium **MedHead**.  
Cette application backend en **Java Spring Boot** expose une API RESTful permettant de suggérer l’hôpital le plus proche ayant la spécialité et un lit disponible.

---

## 📂 Contenu
- **Backend (Java 21, Spring Boot 3)**  
  API RESTful pour traiter les demandes d’urgence.
- **Tests**
    - Unitaires et d’intégration (JUnit 5).
    - Tests de charge avec **k6**.
- **Documentation**
    - [`HELP.md`](./HELP.md) → instructions détaillées.

---

## 🚀 Démarrage rapide

### 1. Prérequis
- Java 21+
- Maven 3.9+
- (optionnel) [k6](https://k6.io/) pour les tests de charge

### 2. Lancer l’API
```bash
mvn clean spring-boot:run

### 3. Lancer les tests unitaires et d’intégration
```bash
mvn test
```


### 3. Lancer les tests de charges avec K6 
```bash
k6 run k6/load_test.js
```
