FROM eclipse-temurin:21-jdk-jammy
ENV RTC_LANGUAGE=java HOME=/work TMPDIR=/tmp
COPY runner.sh /usr/local/bin/rtc-runner
RUN chmod 0555 /usr/local/bin/rtc-runner && mkdir -p /work && chmod 1777 /work
WORKDIR /work
USER 10001:10001
ENTRYPOINT ["/usr/local/bin/rtc-runner"]
