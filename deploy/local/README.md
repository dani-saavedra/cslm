# Probar el descubrimiento en tu PC

Necesitas **Docker Desktop** abierto (Windows o Mac). Todos los comandos se ejecutan en una
terminal (PowerShell en Windows) **dentro de la carpeta del proyecto**, la que tiene el
`docker-compose.yml`.

## 1. Levantar CSLM (la primera vez tarda entre 5 y 15 minutos)

```bash
docker compose up -d --build
```

## 2. Levantar las 4 aplicaciones

```bash
docker compose -f deploy/local/docker-compose.yml up -d
```

Comprueba una en el navegador: https://localhost:8443 (acepta la advertencia: el certificado es
autofirmado). Debe decir "Hola mundo desde Corporate Banking".

## 3. Escanear desde CSLM

1. Abre http://localhost:8081 y entra con `admin` / `Admin123!`.
2. **Descubrimiento** → **Nuevo objetivo**:
   - Nombre: `Prueba local`
   - Modo: **Automático**
   - Hosts: `host.docker.internal`
   - Puertos: `8443, 8444, 8445, 8446`
   - Ambiente: **Producción**
3. Guarda y pulsa **Escanear ahora**.

## Resultado esperado

"4 registrados". En **Certificados**, busca `cslm.lab`:

| Certificado | Semáforo |
|---|---|
| corporate-banking.cslm.lab | Verde (200 días) |
| mobile-banking.cslm.lab | Amarillo (60 días) |
| payments.cslm.lab | Naranja (15 días) |
| treasury.cslm.lab | Rojo (3 días) |

Si escaneas otra vez: "0 registrados, 4 ya en inventario" (no duplica).

`host.docker.internal` es el nombre con el que un contenedor llega a tu PC. Por eso no sirve
poner `localhost`: para CSLM, `localhost` es su propio contenedor.

## Apagar y borrar todo

```bash
docker compose -f deploy/local/docker-compose.yml down -v
```

```bash
docker compose down -v
```

## Problemas comunes

| Mensaje | Qué hacer |
|---|---|
| `port is already allocated` (3306) | Ya tienes un MySQL encendido: detenlo en Servicios de Windows. |
| `port is already allocated` (8080, 8081) | Cierra el programa que usa ese puerto. |
| `container name "/cslm-mysql" is already in use` | Tienes un CSLM anterior: `docker rm -f cslm-mysql cslm-backend cslm-frontend cslm-mailhog` |
| `failed to connect to the docker API` | Abre Docker Desktop y espera a que diga "Engine running". |
| La página no abre | `docker compose ps` y `docker compose logs backend` |
