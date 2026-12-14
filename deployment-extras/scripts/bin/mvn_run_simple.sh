#!/bin/bash

# mvn_run_simple.sh

# Copy this file to your ~/bin folder so it can be run from any folder.
# Run from the script at the root folder of a GSRS service (though not recommended for the frontend service).  

# For example: 
# cd gsrs3-main-deployment/gateway 
# bash ~/bin/mvn_install.sh

# This script may be used to have maven and java run a GSRS service, assuming you are using Embedded Tomcat.
# Stop and rerun the script if you've made local changes to one of the services' dependencies, or the service itself.


# Windows protip.
# If you are running under Windows you may encounter a "paths too long" error.  This is due to limits of path lengths on Windows. 
# You can try to shorten the paths by creating a substitution like this: 
# subst k: C:\Users\<username>
# or, to shorten even more
# subst y: C:\Users\<username>\.m2\repositories
# Then, when you run your service, add this option:
# -Dmaven.repo.local=k:\.m2\repositories -DskipTests
# or the shorter
# -Dmaven.repo.local=y:\ -DskipTests
# If you are using GitBash however, the options would look like this:
# -Dmaven.repo.local=/k/.m2/repositories
# or the shorter
# -Dmaven.repo.local=/y/ -DskipTests




USE_SUDO=${USE_SUDO:-''}
MVN_COMMAND=${MVN_COMMAND:-./mvnw}
$USE_SUDO $MVN_COMMAND clean -U spring-boot:run -DskipTests 
