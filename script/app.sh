#!/bin/sh
PROFILE="$2"
APP="sayurbox-backend"
VERSION="2.0.2"
APP_NAME="$APP-$VERSION.jar"
TIME_ZONE="Asia/Jakarta"
JVM_DEBUG="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
JVM_ARGS="-server -Xms512m -Xmx512m -XX:MaxMetaspaceSize=256m -Xmn256m -Dspring.profiles.active=$PROFILE -Duser.timezone=$TIME_ZONE"

if [ "$1" ]; then
        if [ "$1" = "start" ]; then
		echo $$ > $APP.pid;
                exec /usr/bin/java $JVM_ARGS -jar $APP_NAME
        fi

	if [ "$1" = "stop" ]; then
                echo "stopping $APP_NAME.."
		kill $(cat $APP.pid);
		rm $APP.pid
                echo "$APP_NAME successfully stopped."
        fi

	if [ "$1" = "debug" ]; then
		echo "debugging with arguments $JVM_DEBUG"
		echo $$ > $APP.pid;
		exec /usr/bin/java $JVM_DEBUG -jar $JVM_ARGS $APP_NAME
	fi

else
        echo "please give argument 'start' or 'stop'.."
fi