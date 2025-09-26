# 🚑 Emergency Real-Time System – Backend & Load Tests

Ce document explique comment lancer le **backend Spring Boot** et comment effectuer des **tests de charge avec k6** pour valider la performance de la PoC.

---

## ⚙️ Prérequis
- **Java 21** (SDK installé et configuré dans `$JAVA_HOME`).
- **Maven 3.9+**.
- **k6** (outil de test de charge moderne, écrit en Go).

Installation rapide de k6 :
```bash
# Linux (Debian/Ubuntu)
sudo apt install k6

# macOS
brew install k6

# Windows (Chocolatey)
choco install k6
