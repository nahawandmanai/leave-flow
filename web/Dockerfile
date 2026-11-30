# Build context is the repository root (see docker-compose.yml),
# because the web app depends on the StencilJS library in ../ui-components.

FROM node:22-alpine AS build
WORKDIR /app

COPY ui-components/package*.json ui-components/
RUN cd ui-components && npm ci
COPY ui-components/ ui-components/
RUN cd ui-components && npm run build

COPY web/package*.json web/
RUN cd web && npm ci
COPY web/ web/
RUN cd web && npm run build

FROM nginx:1.27-alpine
COPY web/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/web/dist /usr/share/nginx/html
EXPOSE 80
