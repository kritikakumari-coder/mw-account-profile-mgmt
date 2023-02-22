
FROM adoptopenjdk/openjdk8
WORKDIR /
ENV TZ="Asia/Kolkata"
#COPY jar/*.jar ipaydev.jar

ENTRYPOINT ["java","-jar","ipaydev.jar"]