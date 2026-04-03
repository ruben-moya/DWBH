FROM mongo:7

USER root

ARG TOOLS_VERSION=100.10.0

RUN set -eux; \
    apt-get update; \
    apt-get install -y --no-install-recommends ca-certificates curl; \
    ARCH="$(dpkg --print-architecture)"; \
    case "$ARCH" in \
        amd64) MARCH=x86_64 ;; \
        arm64) MARCH=arm64 ;; \
        *) echo "unsupported arch: $ARCH" >&2; exit 1 ;; \
    esac; \
    . /etc/os-release; \
    if [ "$ID" = "ubuntu" ]; then PLATFORM=ubuntu2204; else PLATFORM=debian12; fi; \
    curl -fsSL "https://fastdl.mongodb.org/tools/db/mongodb-database-tools-${PLATFORM}-${MARCH}-${TOOLS_VERSION}.tgz" \
      | tar -xz -C /tmp; \
    mv /tmp/mongodb-database-tools-*/bin/* /usr/local/bin/; \
    rm -rf /tmp/mongodb-database-tools-*; \
    mongorestore --version; \
    apt-get purge -y curl; \
    apt-get autoremove -y; \
    rm -rf /var/lib/apt/lists/*

USER mongodb
