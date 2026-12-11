import bundestag.rest.api.factory.Factory;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FactoryTest {
    Factory factory = new Factory();
    ParliamentService service = new ParliamentService(factory);

    @Test
    void createSpeakerFromDocument(){
        Document document = new Document();
        document.put("_id", "1");
        document.put("name", "mirza");
        document.put("vorname", "fatih");
        document.put("beruf", "student");
        Speaker speaker = factory.getSpeaker(document);
        assertEquals("1", speaker.getID());
        assertEquals("mirza", speaker.getName());
        assertEquals("fatih", speaker.getFirstName());
    }

    @Test
    void createSpeechFromDocument(){
        factory.setService(service);
        Document document = new Document();
        document.put("_id", "100");
        document.put("text", "test");
        document.put("speaker", "11005212");
        document.put("wp", 19);
        document.put("protocolid", 142);
        Speech speech = factory.getSpeech(document);
        assertEquals("100", speech.getID());
        assertEquals("test", speech.getText());
        assertEquals("Marlene", speech.getSpeaker().getFirstName());
        assertEquals("Schönberger", speech.getSpeaker().getName());
        assertEquals(19, speech.getWP());

    }

}
