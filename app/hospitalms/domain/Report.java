package hospitalms.domain;

public class Report {
    private int id;
    private String title;
    private String content;
    private String generatedAt;

    public Report() {}
    public Report(int id, String title, String content, String generatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.generatedAt = generatedAt;
    }
    public Report(String title, String content, String generatedAt) {
        this.title = title;
        this.content = content;
        this.generatedAt = generatedAt;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(String generatedAt) { this.generatedAt = generatedAt; }
}
