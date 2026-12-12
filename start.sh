#!/bin/sh
# Cloud platforms (Render, Railway...) give the port in $PORT. Make Tomcat listen on it.
PORT="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"${PORT}\"/" /usr/local/tomcat/conf/server.xml
exec catalina.sh run
