# Seems like in sb 4x have to install api Jar's parent pom.xml if we don't install the actual module first.
# For now, installing these Jars not necessary if you've already installed the jars in gsrs-spring-module-substances/extraJars 

./mvnw install:install-file -Dfile=extraJars/gsrs-spring-module-drug-applications-3.3.0-SNAPSHOT-pom.xml -DpomFile=extraJars/gsrs-spring-module-drug-applications-3.3.0-SNAPSHOT-pom.xml
./mvnw install:install-file -Dfile=extraJars/gsrs-spring-module-clinical-trials-3.3.0-SNAPSHOT-pom.xml -DpomFile=extraJars/gsrs-spring-module-clinical-trials-3.3.0-SNAPSHOT-pom.xml
./mvnw install:install-file -Dfile=extraJars/gsrs-spring-module-drug-products-3.3.0-SNAPSHOT-pom.xml -DpomFile=extraJars/gsrs-spring-module-drug-products-3.3.0-SNAPSHOT-pom.xml

./mvnw install:install-file -Dfile=extraJars/applications-api-3.3.0-SNAPSHOT.jar 
./mvnw install:install-file -Dfile=extraJars/products-api-3.3.0-SNAPSHOT.jar
./mvnw install:install-file -Dfile=extraJars/clinical-trials-api-3.3.0-SNAPSHOT.jar
./mvnw install:install-file -Dfile=extraJars/Featureize-Nitrosamines-0.0.4.jar
./mvnw install:install-file -Dfile=extraJars/structure-indexer-0.0.17.jar
