package bundestag.rest.api.objects;


import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.json.JSONArray;
import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentObject;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import javax.print.Doc;
import java.util.*;

/**
 * Stores speaker information and loads the speaker's speeches.
 * @author Fatih Mirza
 */
public class SpeakerMongo implements Speaker {
    private String id = "";
    private String name = "";
    private String firstName = "";
    private String profession = "";
    private Date birthday = null;
    private Date dateofDeath = null;
    private String academicTitle = "";
    private String party = "";
    private Set<Integer> periods = new LinkedHashSet<>();
    private List<Speech> speeches = new ArrayList<>();
    private ParliamentService service;
    private boolean loadedSpeeches = false;

    /**
     * Creates a speaker with the given information.
     * @param id speaker ID
     * @param name last name
     * @param firstName first name
     * @param profession profession
     * @param birthday date of birth
     * @param dateofDeath date of death, or null
     * @param academicTitle academic title
     * @param party party name
     * @param periods legislative periods
     * @param service service used to load speeches
     */
    public SpeakerMongo(String id, String name, String firstName, String profession, Date birthday, Date dateofDeath, String academicTitle, String party,
                         Set<Integer> periods, ParliamentService service){
        this.id = id;
        this.name = name;
        this.firstName = firstName;
        this.profession = profession;
        this.birthday = birthday;
        this.dateofDeath = dateofDeath;
        this.academicTitle = academicTitle;
        this.party = party;
        this.periods = periods;
        this.service = service;
    }
    /**
     * Returns the speaker ID.
     * @return the speaker ID
     */
    public String getID() {
        return this.id;
    }

    /**
     * Returns the last name.
     * @return the last name
     */
    public String getName(){
        return this.name;
    }

    /**
     * Returns the first name.
     * @return the first name
     */
    public String getFirstName(){
        return this.firstName;
    }

    /**
     * Returns the profession.
     * @return the profession
     */
    public String getProfession(){
        return this.profession;
    }

    /**
     * Returns the date of birth.
     * @return the date of birth, or null
     */
    public Date getBirthday(){
        return this.birthday;
    }

    /**
     * Returns the date of death.
     * @return the date of death, or null
     */
    public Date getDateofDeath(){
        return this.dateofDeath;
    }

    /**
     * Returns the academic title.
     * @return the academic title
     */
    public String getAcademicTitle(){
        return this.academicTitle;
    }

    /**
     * Returns the party name.
     * @return the party name
     */

    public String getParty(){
        return this.party;
    }

    /**
     * Returns the legislative periods.
     * @return the legislative periods
     */
    public Set<Integer> getPeriods(){
        return this.periods;
    }

    /**
     * Loads the speeches on the first call and keeps them for later calls.
     * @return the speaker's speeches
     */
    public List<Speech> getSpeeches(){
       if (!loadedSpeeches){
            this.speeches = service.getSpeeches(new Document(), Filters.eq("speaker", this.getID()), null);
            this.loadedSpeeches = true;
       }
       return this.speeches;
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
     * Converts the speaker information and speech IDs to JSON.
     * @return the speaker as a JSON object
     */
    @Override
    public JSONObject toJSON(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", this.getID());
        jsonObject.put("name", this.getName());
        jsonObject.put("firstname", this.getFirstName());
        jsonObject.put("profession", this.getProfession());
        jsonObject.put("birthday", this.getBirthday());
        jsonObject.put("date_of_death", this.getDateofDeath());
        jsonObject.put("academic_title", this.getAcademicTitle());
        jsonObject.put("party", this.getParty());
        jsonObject.put("periods", this.getPeriods());
        JSONArray jsonArray = new JSONArray();
        for (Speech speech : this.getSpeeches()){
            jsonArray.put(speech.getID());
        }
        jsonObject.put("speeches", jsonArray);
        return jsonObject;
    }

    /**
     * Returns the speaker information as text.
     * @return the speaker information
     */
    @Override
    public String toString(){
        return "name: " + name+ " "+ "firstname: " + firstName + " " + "profession: " + profession + "birthday: " + birthday.toString() + " " + "Date of death: " +
                dateofDeath + " " + "academic title: " + academicTitle + " " + "party: " + party + " " + "periods: " + periods.toString() + " " + "speech: " + speeches.toString();
    }

}
