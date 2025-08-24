FROM adoptopenjdk/openjdk11:jdk-11.0.11_9-alpine
EXPOSE 8080
ADD sayurbox-backend-2.0.2.jar sayurbox/app.jar
ADD config/application-dev.properties sayurbox/config/application-dev.properties
ADD config/application-local.properties sayurbox/config/application-local.properties
ADD config/application-prod.properties sayurbox/config/application-prod.properties
ADD app.sh sayurbox/app.sh
ADD start-app.sh sayurbox/start-app.sh
ADD stop-app.sh sayurbox/stop-app.sh
ENTRYPOINT ["java","-server","-Xms512m","-Xmx512m","-XX:MaxMetaspaceSize=256m","-Xmn256m","-Dspring.profiles.active=dev","-Duser.timezone=Asia/Jakarta","-jar","sayurbox/app.jar"]
