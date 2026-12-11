package bundestag.rest.api.objects;

import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentObject;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.text.ParseException;
import java.util.Date;

public class SpeechMongo implements Speech {
    private String id = "";
    private String text = "";
    private Speaker speaker;
    private int wp = 0;
    private Date date = null;
    private int protocolId = 0;

    public SpeechMongo(String id, String text, Speaker speaker, int wp, Date date, int protocolId){
        this.id = id;
        this.text = text;
        this.speaker = speaker;
        this.wp = wp;
        this.date = date;
        this.protocolId = protocolId;
    }
    @Override
    public String getID(){
        return this.id;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public Speaker getSpeaker(){
        return speaker;
    }

    @Override
    public int getWP(){
        return this.wp;
    }

    @Override
    public Date getDate() throws ParseException {
        return this.date;
    }

    @Override
    public int getProtocolID(){
        return this.protocolId;
    }

    @Override
    public int compareTo(ParliamentObject other){
        return this.id.compareTo(other.getID());
    }

    @Override
    public JSONObject toJSON(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", getID());
        jsonObject.put("text", getText());
        jsonObject.put("speaker_name", getSpeaker().getFirstName() + " " + getSpeaker().getName());
        jsonObject.put("speaker", getSpeaker().getID());
        jsonObject.put("wp", getWP());
        jsonObject.put("date", date.toString());
        jsonObject.put("protocol_id", getProtocolID());

        return jsonObject;
    }

    @Override
    public String toString(){
        return ("Text: "+ text + " " + "Speaker name: " + speaker.getFirstName() + " " +
                speaker.getName() + " " + "wp: " + wp + " " + "date: " + date.toString() + " " + "protocol id: " + protocolId);
    }

}
