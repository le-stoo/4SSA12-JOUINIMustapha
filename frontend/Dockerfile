# ===== Image Docker du frontend Angular =====
# Étape 1 : compiler l'application Angular avec Node.js
FROM node:24-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
# Installation des dépendances, robuste aux coupures réseau :
#  - le cache npm (/root/.npm) est conservé entre les essais et entre les builds
#  - jusqu'à 6 essais : chaque essai ne retélécharge que ce qui manque
RUN --mount=type=cache,target=/root/.npm \
    for i in 1 2 3 4 5 6; do \
      npm ci --no-audit --no-fund --maxsockets=4 --fetch-retries=5 --fetch-timeout=120000 && break; \
      echo "npm ci a échoué (essai $i), nouvel essai..."; sleep 5; \
    done; \
    test -d node_modules/@angular/core

COPY . .
# Dans Docker, le frontend appelle l'API via Nginx (même adresse) au lieu de http://localhost:8080 :
# Nginx redirige ensuite /entreprise, /equipe, /projet... vers le conteneur "backend".
RUN sed -i "s#http://localhost:8080##g" src/app/services/*.ts \
 && npx ng build --configuration production

# Étape 2 : servir les fichiers compilés avec Nginx (image finale très légère)
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
