# Demo en AWS: 2 EC2, 4 aplicaciones HTTPS y CSLM descubriéndolas

```
VPC 10.0.0.0/16  ·  subred 10.0.1.0/24
┌──────────────────────────────────┐        ┌──────────────────────────────┐
│ cslm-servidor  10.0.1.10         │        │ cslm-apps  10.0.1.20         │
│ t3.medium                        │ escanea│ t3.micro                     │
│  CSLM :8081 (+ MySQL, MailHog)   │───────▶│  Payments          :8445     │
│  Corporate Banking :8443         │        │  Treasury          :8446     │
│  Mobile Banking    :8444         │        │                              │
└──────────────────────────────────┘        └──────────────────────────────┘
```

Cada aplicación es un "hola mundo" con su propio certificado autofirmado. Los vencimientos son
distintos para que se vean los colores del semáforo:

| Aplicación | Puerto | Certificado vence en | Semáforo |
|---|---|---|---|
| Corporate Banking | 8443 | 200 días | Verde |
| Mobile Banking | 8444 | 60 días | Amarillo |
| Payments | 8445 | 15 días | Naranja |
| Treasury | 8446 | 3 días | Rojo (a los 3 días queda vencido) |

## Desplegar

> Si las máquinas no pueden descargar este código de GitHub, usa [GUIA-sin-github.md](./GUIA-sin-github.md).

1. Averigua tu IP pública (busca "cuál es mi ip" en el navegador).
2. En la consola de AWS → **CloudFormation** → **Create stack** → **With new resources** →
   **Upload a template file** → sube [`cslm-vpc.yaml`](./cslm-vpc.yaml).
3. Nombre del stack: `cslm-demo`. En **MiIP** escribe tu IP con `/32` (ej. `190.10.20.30/32`).
   Lo demás se deja como está. `ParDeClaves` solo si quieres entrar por SSH (usuario `ubuntu`).
4. Crear y esperar unos 10 minutos (el stack aparece listo antes; las máquinas siguen instalando).
5. En la pestaña **Outputs** está la URL de CSLM. Usuario `admin`, clave `Admin123!`.

La plantilla descarga el código de la rama indicada en el parámetro **Rama**. Si la rama se une a
`master`, cambia ese valor.

## Escanear

En CSLM → **Descubrimiento** → **Nuevo objetivo**:

- Hosts: `10.0.1.0/27` (cubre las dos máquinas sin tener que saber sus IPs)
- Puertos: `8443, 8444, 8445, 8446`
- Modo: **Automático**, ambiente **Producción**

Pulsa **Escanear ahora**: deben quedar 4 certificados registrados. Si vuelves a escanear, salen como
"ya en inventario" (no se duplican). En modo **Revisión** quedan en la bandeja y, al aprobarlos,
puedes asignar a cada uno su aplicación.

## Si algo falla

- **La página no abre:** espera unos minutos más. Si tu IP cambió, actualiza el stack con la nueva.
- **Ver qué hizo la instalación:** en la máquina, `sudo tail -100 /var/log/cloud-init-output.log`
  (o en la consola de EC2 → Actions → Monitor and troubleshoot → Get system log).
- **Repetir la instalación:** `sudo bash /opt/cslm/deploy/aws/instalar.sh cslm` (o `apps`).

## Costo y limpieza

Las máquinas se cobran mientras existan (orden de magnitud: unos US$1,5–2 al día en `us-east-1`;
revisa los precios de tu región). Al terminar: CloudFormation → `cslm-demo` → **Delete**.

## Solo para demo

CSLM queda en HTTP y con usuarios de ejemplo de clave conocida; por eso el firewall solo deja entrar
desde tu IP. No pongas `0.0.0.0/0` ni cargues datos reales. Ver "Seguridad en producción" en el
[README principal](../../README.md).
