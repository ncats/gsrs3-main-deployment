# Gateway and API base path SpringBoot 4x notes

Starting with GSRS 3.3.0, we use Spring Boot 4.1

When deploying the GSRS, we can choose among recipes that control whether an API_BASE_PATH like "/ginas/app" is used when sending requests through the gateway.

We assume below that the gateway application.host uri is `http://localhost:8081`.

When running the GSRSFrontend for Spring Boot 4x in development mode, take these steps.

* First in the gateway serverice uncomment these lines in the gateway-env.conf file: 

```
# MS_URI_FRONTEND="http://127.0.0.1:4200"
# GATEWAY_BODYLESS_REQUEST_FILTER_ENABLED=true
```

* Restart the gateway service. 

* Then in the GSRSFrontend repo root folder, use the command: `npm run start:fda:local4x`

### Recipe: default

```
# want paths like these
/ginas//app/ui/
/ginas/app/api/*
/ginas/app/service/*
/ginas/app/service-info/*

gateway-env.conf
# set
API_BASE_PATH="/ginas/app"
GATEWAY_STRIP_INCOMING_BASE_PATH_ENABLED=false
GATEWAY_DIAGNOSTIC_ENDPOINT_FILTER_ENABLED=false
DISABLE_ROUTE_GATEWAY_SERVICE_INFO=false

config.json
# set
"apiBaseUrl": "http://localhost:8081/ginas/app/",
"gsrsHomeBaseUrl": "http://localhost:8081/ginas/app/ui/",
"apiSSG4mBaseUrl": "http://localhost:8081/ginas/app/",
"occasionalApiBasePath": "/ginas/app",
"restApiPrefix": "/ginas/app",

.all <service>-env.conf
# set
APPLICATION_HOST="http://localhost:8081"  # should be the host used by the gateway
```

### Recipe: /ginas/app for frontend routes only.

```
# want paths like these
/ginas//app/ui/*
/api/*
/service/*
/service-info/*

gateway-env.conf
# set
API_BASE_PATH="/ginas/app"
GATEWAY_STRIP_INCOMING_BASE_PATH_ENABLED=false
GATEWAY_DIAGNOSTIC_ENDPOINT_FILTER_ENABLED=false
DISABLE_ROUTE_GATEWAY_SERVICE_INFO=false

Frontend UI config.json
# set
"apiBaseUrl": "http://localhost:8081/",
"gsrsHomeBaseUrl": "http://localhost:8081/ui/",
"apiSSG4mBaseUrl": "http://localhost:8081/",
"occasionalApiBasePath": "",
"restApiPrefix": "",

.all <service>-env.conf
# set
APPLICATION_HOST="http://localhost:8081"  # should be the host used by the gateway
```

### Recipe: FDA

````
/ginas/app for frontend routes.
Both with and without /ginas/app work for other routes

# want paths like these
/ginas//app/ui/*

/api/*
/service/*
service-info/*  
... or ...
/ginas//app/ui/
/ginas/app/api/*
/ginas/app/service/*
/ginas/app/service-info/*

gateway-env.conf
# set
API_BASE_PATH=""
GATEWAY_STRIP_INCOMING_BASE_PATH_ENABLED=true
# ... check if this diagnostic filter is really needed after all, tweaks may have fixed.
GATEWAY_DIAGNOSTIC_ENDPOINT_FILTER_ENABLED=true
# ... check if this is really needed, it was hanging originally but tweaks may have addressed this.
DISABLE_ROUTE_GATEWAY_SERVICE_INFO=true

Frontend UI config.json
# set
"apiBaseUrl": "http://localhost:8081/ginas/app/",
"gsrsHomeBaseUrl": "http://localhost:8081/ginas/app/ui/",
"apiSSG4mBaseUrl": "http://localhost:8081/ginas/app/",
"occasionalApiBasePath": "",
"restApiPrefix": "",

all <service>-env.conf
# set
APPLICATION_HOST="http://localhost:8081"  # should be the host used by the gateway
```

