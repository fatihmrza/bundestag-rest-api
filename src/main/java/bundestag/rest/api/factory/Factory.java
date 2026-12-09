package bundestag.rest.api.factory;


import bundestag.rest.api.objects.SpeakerMongo;
import bundestag.rest.api.objects.SpeechMongo;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.texttechnologylab.data.ParliamentFactory;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.util.*;

public class Factory implements ParliamentFactory {
    private ParliamentService service;

    public Factory(ParliamentService service){
        this.service = service;
    }

    public Speaker getSpeaker(Document bsonDocument){
        String id = bsonDocument.getInteger("_id").toString();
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
        String id = bsonDocument.getInteger("_id").toString();
        String text = bsonDocument.getString("text");
        Speaker speaker = idToSpeaker(bsonDocument.getInteger(id));
        int wp = bsonDocument.getInteger("wp");
        Date date = bsonDocument.getDate("datum");
        int protocolId = bsonDocument.getInteger("protocolid");

        return new SpeechMongo(id, text, speaker, wp, date, protocolId);

    }


    private Set<Integer> listToSet(List<Integer> listPeriods){
        listPeriods.sort(Comparator.naturalOrder()); // sorting list ascent order
        Set<Integer> periods = new LinkedHashSet<>();
        listPeriods.forEach(period -> {periods.add(period);});
        return periods;
    }


    private Speaker idToSpeaker(int id){
            try {
                return service.getSpeakers(new Document(), Filters.eq("id", id), null).getFirst();

            } catch (IndexOutOfBoundsException e) {
                throw new IndexOutOfBoundsException("none of speaker was founded with this id.");
            }
            }


}




