FROM adoptopenjdk
WORKDIR /
ENV TZ="Asia/Kolkata"
#RUN apt-get install -y telnet
COPY target/*.jar account-profile-mgmt-1.0.jar
ENV JAVA_OPTS="-Xms1024m -Xmx1024m"

ENTRYPOINT ["java","-jar","account-profile-mgmt-1.0.jar"]