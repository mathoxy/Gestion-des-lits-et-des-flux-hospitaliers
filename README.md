# Projet: Gestion des Lits et des Flux Hospitaliers

Cette base fournit une architecture microservices Spring Boot pour couvrir les livrables du sujet :

- modele de donnees lit/patient/service avec cycle de vie
- API REST documentees via OpenAPI / Swagger
- orchestration locale avec Docker Compose
- base PostgreSQL reelle pour les services metiers principaux
- rapport de modelisation des flux, conflits d'affectation et indicateurs
- logique metier persistante pour demonstration des cas d'usage
- orchestration REST entre services pour l'affectation, le transfert et la sortie
- notifications operationnelles persistantes et tableau de bord agrege

## Services

- `bed-management-service` : etat des lits, affectation, liberation, nettoyage
- `patient-flow-service` : admission, affectation de lit, transfert, planification et finalisation de sortie
- `capacity-prediction-service` : estimation simple du taux d'occupation
- `notification-ops-service` : alertes persistantes de nettoyage, transport et coordination
- `dashboard-service` : synthese operationnelle et KPI calcules a partir des autres services

## Interface Web

Une interface web professionnelle est disponible sur :

- [Command Center UI](http://localhost:8085/)

Elle permet de :

- suivre les KPI de capacite et les alertes en temps reel
- visualiser les lits, les patients et le backlog operationnel
- creer une admission
- affecter un lit
- transferer un patient
- planifier puis finaliser une sortie
- creer et resoudre des alertes operationnelles

## Exemples d'API

### Reserver un lit

```http
PATCH /api/beds/BED-001/assign
Content-Type: application/json

{
  "patientId": "PAT-303",
  "wardCode": "URG",
  "bedType": "STANDARD"
}
```

### Transferer un patient

```http
PATCH /api/patient-flows/PAT-101/transfer
Content-Type: application/json

{
  "targetWard": "CHIR",
  "targetBedId": "BED-007",
  "bedType": "STANDARD"
}
```

### Admettre un patient

```http
POST /api/patient-flows
Content-Type: application/json

{
  "patientId": "PAT-404",
  "hospitalNumber": "HN-404",
  "fullName": "Sara Example",
  "priority": "MEDIUM",
  "origin": "EMERGENCY",
  "currentWard": "URG"
}
```

### Prevoir l'occupation

```http
GET /api/capacity/forecast?totalBeds=120&occupiedBeds=95&plannedAdmissions=18&plannedDischarges=9
```

## Lancement

### Option 1 - Docker Compose

```bash
docker compose up --build
```

Cette commande demarre :

- PostgreSQL 16 sur `localhost:5432`
- les schemas `bed_management`, `patient_flow` et `notification_ops`
- les donnees initiales de demonstration pour les lits et les patients
- des alertes operationnelles de demonstration

### Option 2 - Maven

Compiler chaque service :

```bash
mvn clean package
```

Puis lancer les jars ou utiliser `mvn spring-boot:run` dans le module voulu.

## Documentation OpenAPI

Une fois les services demarrer :

- [Bed Management](http://localhost:8081/swagger-ui/index.html)
- [Patient Flow](http://localhost:8082/swagger-ui/index.html)
- [Capacity Prediction](http://localhost:8083/swagger-ui/index.html)
- [Notification Ops](http://localhost:8084/swagger-ui/index.html)
- [Dashboard](http://localhost:8085/swagger-ui/index.html)
