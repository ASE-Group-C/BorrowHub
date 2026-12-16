FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /workspace

COPY pom.xml .
COPY domain/pom.xml domain/pom.xml
COPY app/pom.xml app/pom.xml

COPY ng-frontend/ ng-frontend/

RUN mvn -B -pl ng-frontend clean package -DSkipTests

FROM nginx:alpine AS runtime

COPY deployment/frontend.conf /etc/nginx/conf.d/default.conf

COPY --from=build \
    /workspace/ng-frontend/dist/ng-frontend/browser/ \
    /usr/share/nginx/html/

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
