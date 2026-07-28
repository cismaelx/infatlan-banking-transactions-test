# Etapa 1: compilación del proyecto Angular
FROM node:22-alpine AS build

WORKDIR /app

# Se copian primero los archivos de dependencias
COPY package.json package-lock.json ./

# Instalación reproducible utilizando package-lock.json
RUN npm ci

# Se copia el resto del proyecto
COPY . .

# Construimos Angular en modo producción
RUN npm run build


# Etapa 2: servidor web Nginx
FROM nginx:alpine

# Se elimina la configuración predeterminada
RUN rm /etc/nginx/conf.d/default.conf

# Se copia nuestra configuración
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Se copia la aplicación compilada
COPY --from=build /app/dist/banking-requests/browser /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]