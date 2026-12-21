# Jetty base configuration

These directories mirror `$JETTY_BASE` in the Docker image and are copied over it at build time:

- `common/` goes into every image.
- `<target>/` (`production` or `etl`, the Dockerfile's `BUILD_TARGET`) goes in after it.

Each `start.d/*.ini` file enables one Jetty module (`--modules=...`) and can set its properties.
See https://jetty.org/docs/jetty/12.1/operations-guide/modules/standard.html for the available modules.
