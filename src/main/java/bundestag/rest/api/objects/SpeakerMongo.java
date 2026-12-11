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

    public String getID() {
        return this.id;
    }

    public String getName(){
        return this.name;
    }

    public String getFirstName(){
        return this.firstName;
    }

    public String getProfession(){
        return this.profession;
    }

    public Date getBirthday(){
        return this.birthday;
    }

    public Date getDateofDeath(){
        return this.dateofDeath;
    }

    public String getAcademicTitle(){
        return this.academicTitle;
    }

    public String getParty(){
        return this.party;
    }

    public Set<Integer> getPeriods(){
        return this.periods;
    }

    public List<Speech> getSpeeches(){
       if (!loadedSpeeches){
            this.speeches = service.getSpeeches(new Document(), Filters.eq("speaker", this.getID()), null);
            this.loadedSpeeches = true;
       }
       return this.speeches;
    }


    @Override
    public int compareTo(ParliamentObject other){
        return this.id.compareTo(other.getID());
    }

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

    @Override
    public String toString(){
        return "name: " + name+ " "+ "firstname: " + firstName + " " + "profession: " + profession + "birthday: " + birthday.toString() + " " + "Date of death: " +
                dateofDeath + " " + "academic title: " + academicTitle + " " + "party: " + party + " " + "periods: " + periods.toString() + " " + "speech: " + speeches.toString();
    }

}
