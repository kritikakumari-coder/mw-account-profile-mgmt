FROM adoptopenjdk:11-jre-hotspot
WORKDIR /
ENV TZ="Asia/Qatar"
#RUN apt-get install -y telnet
COPY target/*.jar account-profile-mgmt-1.0.jar
#ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["java","-jar","account-profile-mgmt-1.0.jar"]