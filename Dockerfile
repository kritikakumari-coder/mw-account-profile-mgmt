FROM adoptopenjdk/openjdk11
WORKDIR /
ENV TZ="Asia/Qatar"
#RUN apt-get install -y telnet
COPY target/*.jar account-profile-mgmt-1.0.jar
#ENV JAVA_OPTS="-Xms256m -Xmx512m"
# Copy the Application Insights Java Agent JAR file to the container
COPY applicationinsights-agent-3.5.4.jar  /applicationinsights-agent-3.5.4.jar 

COPY applicationinsights.json /applicationinsights.json

# Set the Application Insights Instrumentation Key as an environment variable
ENV APPLICATION_INSIGHTS_IKEY=5029d0f4-d00b-4404-8145-584398155d65

# Set the Java options to include the Application Insights agent
ENV JAVA_TOOL_OPTIONS="-javaagent:/applicationinsights-agent-3.5.4.jar  -DAPPLICATION_INSIGHTS_IKEY=5029d0f4-d00b-4404-8145-584398155d65 -Dapplicationinsights.role.name=account-profile-mgmt -Dapplicationinsights.internal.max.concurrent.exports=5"

ENTRYPOINT ["java", "-javaagent:/applicationinsights-agent-3.5.4.jar ","-jar","account-profile-mgmt-1.0.jar"]