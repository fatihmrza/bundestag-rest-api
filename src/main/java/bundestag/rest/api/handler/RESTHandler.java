package bundestag.rest.api.handler;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.json.JSONArray;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.HttpMethod;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides REST routes for speakers and speeches with OpenAPI documentation.
 * @author Fatih Mirza
 */
public class RESTHandler {
    private ParliamentService service;

    /**
     * Registers the routes and starts the server.
     * @param service parliament service used for queries
     * @param port server port
     */
    public RESTHandler(ParliamentService service, int port){
        this.service = service;

        Javalin.create(config -> {
            config.registerPlugin(new OpenApiPlugin(openapi -> {}));
            config.registerPlugin(new SwaggerPlugin());

            config.routes.get("/speeches", ctx -> getSpeeches(ctx));
            config.routes.get("/speakers", ctx -> getSpeakers(ctx));
            config.routes.get("/speakers/{id}", ctx -> getSpeakersById(ctx));
            config.routes.get("/speeches/{id}", ctx -> getSpeechesById(ctx));
        }).start(port);

    }



    /**
     * Returns speakers as JSON with optional party and period filters.
     * @param ctx HTTP request and response context
     */
    @OpenApi(
            path = "/speakers",
            methods = HttpMethod.GET,
            summary = "Get Speakers by filtering options party and period",
            tags = {"Speakers"},
            queryParams = {
                    @OpenApiParam(
                            name = "party",
                            type = String.class,
                            description = "Party of speakers",
                            required = false
                    ),
                    @OpenApiParam(
                            name = "period",
                            type = Integer.class,
                            description = "Election period of speakers",
                            required = false
                    )
            },
            responses = {
                    @OpenApiResponse(
                            status = "200",
                            description = "Speakers listed."
                    ),
                    @OpenApiResponse(
                            status = "404",
                            description = "There is no speaker"
                    )
            }
    )
    private void getSpeakers(Context ctx){
        List<Bson> conditions = new ArrayList<>();
        String party = ctx.queryParam("party");
        String wp = ctx.queryParam("period");


        if (party != null){
            conditions.add(Filters.eq("partei", party));
        }
        if (wp != null){
            try{
                int period = Integer.parseInt(wp);
                conditions.add(Filters.eq("perioden", period));
            } catch (NumberFormatException e) {
                ctx.status(400).result("period must be a number");
                return;
            }
        }
        Bson filter = new Document();
        if (!conditions.isEmpty()) {
            filter = Filters.and(conditions);
        }
        List<Speaker> speakers = service.getSpeakers(new Document(), filter, null);
        if (speakers.isEmpty()){
            ctx.status(404).result("404 not found");
            return;
        }

        JSONArray jsonSpeakers = new JSONArray();
        speakers.forEach(speaker -> {jsonSpeakers.put(speaker.toJSON());});
        ctx.contentType("application/json; charset=UTF-8");
        ctx.result(jsonSpeakers.toString(2));



    }
    /**
     * Returns speeches as JSON with optional speaker, period and date filters.
     * Results are sorted by date.
     * @param ctx HTTP request and response context
     */
    @OpenApi(
            path = "/speeches",
            methods = HttpMethod.GET,
            summary = "Get speeches by filtering options speaker id, period and date timeline",
            tags = {"Speeches"},
            queryParams = {
                    @OpenApiParam(
                            name = "speakerId",
                            type = String.class,
                            description = "id of speaker",
                            required = false
                    ),
                    @OpenApiParam(
                            name = "period",
                            type = Integer.class,
                            description = "period of speech",
                            required = false
                    ),
                    @OpenApiParam(
                            name = "from",
                            type = String.class,
                            description = "starting point of date"
                    ),
                    @OpenApiParam(
                            name = "to",
                            type = String.class,
                            description = "end point of date"
                    )

            },
            responses = {
                    @OpenApiResponse(
                            status = "200",
                            description = "speeches are listed"
                    ),
                    @OpenApiResponse(
                            status = "404",
                            description = "There is no speech"
                    )
            }
    )
    private void getSpeeches(Context ctx){
        List<Bson> conditions = new ArrayList<>();
        String id = ctx.queryParam("speakerId");
        String period = ctx.queryParam("period");
        String from = ctx.queryParam("from");
        String to = ctx.queryParam("to");

        if (id != null){
            conditions.add(Filters.eq("speaker", id));
        }

        if (period != null){
            try{
                int intPeriod = Integer.parseInt(period);
                conditions.add(Filters.eq("wp", intPeriod));
            } catch (NumberFormatException e) {
                ctx.status(400).result("period must be a number");
                return;
            }
        }

        if ((from != null) && (to == null)){
            try{
                LocalDate startDate = LocalDate.parse(from);
                Bson filterFrom = Filters.gt("datum", startDate);
                conditions.add(filterFrom);
            } catch (DateTimeException e) {
                ctx.status(400).result("Dates must use yyyy-MM-dd format.");
                return;
            }
        }

        if ((from == null) && (to != null)){
            try{
                LocalDate endDate = LocalDate.parse(to);
                Bson filterTo = Filters.lt("datum", endDate);
                conditions.add(filterTo);
            } catch (DateTimeException e) {
                ctx.status(400).result("Dates must use yyyy-MM-dd format.");
                return;
            }
        }

        if ((from != null) && (to != null)){
            try{
                LocalDate startDate = LocalDate.parse(from);
                LocalDate endDate = LocalDate.parse(to);
                Bson filterFrom = Filters.gt("datum", startDate);
                Bson filterTo = Filters.lt("datum", endDate);
                conditions.add(Filters.and(filterFrom, filterTo));
            } catch (DateTimeException e){
                ctx.status(400).result("Dates must use yyyy-MM-dd format.");
                return;
            }
        }

        Bson filter = new Document();
        if (!conditions.isEmpty()){
            filter = Filters.and(conditions);
        }

        List<Speech> speeches = service.getSpeeches(new Document(), filter, Sorts.ascending("datum"));
        if (speeches.isEmpty()){
            ctx.status(404).result("404 not found");
            return;
        }
        JSONArray jsonSpeeches = new JSONArray();
        speeches.forEach(speech -> { jsonSpeeches.put(speech.toJSON()); });
        ctx.contentType("application/json; charset=UTF-8");
        ctx.result(jsonSpeeches.toString(2));
    }

    /**
     * Returns a speaker by ID, or status 404 if no speaker is found.
     * @param ctx HTTP request and response context
     */
    @OpenApi(
            path = "/speakers/{id}",
            methods = HttpMethod.GET,
            summary = "Get Speaker By Id",
            tags = {"Speakers"},
            pathParams = {
                    @OpenApiParam(
                            name = "id",
                            type = String.class,
                            required = true,
                            description = "Speaker ID"

                    )
    },
            responses = {
                    @OpenApiResponse(
                            status = "200",
                            description = "Speaker found"
                    ),
                    @OpenApiResponse(
                            status = "404",
                            description = "Speaker not found"
                    )
            }
    )
    private void getSpeakersById(Context ctx){

        String id = ctx.pathParam("id");


        List<Speaker> speakers = service.getSpeakers(new Document(), Filters.eq("_id", id), null);
        if (speakers.isEmpty()){
            ctx.status(404).result("Speaker not found"); // 404 not found.
            return;
        }
        ctx.contentType("application/json; charset=UTF-8");
        ctx.result(speakers.getFirst().toJSON().toString(2));

    }

    /**
     * Returns a speech by ID, or status 404 if no speech is found.
     * @param ctx HTTP request and response context
     */
    @OpenApi    (
            path = "/speeches/{id}",
            methods = HttpMethod.GET,
            description = "get speeches with id",
            tags = {"Speeches"},
            pathParams = {
                    @OpenApiParam(
                            name = "id",
                            type = String.class,
                            description = "id of speech",
                            required = true
                    )
            },
            responses = {
                    @OpenApiResponse(
                            status = "200",
                            description = "speeches are listed"
                    ),
                    @OpenApiResponse(
                            status = "404",
                            description = "there is no speech with this id"
                    )
            }
    )
    private void getSpeechesById(Context ctx){
        String id = ctx.pathParam("id");
        Bson filter = Filters.eq("_id", id);
        List<Speech> speeches = service.getSpeeches(new Document(), filter, null);
        if (speeches.isEmpty()){
            ctx.status(404).result("Speech not found");
            return;
        }
        ctx.contentType("application/json; charset=UTF-8");
        ctx.result(speeches.getFirst().toJSON().toString(2));
    }



}
