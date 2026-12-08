# ===== Image Docker du frontend Angular =====
# Étape 1 : compiler l'application Angular avec Node.js
FROM node:24-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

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
