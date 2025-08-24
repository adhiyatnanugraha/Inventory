# SayurBox-Backend
This repository for Sayur box backend

# Run
- ./gradlew bootRun  
- ./gradlew bootRun --stacktrace  
- ./gradlew bootRun -Dspring.profiles.active=[dev|prod]

# Check
- http://localhost:8080  
- http://3.19.207.202:8080  

# Swagger
- http://localhost:8080/v3/api-docs  
- http://localhost:8080/v3/api-docs/swagger-config  
- http://localhost:8080/swagger-ui.html  
- http://localhost:8080/swagger-ui/index.html?configUrl=/v3/api-docs/swagger-config  
- http://3.19.207.202:8080/swagger-ui.html OR http://3.131.156.219:8080/swagger-ui.html  

# Dev Server 3.19.207.202
- Run Redis  
1. Go to "/home/loc-dev/application/redis-6.0.6"  
2. Run "src/redis-server &"  

# Dev Server 3.131.156.219
- Run Redis
1. Go to "/home/onebyone/redis-6.0.9"
2. Run "src/redis-server &"

- Run Sayurbox-Backend #1  
1. Go to "/home/loc-dev/project/sayurbox-backend"  
2. Run "./gradlew bootRun &"  

- Run Sayurbox-Backend #2  
1. Go to "/home/loc-dev/project/sayurbox-backend"  
2. Run "./gradlew build -x test"  
3. Go to "/home/loc-dev/project/sayurbox-backend-app"  
4. Run "./start-app.sh dev|local|prod". Example: "./start-app.sh dev"  
5. To stop, run "./stop-app.sh"

- Run Sayurbox-Backend from Docker
1. sudo su
2. check Docker Running "docker stats"
3. stop Docker Running "docker stop {image_id}"
4. pull new docker "docker pull {account}/{repositories}:{version}"
5. run docker "docker run --network="host" {account}/{repositories}:{version} -d &"

- Build Docker 
1. build Java SpringBoot
2. Chang to sayurbox-backend-app
2. build Docker "docker build --no-cache -t {account}/{repositories}:{version} ."

- Push Docker
1. docker login
2. docker change tag "docker tag {image_id} {account}/{repositories}:{version}"
3. docker push "docker push {account}/{repositories}:{version}"

- delete Docker Image
1. docker image rm {image_id}
2. docker container rm {image_id}

- check docker images
1. docker images
2. docker containers

- run application in Docker locally  
1. Go to "/home/onebyone/project/sayurbox-backend"  
2. Build application "./gradlew clean build -x test"  
3. Go to "/home/onebyone/project/sayurbox-backend-app"  
4. Build docker image "sudo docker build -t sayurbox-backend ." (for 8080)  
   Build docker image "sudo docker build -t sayurbox-backend-prod ." (for 8181)  
   Build docker image "sudo docker build -t sayurbox-backend-ptest ." (for 8282, in Dockerfile change these: "EXPOSE 8080", "-Dspring.profiles.active=ptest")
5. Run application "sudo docker run --network="host" -it --rm --name sayurbox-backend -v ${PWD}/logs:/logs sayurbox-backend &" (for 8080)  
   Run application "sudo docker run --network="host" -it --rm --name sayurbox-backend-prod -v ${PWD}/logs_prod:/logs sayurbox-backend-prod &" (for 8181)  
   Run application "sudo docker run --network="host" -it --rm --name sayurbox-backend-ptest -v ${PWD}/logs_ptest:/logs_ptest sayurbox-backend-ptest &" (for 8282)

# Sonar 
Note : using JDK 11
- Server
1. Download https://www.sonarqube.org/downloads/ 
2. Set Environment variable. Ex: SONAR_SERVER =C:\Program Files\sonarqube-8.4.2.36762\sonarqube-8.4.2.36762\bin\windows-x86-64
3. Run as normal user not super user,not super user
3. Type StartSonar in command line(windows)
4. Check default localhost:9000

- Jdk Config : Go to installation path => conf => wrapper.conf ex:  wrapper.java.command=C:\Program Files\Java\jdk-11.0.8\bin
- Database : default using embedded H2 , otherwise update at installation path => conf =>sonar.properties

- Client
1. gradle properties : Set Sonar Server location & password
2. build.gradle : added sonar and jacoco pluggin and setting

- Run 
1. without login info : gradlew sonarqube -Dsonar.host.url=http://localhost:9000/ 
2. with login info : gradlew sonarqube -Dsonar.host.url=http://localhost:9000/ -Dsonar.login=login --stacktrace
3. check on sonar server for the result , ex :localhost:9000

- Jacoco
1. test coverage 0.2
2. run with ./gradlew test
3. result : /build/reports/jacoco/test/index.html

# DB Config via Environment Variables
1. Check app-.properties , config.use.environmentVariables.db =true, using envVar, if false using application-.properties
2. Check DatasourceConfig.java for details 
3. Add environment variables to OS ("INV_DB_CLASSNAME","INV_DB_DATASOURCE_URL","INV_DB_USERNAME","INV_DB_PASSWORD")
ex:
export INV_DB_CLASSNAME=com.mysql.cj.jdbc.Driver
export INV_DB_DATASOURCE_URL="jdbc:mysql://localhost:3306/inv_dev?createDatabaseIfNotExist=true&serverTimezone=Asia/Jakarta"
export INV_DB_USERNAME=myusername
export INV_DB_PASSWORD=mypassword
4. Open intelliJ from terminal : intellij-idea-community


# Pull Request step by Step
1. build latest version using "./gradlew clean build -x test"
2. create new branch using account "dev@onebyone.io" based on master branch at bitbucket repository (sayurbox), 
   e.g : v0.0.25-backend
3. copy jar file from the step 1, config file, or database if any and go to new created branch on bitbucket. 
4. push the branch.
5. create new Pull Request (PR) at this url "https://bitbucket.org/sayurbox/inventory-management/pull-requests/"
