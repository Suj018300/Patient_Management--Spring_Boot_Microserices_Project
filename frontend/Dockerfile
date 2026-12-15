# ---- Build stage ----
FROM node:20-alpine AS build
WORKDIR /app

# ARG + ENV: Vite inlines VITE_-prefixed vars into the bundle at build time,
# not at container start — this must happen before `npm run build`.
ARG VITE_API_BASE_URL
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL

COPY package*.json ./
RUN npm ci

COPY ../../../../../Downloads .
RUN npm run build

# ---- Runtime stage ----
FROM nginx:alpine AS runtime
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
ENTRYPOINT ["nginx", "-g", "daemon off;"]
