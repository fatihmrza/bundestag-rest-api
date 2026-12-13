import bundestag.rest.api.factory.Factory;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests document conversion and access to a speaker's speeches.
 * Some tests use the provided database.
 * @author Fatih Mirza
 */
public class FactoryTest {
    private Factory factory = new Factory();
    private ParliamentService service = new ParliamentService(factory);

    /**
     * Sets the service used by the factory before each test.
     */
    @BeforeEach
    void init(){
        factory.setService(service);
    }

    /**
     * Checks speaker creation from a document with missing optional fields.
     */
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
        assertNull(speaker.getDateofDeath());
    }

    /**
     * Checks the speaker and period of speeches loaded from the database.
     */
    @Test
    void getSpeechesOfSpeakerFromDatabase(){
        Speaker speaker = service.getSpeakers(new Document(), Filters.eq("_id", "11005212"), null).getFirst();
        List<Speech> speeches = speaker.getSpeeches();
        for (Speech speech : speeches){
            assertEquals("Marlene", speech.getSpeaker().getFirstName());
            assertEquals(21, speech.getWP());

        }
    }

    /**
     * Checks speech creation from a document and its speaker reference.
     */
    @Test
    void createSpeechFromDocument(){
        Document document = new Document();
        document.put("_id", "100");
        document.put("content", "test");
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
