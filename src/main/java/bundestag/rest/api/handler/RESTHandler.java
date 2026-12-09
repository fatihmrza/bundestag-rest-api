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

import java.util.List;

public class RESTHandler {
    private ParliamentService service;

    public RESTHandler(ParliamentService service, int port){
        this.service = service;

        Javalin.create(config -> {
            config.routes.get("/speeches", ctx -> getSpeeches(ctx));
            config.routes.get("/speakers", ctx -> getSpeakers(ctx));
            config.routes.get("/speakers/{id}", ctx -> getSpeakersById(ctx));
            config.routes.get("/speakers", ctx -> getSpeakerByParty(ctx));
        }).start(port);

    }

    private void getSpeakers(Context ctx){
        List<Speaker> speakers = service.getSpeakers(new Document(), new Document(), null); // to getting all speakers
        JSONArray jsonSpeaker = new JSONArray();
        speakers.forEach(speaker -> {jsonSpeaker.put(speaker.toJSON());});
        ctx.result(jsonSpeaker.toString());

    }

    private void getSpeeches(Context ctx){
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
