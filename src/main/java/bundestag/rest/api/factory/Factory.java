package bundestag.rest.api.factory;


import bundestag.rest.api.objects.SpeakerMongo;
import bundestag.rest.api.objects.SpeechMongo;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.texttechnologylab.data.ParliamentFactory;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.nio.file.Path;
import java.util.*;

/**
 * Factory class implementing ParliamentFactory to converting query documents into ParliamentObject
 * @author Fatih Mirza
 */
public class Factory implements ParliamentFactory {
    private ParliamentService service;
    private Map<String, Speaker> speakers = new HashMap<>(); // i wanted to reduce query duration for idToSpeaker()

    public Factory(){}

    /**
     * Sets the service used for database queries.
     * @param service parliament service
     */
    public void setService(ParliamentService service){
        this.service = service;
    }

    /**
     * Creates a speaker from a document and stores it in the cache.
     * @param bsonDocument speaker document
     * @return the speaker
     */
    public Speaker getSpeaker(Document bsonDocument){
        String id = bsonDocument.getString("_id");
        String name = bsonDocument.getString("name");
        String firstName = bsonDocument.getString("vorname");
        String profession = bsonDocument.getString("beruf");
        Date birthday = bsonDocument.getDate("geburtstag");
        Date dateofDeath = bsonDocument.getDate("sterbedatum");
        String academicTitle = bsonDocument.getString("akademischer_titel");
        String party = bsonDocument.getString("partei");
        Set<Integer> periods = listToSet(bsonDocument.getList("perioden", Integer.class));
        Speaker speaker = new SpeakerMongo(id, name, firstName, profession, birthday, dateofDeath, academicTitle, party, periods, service);
        speakers.put(speaker.getID(), speaker);
        return speaker;
    }

    /**
     * Creates a speech from a document and finds its speaker.
     * @param bsonDocument speech document
     * @return the speech
     * @throws NoSuchElementException if the speaker is not found
     */
    public Speech getSpeech(Document bsonDocument){
        String id = bsonDocument.getString("_id");
        String text = bsonDocument.getString("content");
        String speakerId = bsonDocument.getString("speaker");
        Speaker speaker = idToSpeaker(speakerId);
        int wp = bsonDocument.getInteger("wp");
        Date date = bsonDocument.getDate("datum");
        int protocolId = bsonDocument.getInteger("protocolid");
        return new SpeechMongo(id, text, speaker, wp, date, protocolId);

    }

    /**
     * Converts periods to a set without duplicates.
     * @param listPeriods list of periods
     * @return the periods, or an empty set if the list is null
     */
    private Set<Integer> listToSet(List<Integer> listPeriods){
        if (listPeriods == null) {
            return new LinkedHashSet<>();
        }
        Set<Integer> periods = new LinkedHashSet<>();
        listPeriods.forEach(period -> {periods.add(period);});
        return periods;
    }

    /**
     * Finds a speaker in the cache or database.
     * @param id speaker ID
     * @return the matching speaker
     * @throws NoSuchElementException if the speaker is not found
     */
    private Speaker idToSpeaker(String id){
            try {
                if (speakers.containsKey(id)){
                    return speakers.get(id);
                }
                return service.getSpeakers(new Document(), Filters.eq("_id", id), null).getFirst();

            } catch (NoSuchElementException e) {
                throw new NoSuchElementException("none of speaker was founded with this id.");
            }
            }


}




