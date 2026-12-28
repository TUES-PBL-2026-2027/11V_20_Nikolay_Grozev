# Stage 1: install dependencies and build.
FROM node:24-alpine AS build
WORKDIR /app
# Dependencies first, so Docker reuses this layer while they are unchanged.
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# Stage 2: run only the standalone server.
FROM node:24-alpine
WORKDIR /app
ENV NODE_ENV=production
# Listen on all interfaces, otherwise the server is unreachable from outside the container.
ENV HOSTNAME=0.0.0.0
COPY --from=build /app/.next/standalone ./
# The standalone output does not include the static files.
COPY --from=build /app/.next/static ./.next/static
# The "node" user of the base image (non-root).
USER 1000
EXPOSE 3000
CMD ["node", "server.js"]
