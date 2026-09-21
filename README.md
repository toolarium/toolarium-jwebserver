[![License](https://img.shields.io/github/license/toolarium/toolarium-jwebserver)](https://github.com/toolarium/toolarium-jwebserver/blob/master/LICENSE)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.toolarium/toolarium-jwebserver/1.2.9)](https://search.maven.org/artifact/com.github.toolarium/toolarium-jwebserver/1.2.9/jar)
[![javadoc](https://javadoc.io/badge2/com.github.toolarium/toolarium-jwebserver/javadoc.svg)](https://javadoc.io/doc/com.github.toolarium/toolarium-jwebserver)

# toolarium-jwebserver

Implements a simple webserver based on the undertow.

## Features
 * Deliver static content either from a file directory or from classpath
 * Listening mode to bring a file directory to the web
 * Reverse proxy: a comma-separated list of URLs are load balanced, called (the list can contain environment variables or system properties in notation: ${...}).
 * SSL support: if no certificate is defined, a self-signed certificate is created automatically. An existing keystore can be provided via `jwebserver.properties`.
 * Proxy SSL fallback: configurable behavior when a proxy backend's SSL handshake fails (`--proxySslFallback`, default `true` = fall back to HTTP, `false` = skip the host).
 * Basic authentication support (via `--basicauth user:password` or `--basicauth env:ENV_VAR_NAME` for secure credential loading).
 * Health check endpoint (configurable path, protected by auth when enabled).
 * Path traversal protection for resource access.
 * File extension filtering via `supportedFileExtensions` (properties only).
 * Configurable access log format and file rolling pattern.
 * Graceful shutdown on SIGTERM/SIGINT signals.
 * The jwebserver.properties inside the jar file can be used for static configurations (environment variables and system properties are resolved in notation: ${...}).

## Built With

* [cb](https://github.com/toolarium/common-build) - The toolarium common build

## Versioning

We use [SemVer](http://semver.org/) for versioning. For the versions available, see the [tags on this repository](https://github.com/toolarium/toolarium-jwebserver/tags). 


### Gradle:

```groovy
dependencies {
    implementation "com.github.toolarium:toolarium-jwebserver:1.2.9"
}
```

### Maven:

```xml
<dependency>
    <groupId>com.github.toolarium</groupId>
    <artifactId>toolarium-jwebserver</artifactId>
    <version>1.2.9</version>
</dependency>
```

## CLI Reference

| Option | Short | Default | Description |
|--------|-------|---------|-------------|
| `--bind` | `-b` | `0.0.0.0` | Bind address |
| `--port` | `-p` | `8080` | HTTP port |
| `--securePort` | `-s` | — | HTTPS port |
| `--directory` | `-d` | `.` | Directory to serve |
| `--listing` | `-l` | `false` | Enable directory listing |
| `--welcomeFiles` | | `index.html, index.htm, default.html, default.htm` | Comma-separated list of welcome files |
| `--disableResolveParentResourceIfNotFound` | | `false` | Disable fallback to parent welcome file when resource not found |
| `--resourcePath` | | `/` | URL resource path prefix |
| `--basicauth` | | — | Basic auth as `user:password` or `env:ENV_VAR_NAME` |
| `--healthPath` | | `/q/health` | Health check path (empty to disable) |
| `--trustAll` | | `false` | Trust any SSL certificate (proxy / HTTPS client) |
| `--proxy` | | — | Comma-separated list of proxy target URLs |
| `--proxySslFallback` | | `true` | Fall back to HTTP when proxy backend SSL fails; set `false` to skip the host instead |
| `--maxRequestTime` | | `30000` | Max proxy request time in ms |
| `--connectionsPerThread` | | `20` | Max proxy connections per thread |
| `--ioThreads` | | CPU cores (min 2) | Number of I/O threads |
| `--workerThreads` | | ioThreads × 8 | Number of worker threads |
| `--accessLogFormat` | | `combined` | Access log format string (see below) |
| `--accessLogFilePattern` | | `logs/access-%d{yyyy-MM-dd}.log.gz` | Rolling access log file pattern |
| `--name` | | — | Webserver name (displayed on startup) |
| `--verbose` | | `INFO` | Verbose level: `NONE`, `INFO`, `ACCESS`, `ACCESS_CONSOLE`, `VERBOSE` |
| `--version` | `-v` | | Print version |
| `--help` | `-h` | | Print help |

### Verbose levels

| Level | Description |
|-------|-------------|
| `NONE` | No startup output |
| `INFO` | Startup banner only (default) |
| `ACCESS` | Startup banner + access log written to file |
| `ACCESS_CONSOLE` | Startup banner + access log written to console |
| `VERBOSE` | Full debug output including access log |

### Access log format tokens
`%a` remote IP, `%A` local IP, `%b`/`%B` bytes sent, `%h` remote host, `%H` protocol, `%m` method, `%o` obfuscated IP, `%p` local port, `%q` query string, `%r` request line, `%s` status, `%t` timestamp, `%u` authenticated user, `%U` URL path, `%D` ms, `%T` seconds.
Named aliases: `common`, `combined`, `commonobf`, `combinedobf`.

### jwebserver.properties

Place a `jwebserver.properties` file in the root of your classpath (or inside the JAR) to set static defaults. All values support `${ENV_VAR}` / `${system.property}` expansion.

```properties
#webserverName =
hostname =
port =
securePort =
directory =
readFromClasspath =
directoryListingEnabled =
#resolveParentResourceIfNotFound =
verboseLevel =
#basicAuthentication =
#healthPath =
resourcePath =
#ioThreads =
#workerThreads =
#accessLogFormatString =
#accessLogFilePattern =
#trustAnyCertificate =
#trustKeyStoreFile =
#keyStoreFile =
#keyStoreAlias =
#keyStorePassword =
#keysStoreType =
#welcomeFiles = index.html, index.htm, default.html, default.htm
#supportedFileExtensions =
#proxy =
#proxySslFallback =
#rewriteHostHeader =
#reuseXForwarded =
#maxRequestTime =
#connectionsPerThread =
```

### SSL with an existing keystore (via jwebserver.properties)

```properties
securePort = 8443
keyStoreFile = /path/to/keystore.p12
keyStoreAlias = myalias
keyStorePassword = changeit
keysStoreType = PKCS12
```

## Usage

### Provide included webpage (classpath)
```
java -jar toolarium-jwebserver-1.2.9.jar
```

### Listening on a directory
```
java -jar toolarium-jwebserver-1.2.9.jar -l
```

### Listening on a specific directory
```
java -jar toolarium-jwebserver-1.2.9.jar -d src/test/resources -l
```

### Sample setting welcome files
```
java -jar toolarium-jwebserver-1.2.9.jar -d src/test/resources --welcomeFiles=index.json,testfile.json
curl -v http://localhost:8080/mypath/subpath/addition
{ "a": "b" }
```

### Sample setting welcome files and disable resolve parent resource if not found
```
java -jar toolarium-jwebserver-1.2.9.jar -d src/test/resources --welcomeFiles=index.json,testfile.json --disableResolveParentResourceIfNotFound
curl -v http://localhost:8080/mypath/subpath/addition
(returns a 403)
```

### Basic authentication with environment variable
```
export JWEBSERVER_AUTH="user:password"
java -jar toolarium-jwebserver-1.2.9.jar -d src/test/resources --basicauth env:JWEBSERVER_AUTH
```

### Proxy demo: start first webserver to listen on local directory on secure port
```
# start first webserver to listen on local directory on secure port with self-signed certificate
java -jar toolarium-jwebserver-1.2.9.jar -s 8443 -l

# start proxy to listen on previous started webserver (trustAll because of self-signed certificate)
java -jar toolarium-jwebserver-1.2.9.jar -s 8444 --trustAll --proxy https://localhost:8443
```

### Proxy with strict SSL (skip backend on SSL failure instead of falling back to HTTP)
```
java -jar toolarium-jwebserver-1.2.9.jar --proxy https://backend1:8443,https://backend2:8443 --proxySslFallback=false
```

### Custom bind address and port
```
java -jar toolarium-jwebserver-1.2.9.jar -b 127.0.0.1 -p 9090 -d /var/www/html
```

### Enable verbose access log to console
```
java -jar toolarium-jwebserver-1.2.9.jar -d src/test/resources --verbose ACCESS_CONSOLE
```

### Restrict served file types
Add to `jwebserver.properties`:
```properties
supportedFileExtensions = .html, .css, .js, .png, .jpg
```

