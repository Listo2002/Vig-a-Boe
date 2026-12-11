package es.javierescudero.vigiaboe.service;
import es.javierescudero.vigiaboe.model.Alert;
import org.slf4j.*;
import org.springframework.stereotype.Component;
/** Email delivery stub: logs what would be sent. No real sending and no secrets in this MVP. */
@Component
public class AlertNotifier {
  private static final Logger log=LoggerFactory.getLogger(AlertNotifier.class);
  public void notify(Alert alert){
    log.info("[email-stub] Alerta {} para '{}': {}",alert.getType(),alert.getWatch().getTerm(),alert.getMessage());
  }
}
