# Modelo entidad-relación (3FN)

```mermaid
erDiagram
  CLIENTE ||--o{ VEHICULO : posee
  VEHICULO ||--o{ ORDEN : tiene
  MECANICO ||--o{ ORDEN : atiende
  ORDEN ||--o{ SERVICIO : incluye
  CLIENTE { string rut PK
    string nombre }
  VEHICULO { string patente PK
    string tipo
    string marca
    string rut FK }
  MECANICO { int id PK
    string nombre }
  ORDEN { int id PK
    string patente FK
    int mecanico_id FK
    number cerrada }
  SERVICIO { int id PK
    int orden_id FK
    string nombre
    int precio }
```
