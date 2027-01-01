#!/usr/bin/env bash
# Installs or updates the Jinadasa Hotel POS on an Ubuntu server.
# Usage: sudo bash setup.sh [your-domain.com]
# Other websites on the server are left alone. If there is a conflict, it stops before changing anything.
# Without a domain, it uses <public-ip>.sslip.io, a free name that points to this server.
set -euo pipefail

APP=/opt/jinadasa-pos
BACKUPS=/var/backups/jinadasa-pos
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SETTINGS=$APP/local.properties
DB=jinadasa_pos

say() { printf '\n== %s\n' "$*"; }
stop() { printf '\nSTOPPED: %s\n' "$*" >&2; exit 1; }

[ "$(id -u)" = 0 ] || stop "Run it with sudo: sudo bash setup.sh"
. /etc/os-release
[ "${ID:-}" = ubuntu ] || stop "This script is for Ubuntu. This server runs ${PRETTY_NAME:-another system}."
[ -f "$HERE/jinadasa-pos.war" ] || stop "jinadasa-pos.war must be in $HERE"

# Keep the same address on an update, unless another one is given.
DOMAIN="${1:-$(cat $APP/domain 2>/dev/null || true)}"
if [ -z "$DOMAIN" ]; then
    IP="$(curl -fsS -m 10 https://checkip.amazonaws.com)" || stop "The server has no internet connection."
    DOMAIN="${IP//./-}.sslip.io"
fi
[[ "$DOMAIN" =~ ^[A-Za-z0-9.-]+$ ]] || stop "The domain is not correct: $DOMAIN"

FIRST=no
[ -f "$SETTINGS" ] || FIRST=yes

# Names the program that uses a port, or prints nothing.
user_of() { ss -Hltnp "sport = :$1" | grep -o '(("[^"]*' | head -1 | cut -c4- || true; }
for port in 80 443; do
    program="$(user_of $port)"
    [ -z "$program" ] || [ "$program" = nginx ] || stop "Port $port is already used by $program. Nothing was changed."
done
if [ $FIRST = yes ]; then
    program="$(user_of 8080)"
    [ -z "$program" ] || stop "Port 8080 is already used by $program. Nothing was changed."
    if dpkg -l 'mariadb-server*' 2>/dev/null | grep -q '^ii'; then stop "This server has MariaDB, and the POS needs MySQL 8. Nothing was changed."; fi
    if command -v mysqld >/dev/null && ! mysql -e 'SELECT 1' >/dev/null 2>&1; then
        stop "MySQL is already installed, but this script cannot sign in as its administrator. Nothing was changed."
    fi
    [ "$(df --output=avail -k / | tail -1)" -gt 3000000 ] || stop "The server needs at least 3 GB of free disk space. Nothing was changed."
fi
if command -v nginx >/dev/null; then
    nginx -t 2>/dev/null || stop "nginx has a problem that was there before. See it with: sudo nginx -t. Nothing was changed."
fi

if [ $FIRST = yes ]; then
    while true; do
        read -rsp "Choose the owner's password (8 to 64 letters, numbers or . _ - ! @ # %): " OWNER_PASSWORD; echo
        read -rsp "Type it again: " AGAIN; echo
        if [ "$OWNER_PASSWORD" != "$AGAIN" ]; then echo "They are different. Try again."
        elif [[ ! "$OWNER_PASSWORD" =~ ^[A-Za-z0-9._!@#%-]{8,64}$ ]]; then echo "That password cannot be used. Try again."
        else break; fi
    done
fi

say "Installing Java, MySQL and nginx (a few minutes)"
# A small server needs extra memory on disk, or MySQL and Java can be stopped.
if [ "$(awk '/MemTotal/ {print $2}' /proc/meminfo)" -lt 3000000 ] && [ -z "$(swapon --noheadings)" ] && [ ! -e /swapfile ] \
    && [ "$(df --output=avail -k / | tail -1)" -gt 6000000 ]; then
    fallocate -l 2G /swapfile && chmod 600 /swapfile && mkswap /swapfile >/dev/null && swapon /swapfile
    echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi
export DEBIAN_FRONTEND=noninteractive
apt-get update -qq
apt-get install -y -qq openjdk-17-jre-headless mysql-server nginx certbot curl openssl >/dev/null
systemctl enable --now mysql nginx >/dev/null 2>&1

say "Preparing the database and settings"
id jinadasa-pos >/dev/null 2>&1 || useradd --system --home-dir $APP --shell /usr/sbin/nologin jinadasa-pos
mkdir -p $APP/logs $BACKUPS
chown jinadasa-pos:jinadasa-pos $APP/logs
chmod 700 $BACKUPS
echo "$DOMAIN" > $APP/domain
if [ $FIRST = yes ]; then
    DB_PASSWORD="$(openssl rand -hex 24)"
    mysql <<SQL
CREATE DATABASE IF NOT EXISTS $DB CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS '$DB'@'localhost';
ALTER USER '$DB'@'localhost' IDENTIFIED BY '$DB_PASSWORD';
GRANT ALL PRIVILEGES ON $DB.* TO '$DB'@'localhost';
SQL
    (umask 027; cat > $SETTINGS.new <<CONF
DB_URL=jdbc:mysql://localhost:3306/$DB
DB_USERNAME=$DB
DB_PASSWORD=$DB_PASSWORD
JWT_SECRET=$(openssl rand -hex 32)
APP_CORS_ALLOWED_ORIGINS=
OWNER_USERNAME=owner
OWNER_PASSWORD=$OWNER_PASSWORD
CONF
    )
    chown root:jinadasa-pos $SETTINGS.new
    mv $SETTINGS.new $SETTINGS
fi

# Saves the database every night and keeps 30 days.
cat > $APP/backup.sh <<BACKUP
#!/usr/bin/env bash
set -euo pipefail
umask 077
file="$BACKUPS/$DB-\$(date +%Y-%m-%d-%H%M%S).sql.gz"
mysqldump --single-transaction --no-tablespaces --set-gtid-purged=OFF --default-character-set=utf8mb4 $DB | gzip > "\$file.partial"
mv "\$file.partial" "\$file"
find $BACKUPS -name '$DB-*.sql.gz' -mtime +30 -delete
echo "Saved \$file"
BACKUP
chmod 700 $APP/backup.sh
# 20:00 UTC is 1.30 AM in Sri Lanka, after closing time.
cat > /etc/systemd/system/jinadasa-pos-backup.service <<UNIT
[Unit]
Description=Jinadasa POS backup
[Service]
Type=oneshot
ExecStart=$APP/backup.sh
UNIT
cat > /etc/systemd/system/jinadasa-pos-backup.timer <<'UNIT'
[Unit]
Description=Jinadasa POS backup every night
[Timer]
OnCalendar=*-*-* 20:00:00 UTC
Persistent=true
[Install]
WantedBy=timers.target
UNIT

say "Starting the POS"
if [ $FIRST = no ]; then $APP/backup.sh; fi
cat > /etc/systemd/system/jinadasa-pos.service <<UNIT
[Unit]
Description=Jinadasa Hotel POS
After=network.target mysql.service
Wants=mysql.service
[Service]
User=jinadasa-pos
WorkingDirectory=$APP
ExecStart=/usr/bin/java -Xmx384m -Duser.timezone=Asia/Colombo -jar $APP/jinadasa-pos.war --logging.file.name=logs/pos.log
SuccessExitStatus=143
Restart=always
RestartSec=10
NoNewPrivileges=true
ProtectHome=true
PrivateTmp=true
[Install]
WantedBy=multi-user.target
UNIT
install -m 644 "$HERE/jinadasa-pos.war" $APP/jinadasa-pos.war.new
mv $APP/jinadasa-pos.war.new $APP/jinadasa-pos.war
systemctl daemon-reload
systemctl enable --now jinadasa-pos-backup.timer >/dev/null 2>&1
systemctl enable jinadasa-pos >/dev/null 2>&1
systemctl restart jinadasa-pos
for i in $(seq 90); do
    curl -fsS -o /dev/null -m 2 http://127.0.0.1:8080/ 2>/dev/null && break
    [ "$i" = 90 ] && stop "The POS did not start. See the reason with: sudo tail -50 $APP/logs/pos.log"
    sleep 2
done
# The password is only needed to create the first owner.
sed -i 's/^OWNER_PASSWORD=.*/OWNER_PASSWORD=/' $SETTINGS

used="$(mysql -N $DB -e 'SELECT (SELECT COUNT(*) FROM items) + (SELECT COUNT(*) FROM ingredients) + (SELECT COUNT(*) FROM categories) + (SELECT COUNT(*) FROM extras)')"
if [ -f "$HERE/menu.sql" ] && [ "$used" = 0 ]; then
    say "Loading your menu"
    mysql --default-character-set=utf8mb4 $DB < "$HERE/menu.sql"
fi

say "Setting up https://$DOMAIN"
mkdir -p /var/www/certbot
site=/etc/nginx/sites-available/jinadasa-pos
cert=/etc/letsencrypt/live/$DOMAIN
cat > $site <<NGINX
# Five login attempts at once, then one every two seconds from each address.
limit_req_zone \$binary_remote_addr zone=jinadasa_login:1m rate=30r/m;
server {
    listen 80;
    server_name $DOMAIN;
    location /.well-known/acme-challenge/ { root /var/www/certbot; }
    location / { return 301 https://$DOMAIN\$request_uri; }
}
NGINX
ln -sf $site /etc/nginx/sites-enabled/jinadasa-pos
nginx -t 2>/dev/null || stop "The nginx settings are not correct. Run: sudo nginx -t"
systemctl reload nginx
if [ ! -f "$cert/fullchain.pem" ]; then
    certbot certonly --webroot -w /var/www/certbot -d "$DOMAIN" --non-interactive --agree-tos \
        --register-unsafely-without-email --deploy-hook 'systemctl reload nginx' \
        || stop "The POS is installed, but the security certificate could not be made.
In AWS, open ports 80 and 443 in the security group, then run this script again."
fi
cat >> $site <<NGINX
server {
    listen 443 ssl;
    server_name $DOMAIN;
    ssl_certificate $cert/fullchain.pem;
    ssl_certificate_key $cert/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    client_max_body_size 2m;
    gzip on;
    gzip_types text/css application/javascript text/javascript application/json image/svg+xml;
    add_header Strict-Transport-Security "max-age=31536000" always;
    location = /api/auth/login { limit_req zone=jinadasa_login burst=5 nodelay; limit_req_status 429; include $APP/proxy.conf; }
    location / { include $APP/proxy.conf; }
}
NGINX
cat > $APP/proxy.conf <<'NGINX'
proxy_pass http://127.0.0.1:8080;
proxy_set_header Host $host;
proxy_set_header X-Forwarded-For $remote_addr;
proxy_set_header X-Forwarded-Proto https;
proxy_read_timeout 60s;
NGINX
nginx -t 2>/dev/null || stop "The nginx settings are not correct. Run: sudo nginx -t"
systemctl reload nginx

printf '\nREADY. Open https://%s and sign in as "owner".\n' "$DOMAIN"
