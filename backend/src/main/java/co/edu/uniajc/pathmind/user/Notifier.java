package co.edu.uniajc.pathmind.user;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * El MVP no tiene servidor de correo. En modo demostracion los enlaces quedan en un
 * buzon en memoria (/demo/buzon). Fuera de ese modo no se muestran ni se registran.
 */
@Component
public class Notifier {
    public record Message(String to, String subject, String link) { }

    private static final Logger LOG = LoggerFactory.getLogger(Notifier.class);
    private final List<Message> outbox = new ArrayList<>();
    private final boolean demo;

    public Notifier(@Value("${pathmind.demo}") boolean demo) { this.demo = demo; }

    public synchronized void send(String to, String subject, String link) {
        if (demo) {
            outbox.add(0, new Message(to, subject, link));
        } else {
            LOG.warn("Servicio de correo sin configurar: no se envio '{}'", subject);
        }
    }

    public synchronized List<Message> outbox() { return List.copyOf(outbox); }
    public boolean isDemo() { return demo; }
}
