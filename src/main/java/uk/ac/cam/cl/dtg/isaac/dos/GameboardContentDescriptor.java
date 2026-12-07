package uk.ac.cam.cl.dtg.isaac.dos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({"context"})
public class GameboardContentDescriptor {
    private String id;
    private String contentType;

    // Empty constructor necessary fot mappers
    public GameboardContentDescriptor() {
    }

    public GameboardContentDescriptor(String id, String contentType) {
        this.id = id;
        this.contentType = contentType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    @Override
    public String toString() {
        return "GameboardContentDescriptor[" +
                "id='" + id + '\'' +
                ", contentType='" + contentType + '\'' +
                ']';
    }
}
