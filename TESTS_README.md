# 🧪 Tests SAE Labyrinthe

## 📋 Vue d'ensemble

Ce projet contient une suite de tests complète pour le projet SAE Labyrinthe, couvrant tous les aspects requis par le sujet :

- **Tests unitaires** : Classes de base (Position, Player, Maze)
- **Tests fonctionnels** : Générateur de labyrinthes et algorithmes
- **Tests d'intégration** : Système de jeu complet
- **Tests de performance** : Vitesse de génération et recherche de chemin

## 🚀 Comment exécuter les tests

### Méthode 1 : Via la ligne de commande

```bash
# Compiler les tests
javac -cp "target/classes" -d target/test-classes src/main/test/*.java

# Exécuter tous les tests
java -cp "target/classes;target/test-classes" -ea TestSuite
```

### Méthode 2 : Via votre IDE (Interface graphique)

1. **IntelliJ IDEA** :
   - Ouvrez `TestSuite.java`
   - Clic droit sur la classe → "Run TestSuite"
   - Ou utilisez le raccourci `Ctrl+Shift+F10`
   - **Interface de test** : Vous verrez les tests avec des cases à cocher ✓/✗

2. **Eclipse** :
   - Ouvrez `TestSuite.java`
   - Clic droit → "Run As" → "Java Application"
   - **Interface de test** : Utilisez la vue "JUnit" pour voir les résultats

3. **VS Code** :
   - Installez l'extension "Test Runner for Java"
   - Ouvrez `TestSuite.java`
   - Cliquez sur "Run Test" au-dessus de la classe
   - **Interface de test** : Résultats dans le panneau "Testing"

### Méthode 3 : Tests individuels

Vous pouvez aussi exécuter les tests individuellement :

```bash
# Tests unitaires seulement
java -cp "target/classes;target/test-classes" -ea UnitTests

# Tests complets
java -cp "target/classes;target/test-classes" -ea TestSuite
```

## 📊 Résultats attendus

Si tout fonctionne correctement, vous devriez voir :

```
🎉 FÉLICITATIONS ! Tous les tests sont passés !
✅ Votre projet SAE Labyrinthe est prêt pour la notation !
```

## 🏗️ Structure des tests

### 1. Tests Unitaires (`UnitTests.java`)
- **Position** : Translation, égalité, toString
- **Player** : Déplacement, validation, limites
- **Maze** : Dimensions, détection de positions, entrée/sortie

### 2. Suite de Tests Complète (`TestSuite.java`)
- **Tests unitaires** : Classes de base
- **Tests générateur** : Génération, validation, performance
- **Tests de jeu** : Timer, progression, intégration
- **Tests fonctionnels** : Scénarios complets

## ✅ Couverture des exigences SAE

Les tests couvrent tous les points du sujet :

- ✅ **Générateur paramétrable** : Taille et pourcentage de murs
- ✅ **Mode libre** : Génération aléatoire avec paramètres
- ✅ **Mode progression** : 3 étapes × 3 défis (9 niveaux)
- ✅ **Déplacement** : 4 directions avec validation
- ✅ **Objectif** : Atteindre la sortie rapidement
- ✅ **Labyrinthes rectangulaires** : Entrée et sortie sur les bords
- ✅ **Chemin garanti** : Algorithme de vérification de chemin
- ✅ **Performance** : Génération rapide et recherche efficace

## 🎯 Interface de test dans l'IDE

### IntelliJ IDEA
1. Ouvrez `TestSuite.java`
2. Cliquez sur le bouton ▶️ à côté de la classe
3. Vous verrez une interface avec :
   - Cases à cocher ✓/✗ pour chaque test
   - Temps d'exécution
   - Messages d'erreur détaillés
   - Statistiques de réussite/échec

### Eclipse
1. Ouvrez `TestSuite.java`
2. Clic droit → "Run As" → "Java Application"
3. Allez dans la vue "JUnit" pour voir :
   - Arbre des tests avec statuts
   - Détails des erreurs
   - Temps d'exécution

### VS Code
1. Installez "Test Runner for Java"
2. Ouvrez `TestSuite.java`
3. Cliquez sur "Run Test" au-dessus de la classe
4. Panneau "Testing" affiche :
   - Liste des tests avec statuts
   - Détails des erreurs
   - Boutons pour relancer les tests

## 🔧 Résolution de problèmes

### Erreur "Toolkit not initialized"
Cette erreur apparaît si JavaFX n'est pas initialisé. Les tests évitent maintenant les composants JavaFX problématiques.

### Erreur "NoClassDefFoundError: Gson"
Cette erreur apparaît si Gson n'est pas dans le classpath. Les tests évitent maintenant les dépendances externes problématiques.

### Tests qui échouent
Si des tests échouent, vérifiez :
1. Que toutes les classes sont compilées
2. Que les fichiers CSV sont présents
3. Que les méthodes testées existent dans vos classes

## 📈 Statistiques des tests

- **Total** : 18 tests
- **Unitaires** : 6 tests
- **Générateur** : 3 tests  
- **Jeu/Progression** : 5 tests
- **Performance** : 2 tests
- **Fonctionnels** : 2 tests

Tous les tests sont conçus pour être **rapides** (< 1 seconde chacun) et **fiables** (pas de dépendances externes).

## 🎨 Avantages de cette approche

- **Compatible** : Fonctionne avec tous les IDEs
- **Visuel** : Interface graphique avec cases à cocher
- **Rapide** : Exécution en quelques secondes
- **Fiable** : Pas de dépendances externes problématiques
- **Complet** : Couvre tous les aspects du sujet SAE

---

**Développé pour la SAE Parcours A - Labyrinthes**  
*IUT de Lille - Semestre 3*