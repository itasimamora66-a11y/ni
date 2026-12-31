#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

echo "=== WiFi Guard: upload proyek ke GitHub ==="
echo "Pastikan Anda sudah membuat repository kosong di GitHub."
read -r -p "URL repository GitHub (contoh https://github.com/username/WiFiGuard.git): " REPO_URL

if [[ -z "${REPO_URL}" || ! "${REPO_URL}" =~ ^https://github\.com/[^/]+/[^/]+(\.git)?$ ]]; then
  echo "URL tidak valid. Gunakan format https://github.com/username/nama-repo.git"
  exit 1
fi

read -r -p "Nama Git (contoh: Bisrin): " GIT_NAME
read -r -p "Email GitHub Anda: " GIT_EMAIL
if [[ -z "${GIT_NAME}" || -z "${GIT_EMAIL}" ]]; then
  echo "Nama dan email wajib diisi."
  exit 1
fi

git config user.name "${GIT_NAME}"
git config user.email "${GIT_EMAIL}"

if [ ! -d .git ]; then
  git init
fi

git branch -M main
git add .
if git diff --cached --quiet; then
  echo "Tidak ada perubahan baru untuk di-commit."
else
  git commit -m "Add WiFi Guard Android project and GitHub Actions build"
fi

if git remote get-url origin >/dev/null 2>&1; then
  git remote set-url origin "${REPO_URL}"
else
  git remote add origin "${REPO_URL}"
fi

echo
echo "Mengirim proyek ke GitHub..."
echo "Saat diminta login HTTPS:"
echo "- Username: username GitHub Anda"
echo "- Password: tempel Personal Access Token (PAT), bukan password akun."
echo "- Jangan kirim token kepada siapa pun atau simpan di script."
git push -u origin main

echo
echo "Selesai. Buka repository GitHub > Actions untuk melihat proses build APK."
