# Prueba Tecnica - Microservicios

Proyecto con 2 microservicios en Java 17 + Spring Boot 3.4.3.

## Arquitectura

- **ms-clientes** (puerto 8081): manejo de clientes, hereda de Persona. Endpoint `/clientes`
- **ms-cuentas** (puerto 8082): cuentas, movimientos y reportes. Endpoints `/cuentas`, `/movimientos`, `/reportes`
- **PostgreSQL 15**: dos bases de datos (db_clientes, db_cuentas)
- **RabbitMQ**: comunicacion asincrona entre los microservicios

Comunicacion entre servicios:
- REST (sincrona): ms-cuentas consulta datos de cliente para los reportes
- RabbitMQ (asincrona): al eliminar un cliente se publican eventos para desactivar sus cuentas

## Requisitos previos

- Docker y Docker Compose instalados
- Puertos libres: 5432, 5672, 8081, 8082, 15672

## Despliegue

1. Clonar el repositorio y ubicarse en la carpeta del proyecto:

```bash
cd devsu
```

2. Levantar todos los servicios:

```bash
docker-compose up --build
```

La primera vez tarda unos minutos porque descarga las imagenes y compila los microservicios. El archivo `BaseDatos.sql` se ejecuta automaticamente al iniciar PostgreSQL, creando las bases de datos, tablas y datos de prueba.

3. Verificar que todo este corriendo:

- ms-clientes: http://localhost:8081/clientes
- ms-cuentas: http://localhost:8082/cuentas
- RabbitMQ admin: http://localhost:15672 (usuario: guest / password: guest)

4. Para detener los servicios:

```bash
docker-compose down
```

Si se quiere limpiar los volumenes (borra datos de la BD):

```bash
docker-compose down -v
```

## Endpoints

### Clientes (8081)

- `GET /clientes` - listar todos
- `GET /clientes/{id}` - por id
- `POST /clientes` - crear
- `PUT /clientes/{id}` - actualizar completo
- `PATCH /clientes/{id}` - actualizar parcial
- `DELETE /clientes/{id}` - eliminar

### Cuentas (8082)

- `GET /cuentas` - listar
- `GET /cuentas/{id}` - por id
- `POST /cuentas` - crear
- `PUT /cuentas/{id}` - actualizar

### Movimientos (8082)

- `GET /movimientos?cuentaId={id}` - listar por cuenta
- `POST /movimientos` - registrar
- `PUT /movimientos/{id}` - actualizar

### Reportes (8082)

- `GET /reportes?cliente={id}&fecha={dd/MM/yyyy-dd/MM/yyyy}` - estado de cuenta

Ejemplo: `/reportes?cliente=2&fecha=01/01/2022-31/12/2026`

## Tests

```bash
# unitarios
cd ms-clientes && ../mvnw test

# integracion
cd ms-cuentas && ../mvnw test
```

## Postman

Importar `Devsu_Microservicios.postman_collection.json`, tiene todos los endpoints con los datos del requerimiento.

## Stack

Java 17, Spring Boot 3.4.3, Spring Data JPA, Spring AMQP, PostgreSQL 15, Docker, Lombok, JUnit 5, Mockito
