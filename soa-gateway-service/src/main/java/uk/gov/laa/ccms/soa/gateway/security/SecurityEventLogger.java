package uk.gov.laa.ccms.soa.gateway.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import uk.gov.laa.springboot.oauth2.SecurityEventRecorder;

/** Writes security events with the structured fields the SOC use cases match on. */
@Component
@Slf4j
public class SecurityEventLogger {

  static final String EVENT_TYPE = "event_type";
  static final String OUTCOME = "outcome";

  /** The values of the {@code event_type} log field. */
  public enum EventType {
    INPUT_REJECTED
  }

  /** The values of the {@code outcome} log field. */
  public enum Outcome {
    DENIED
  }

  private final SecurityEventRecorder recorder;

  public SecurityEventLogger() {
    this(SecurityEventRecorder.NONE);
  }

  /**
   * Creates the logger, which also counts each event when the starter's security event metrics are
   * on.
   *
   * @param recorder the starter's recorder, absent when the metrics are off
   */
  @Autowired
  public SecurityEventLogger(ObjectProvider<SecurityEventRecorder> recorder) {
    this(recorder.getIfAvailable(() -> SecurityEventRecorder.NONE));
  }

  SecurityEventLogger(SecurityEventRecorder recorder) {
    this.recorder = recorder;
    recorder.register(EventType.INPUT_REJECTED.name(), Outcome.DENIED.name());
  }

  /**
   * Records a request rejected as malformed or not allowed. Only the exception class, method and
   * path are logged, as the request content is user supplied.
   *
   * @param method the HTTP method
   * @param path the request path, without its query string
   * @param exception the exception that described the rejection
   */
  public void inputRejected(String method, String path, Exception exception) {
    log.atWarn()
        .addKeyValue(EVENT_TYPE, EventType.INPUT_REJECTED.name())
        .addKeyValue(OUTCOME, Outcome.DENIED.name())
        .addKeyValue("event_detail", exception.getClass().getSimpleName())
        .addKeyValue("http_method", method)
        .addKeyValue("path", path)
        .log("Request input rejected");
    recorder.record(EventType.INPUT_REJECTED.name(), Outcome.DENIED.name());
  }
}
