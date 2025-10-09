mvn clean package -Dmaven.javadoc.skip=true -Dmaven.test.skip=true
java -jar exchange_conf_server-5.0.0.jar
cd web && npm run dev

