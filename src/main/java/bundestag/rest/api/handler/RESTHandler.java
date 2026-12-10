package bundestag.rest.api.handler;
import com.mongodb.client.model.Filters;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.json.JSONArray;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RESTHandler {
    private ParliamentService service;

    public RESTHandler(ParliamentService service, int port){
        this.service = service;

        Javalin.create(config -> {
            config.routes.get("/speeches", ctx -> getSpeeches(ctx));
            config.routes.get("/speakers", ctx -> getSpeakers(ctx));
            config.routes.get("/speakers/{id}", ctx -> getSpeakersById(ctx));
            config.routes.get("/speeches/{id}", ctx -> getSpeechesById());
        }).start(port);

    }

    private void getSpeakers(Context ctx){
        List<Bson> conditions = new ArrayList<>();
        String party = ctx.pathParam("party");
        String wp = ctx.pathParam("period");


        if (party != null){
            conditions.add(Filters.eq("partei", party));
        }
        if (wp != null){
            try{
                int period = Integer.parseInt(wp);
                conditions.add(Filters.eq("wp", period));
            } catch (NumberFormatException e) {
                ctx.status(400).result("period must be a number");
            }
        }
        Bson filter = new Document();
        if (!conditions.isEmpty()) {
            filter = Filters.and(conditions);
        }
        List<Speaker> speakers = service.getSpeakers(new Document(), filter, null);
        JSONArray jsonSpeakers = new JSONArray();
        speakers.forEach(speaker -> {jsonSpeakers.put(speaker);});
        ctx.result(jsonSpeakers.toString());



    }

    private void getSpeeches(Context ctx){
        List<Bson> conditions = new ArrayList<>();
        String id = ctx.pathParam("id");
        String period = ctx.pathParam("period");
        String from = ctx.pathParam("from");
        String to = ctx.pathParam("to");

        if (id != null){
            try{
                int intId = Integer.parseInt(id);
                conditions.add(Filters.eq("id", intId));
            } catch (NumberFormatException e){
                ctx.status(404).result("id must be a number");

            }
        }

        if (period != null){
            try{
                int intPeriod = Integer.parseInt(period);
                conditions.add(Filters.eq("wp", intPeriod));
            } catch (NumberFormatException e) {
                ctx.status(404).result("period must be a number");
            }
        }

        if ((from != null) && (to != null)){
            try{
                Date startDate = LocalDate.parse()
            }
        }
        List<Speech> speeches = service.getSpeeches(new Document(), new Document(), null);
        JSONArray jsonSpeeches = new JSONArray();
        speeches.forEach(speech -> { jsonSpeeches.put(speech.toJSON()); });
        ctx.result(jsonSpeeches.toString());
    }

    private void getSpeakersById(Context ctx){
        int id; // to access id outside of try.
        try {
            id = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(400).result("ID must be a number."); // i learned that 400 is a status code of html which means bad request.
            return;
        }
        List<Speaker> speakers = service.getSpeakers(new Document(), Filters.eq("_id", id), null);
        if (speakers.isEmpty()){
            ctx.status(404).result("Speaker not found"); // 404 not found.
            return;
        }

        ctx.result(speakers.getFirst().toJSON().toString());

    }

    private void getSpeakerByParty(Context ctx){
        JSONArray jsonSpeakers = new JSONArray();
        String party = ctx.pathParam("party");
        if (party != null){
            if (party.isBlank()){
                ctx.status(400).result("The party cannot be empty.");
                return;
            }
        }
        Bson filter = Filters.eq("party", party);
        List<Speaker> speakers = service.getSpeakers(new Document(), filter, null);
        speakers.forEach(speaker -> jsonSpeakers.put(speaker.toJSON()));
        ctx.result(jsonSpeakers.toString());


    }

    private void


}
