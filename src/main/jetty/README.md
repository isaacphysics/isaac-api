# Jetty base configuration

These directories mirror `$JETTY_BASE` in the Docker image and are copied over it at build time:

- `common/` goes into every image.
- `<target>/` (`production` or `etl`, the Dockerfile's `BUILD_TARGET`) goes in after it.

`local/` is not a Jetty base: it holds the context XML that `mvn jetty:run -P local` applies to the webapp (see the `local`
profile in `pom.xml`), since `jetty:run` doesn't read `start.d`.

Each `start.d/*.ini` file enables one Jetty module (`--modules=...`) and can set its properties.
See https://jetty.org/docs/jetty/12.1/operations-guide/modules/standard.html for the available modules.
