package controller.communication;

public class Choice {
    private final int id; 
    private final String value; 
    private final String description;
    private final boolean available;

    public Choice(int id, String value, String description, boolean available) {
        this.id = id;
        this.value = value;
        this.description = description;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public boolean isAvailable() {
        return available;
    }
}