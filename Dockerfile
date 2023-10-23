FROM adoptopenjdk/openjdk8:alpine-slim
WORKDIR /
ENV TZ="Asia/Kolkata"
#RUN apt-get install -y telnet
COPY target/*.jar account-profile-mgmt-1.0.jar

ENTRYPOINT ["java","-jar","account-profile-mgmt-1.0.jar"]