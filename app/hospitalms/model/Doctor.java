package hospitalms.model;

public class Doctor {
    private int id;
    private String name;
    private String gender;
    private String specialization;
    private String phone;
    public Doctor() {}
    public Doctor(int id, String name, String gender, String specialization, String phone) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.specialization = specialization;
        this.phone = phone;
    }
    public Doctor(String name, String gender, String specialization, String phone) {
        this.name = name;
        this.gender = gender;
        this.specialization = specialization;
        this.phone = phone;
    }
    public int getId() { 
        return id; 
    }
    public void setId(int id) { 
        this.id = id; 
    }

    public String getName() { 
        return name; 
    }
    public void setName(String name) { 
        this.name = name;
    }
    public String getGender() { 
        return gender; 
    }
    public void setGender(String gender) { 
        this.gender = gender;
    }
    public String getSpecialization() { 
        return specialization; 
    }
    public void setSpecialization(String specialization) { 
        this.specialization = specialization;
    }
    public String getPhone() { 
        return phone; 
    }
    public void setPhone(String phone) { 
        this.phone = phone; 
    }
}