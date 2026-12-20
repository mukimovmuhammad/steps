# Deploy Steps website to VPS (nginx)
# Usage:  ./deploy.sh  (run from project root)
# Requires: rsync + ssh access to server

set -euo pipefail

SERVER="${1:-root@YOUR_SERVER_IP}"
REMOTE_DIR="/var/www/steps"

echo "==> Сборка APK (если нужно)..."
# Раскомментируй, если хочешь пересобирать APK перед выкладкой:
# ./gradlew assembleDebug

echo "==> Копирование файлов сайта на $SERVER:$REMOTE_DIR"
ssh "$SERVER" "mkdir -p $REMOTE_DIR/downloads"
rsync -avz --delete \
    website/ \
    "$SERVER:$REMOTE_DIR/"

echo "==> Копирование свежего APK"
rsync -avz \
    app/build/outputs/apk/debug/app-debug.apk \
    "$SERVER:$REMOTE_DIR/downloads/steps.apk"

echo "==> Настройка nginx"
ssh "$SERVER" "cp /etc/nginx/sites-available/steps /etc/nginx/sites-available/steps.bak 2>/dev/null || true"
scp deploy/nginx-steps.conf "$SERVER:/etc/nginx/sites-available/steps"
ssh "$SERVER" "ln -sf /etc/nginx/sites-available/steps /etc/nginx/sites-enabled/steps"
ssh "$SERVER" "nginx -t && systemctl reload nginx"

echo ""
echo "✅ Готово! Сайт: https://steps.mukimov.site"
