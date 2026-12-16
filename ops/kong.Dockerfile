# Kong for ECS: the same declarative config as local, pointed at the API's Cloud Map name.
FROM kong:3.9
ARG UPSTREAM=http://api.lanefield.internal:8080
ARG CONSOLE_ORIGIN=https://developers.lanefield.example
COPY ops/kong.yml /kong/kong.yml
USER root
RUN sed -i "s|url: http://api:8080|url: ${UPSTREAM}|; s|http://localhost:5196|${CONSOLE_ORIGIN}|" /kong/kong.yml
USER kong
