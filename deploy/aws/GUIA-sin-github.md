# Desplegar en AWS sin que las máquinas descarguen de GitHub

Crea una VPC, dos EC2, 4 aplicaciones HTTPS ("Hola mundo 1" a "4") y CSLM para descubrirlas.
Plantilla: [`cslm-vpc-sin-github.yaml`](./cslm-vpc-sin-github.yaml).

**Costo:** las máquinas se cobran mientras existan (estimación: unos US$3 al día). Al terminar, bórralas.

## 1. Empaquetar y subir a S3

Desde la carpeta que contiene el repositorio (aquí se llama `cslm`):

```powershell
tar -czf cslm-aws.tar.gz --exclude "cslm/.git" --exclude "cslm/docs" --exclude ".env" --exclude "node_modules" cslm
```

En la consola de AWS: **S3** → **Create bucket** (con "Block all public access") → **Upload**
`cslm-aws.tar.gz` → **Object actions** → **Share with a presigned URL** (60 minutos).

## 2. Crear el stack

**CloudFormation** → **Create stack** → **Upload a template file** → `cslm-vpc-sin-github.yaml`.

- **MiIP:** tu IP pública seguida de `/32`.
- **CodigoUrl:** la URL prefirmada del paso 1.

Espera de 10 a 15 minutos.

## 3. Escanear

Abre la salida **CSLM** del stack e inicia sesión con el usuario de prueba. En **Descubrimiento** →
**Nuevo objetivo**: hosts `10.0.1.0/27`, puertos `8443, 8444, 8445, 8446`, modo **Automático**,
ambiente **Producción**. Guarda y pulsa **Escanear ahora**: deben salir 4 registrados.

## 4. Borrar

**CloudFormation** → elimina el stack. **S3** → vacía y borra el bucket.

## Solo para demo

CSLM queda en HTTP y con usuarios de clave conocida. No pongas `0.0.0.0/0` en MiIP.
