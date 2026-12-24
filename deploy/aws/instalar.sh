#!/usr/bin/env bash
# Prepara una maquina Ubuntu de la demo. Se puede volver a ejecutar sin problema.
#   sudo ./instalar.sh cslm   -> maquina 1: CSLM + Corporate Banking y Mobile Banking
#   sudo ./instalar.sh apps   -> maquina 2: Payments y Treasury
set -euo pipefail

ROL="${1:-}"
case "$ROL" in
  cslm) APPS=(corporate-banking mobile-banking) ;;
  apps) APPS=(payments treasury) ;;
  *) echo "Uso: $0 cslm|apps" >&2; exit 1 ;;
esac

DIR="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$DIR/../.." && pwd)"
IP_PRIVADA="${BIND_IP:-$(hostname -I | awk '{print $1}')}"

if ! docker compose version >/dev/null 2>&1; then
  apt-get update -y
  DEBIAN_FRONTEND=noninteractive apt-get install -y docker.io docker-compose-v2 docker-buildx openssl
fi

# Dias de vigencia: uno por color del semaforo (verde, amarillo, naranja, rojo).
dias_de() {
  case "$1" in
    corporate-banking) echo 200 ;;
    mobile-banking)    echo 60 ;;
    payments)          echo 15 ;;
    treasury)          echo 3 ;;
  esac
}

for app in "${APPS[@]}"; do
  certs="$DIR/apps/certs/$app"
  if [ ! -f "$certs/tls.crt" ]; then
    mkdir -p "$certs"
    openssl req -x509 -newkey rsa:2048 -nodes -days "$(dias_de "$app")" \
      -keyout "$certs/tls.key" -out "$certs/tls.crt" \
      -subj "/O=CSLM Demo/CN=$app.cslm.lab" \
      -addext "subjectAltName=DNS:$app.cslm.lab,IP:$IP_PRIVADA" 2>/dev/null
    chmod 600 "$certs/tls.key"
    echo "Certificado autofirmado creado para $app"
  fi
done

docker compose -f "$DIR/apps/docker-compose.yml" up -d "${APPS[@]}"

if [ "$ROL" = cslm ]; then
  if [ ! -f "$RAIZ/.env" ]; then
    cp "$RAIZ/.env.example" "$RAIZ/.env"
    # Claves propias de esta instalacion (en hexadecimal para no romper el sed).
    sed -i \
      -e "s/^JWT_SECRET=.*/JWT_SECRET=$(openssl rand -hex 32)/" \
      -e "s/^DB_PASSWORD=.*/DB_PASSWORD=$(openssl rand -hex 16)/" \
      -e "s/^MYSQL_ROOT_PASSWORD=.*/MYSQL_ROOT_PASSWORD=$(openssl rand -hex 16)/" \
      "$RAIZ/.env"
    chmod 600 "$RAIZ/.env"
  fi
  (cd "$RAIZ" && docker compose up -d --build)
fi

echo "Listo: ${APPS[*]} en $IP_PRIVADA"
