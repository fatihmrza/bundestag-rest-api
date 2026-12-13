package bundestag.rest.api.objects;

import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentObject;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.text.ParseException;
import java.util.Date;

/**
 * Stores speech information and its speaker.
 * @author Fatih Mirza
 */
public class SpeechMongo implements Speech {
    private String id = "";
    private String text = "";
    private Speaker speaker;
    private int wp = 0;
    private Date date = null;
    private int protocolId = 0;

    /**
     * Creates a speech with the given information.
     * @param id speech ID
     * @param text speech content
     * @param speaker speaker of the speech
     * @param wp legislative period
     * @param date speech date
     * @param protocolId protocol ID
     */
    public SpeechMongo(String id, String text, Speaker speaker, int wp, Date date, int protocolId){
        this.id = id;
        this.text = text;
        this.speaker = speaker;
        this.wp = wp;
        this.date = date;
        this.protocolId = protocolId;
    }

    /**
     * Returns the speech ID.
     * @return the speech ID
     */
    @Override
    public String getID(){
        return this.id;
    }
    /**
     * Returns the speech content.
     * @return the speech content
     */
    @Override
    public String getText() {
        return text;
    }

    /**
     * Returns the speaker of the speech.
     * @return the speaker
     */
    @Override
    public Speaker getSpeaker(){
        return speaker;
    }

    /**
     * Returns the legislative period.
     * @return the legislative period
     */
    @Override
    public int getWP(){
        return this.wp;
    }

    /**
     * Returns the speech date.
     * @return the speech date
     * @throws ParseException declared by the Speech interface
     */
    @Override
    public Date getDate() throws ParseException {
        return this.date;
    }

    /**
     * Returns the protocol ID.
     * @return the protocol ID
     */
    @Override
    public int getProtocolID(){
        return this.protocolId;
    }

    /**
     * Compares this object with another object by ID.
     * @param other object to compare
     * @return a negative number, zero, or a positive number based on ID order
     */
    @Override
    public int compareTo(ParliamentObject other){
        return this.id.compareTo(other.getID());
    }

    /**
     * Converts the speech information and speaker ID to JSON.
     * @return the speech as a JSON object
     */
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

    /**
     * Returns the speech information as text.
     * @return the speech information
     */
    @Override
    public String toString(){
        return ("Text: "+ text + " " + "Speaker name: " + speaker.getFirstName() + " " +
                speaker.getName() + " " + "wp: " + wp + " " + "date: " + date.toString() + " " + "protocol id: " + protocolId);
    }

}
