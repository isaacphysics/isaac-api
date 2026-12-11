package uk.ac.cam.cl.dtg.isaac.dos;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import uk.ac.cam.cl.dtg.isaac.dos.content.Content;
import uk.ac.cam.cl.dtg.isaac.dos.content.ContentBase;
import uk.ac.cam.cl.dtg.isaac.dos.content.DTOMapping;
import uk.ac.cam.cl.dtg.isaac.dos.content.Image;
import uk.ac.cam.cl.dtg.isaac.dos.content.JsonContentType;
import uk.ac.cam.cl.dtg.isaac.dto.IsaacImageCalloutDTO;

import java.util.List;
import java.util.Set;

/**
 * DO for image callouts.
 */
@DTOMapping(IsaacImageCalloutDTO.class)
@JsonContentType("isaacImageCallout")
public class IsaacImageCallout extends Content {

    protected Image image;

    @JsonCreator
    public IsaacImageCallout(
            @JsonProperty("id") final String id,
            @JsonProperty("title") final String title,
            @JsonProperty("subtitle") final String subtitle,
            @JsonProperty("type") final String type,
            @JsonProperty("author") final String author,
            @JsonProperty("encoding") final String encoding,
            @JsonProperty("canonicalSourceFile") final String canonicalSourceFile,
            @JsonProperty("layout") final String layout,
            @JsonProperty("children") final List<ContentBase> children,
            @JsonProperty("value") final String value,
            @JsonProperty("attribution") final String attribution,
            @JsonProperty("relatedContent") final List<String> relatedContent,
            @JsonProperty("version") final boolean published,
            @JsonProperty("tags") final Set<String> tags,
            @JsonProperty("level") final Integer level,
            @JsonProperty("image") final Image image) {
        super(id, title, subtitle, type, author, encoding, canonicalSourceFile, layout, children, value, attribution,
                relatedContent, published, tags, level);

        this.image = image;
    }

    /**
     * Default constructor required for Jackson.
     */
    public IsaacImageCallout() {}

    /**
     * Get the callout image.
     *
     * @return the image
     */
    public Image getImage() {
        return image;
    }

    /**
     * Set the image for the callout.
     *
     * @param image the image to set
     */
    public void setImage(final Image image) {
        this.image = image;
    }
}
