package poly.edu.lab5.model;

public class Workshop {
    private String id;
    private String title;
    private String speaker;
    private String date;
    private int registeredCount;

    public Workshop() {
    }

    public Workshop(String id, String title, String speaker,
            String date, int registeredCount) {
        this.id = id;
        this.title = title;
        this.speaker = speaker;
        this.date = date;
        this.registeredCount = registeredCount;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSpeaker() {
        return speaker;
    }

    public void setSpeaker(String speaker) {
        this.speaker = speaker;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getRegisteredCount() {
        return registeredCount;
    }

    public void setRegisteredCount(int registeredCount) {
        this.registeredCount = registeredCount;
    }
}