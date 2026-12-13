package bundestag.rest.api;

import bundestag.rest.api.factory.Factory;
import bundestag.rest.api.handler.RESTHandler;
import org.texttechnologylab.data.ParliamentService;


public class Main {
    public static void main (String[] args){
        Factory factory = new Factory();
        ParliamentService service = new ParliamentService(factory);
        factory.setService(service);
        new RESTHandler(service, 7070);

    }
}
