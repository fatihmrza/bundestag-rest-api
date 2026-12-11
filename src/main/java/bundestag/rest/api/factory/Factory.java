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

public class Factory implements ParliamentFactory {
    private ParliamentService service;

    public Factory(){}

    public void setService(ParliamentService service){
        this.service = service;
    }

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


        return new SpeakerMongo(id, name, firstName, profession, birthday, dateofDeath, academicTitle, party, periods);
    }


    public Speech getSpeech(Document bsonDocument){
        String id = bsonDocument.getString("_id");
        String text = bsonDocument.getString("text");
        String speakerId = bsonDocument.getString("speaker");
        Speaker speaker = idToSpeaker(speakerId);
        int wp = bsonDocument.getInteger("wp");
        Date date = bsonDocument.getDate("datum");
        int protocolId = bsonDocument.getInteger("protocolid");

        return new SpeechMongo(id, text, speaker, wp, date, protocolId);

    }


    private Set<Integer> listToSet(List<Integer> listPeriods){
        if (listPeriods == null) {
            return new LinkedHashSet<>();
        }
        Set<Integer> periods = new LinkedHashSet<>();
        listPeriods.forEach(period -> {periods.add(period);});
        return periods;
    }


    private Speaker idToSpeaker(String id){
            try {
                return service.getSpeakers(new Document(), Filters.eq("_id", id), null).getFirst();

            } catch (NoSuchElementException e) {
                throw new NoSuchElementException("none of speaker was founded with this id.");
            }
            }


}




