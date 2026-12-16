FROM node:24-alpine AS build
WORKDIR /app
# Dependências antes do código: a camada só é refeita quando o package-lock muda.
# --ignore-scripts: o pós-instalação do esbuild falha de vez em quando no Docker (ETXTBSY), e os binários
# já vêm prontos nos pacotes. Também evita rodar código de terceiros na instalação.
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci --ignore-scripts
COPY . .
RUN npm run build

FROM nginx:1.30-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
