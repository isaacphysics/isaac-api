package uk.ac.cam.cl.dtg.isaac.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import uk.ac.cam.cl.dtg.isaac.dos.content.JsonContentType;
import uk.ac.cam.cl.dtg.isaac.dto.content.ContentBaseDTO;
import uk.ac.cam.cl.dtg.isaac.dto.content.ContentDTO;
import uk.ac.cam.cl.dtg.isaac.dto.content.ContentSummaryDTO;
import uk.ac.cam.cl.dtg.isaac.dto.content.ImageDTO;

import java.util.List;
import java.util.Set;

/**
 * DTO for image callouts.
 */
@JsonContentType("isaacImageCallout")
public class IsaacImageCalloutDTO extends ContentDTO {
    private ImageDTO image;

    @JsonCreator
    public IsaacImageCalloutDTO(
            @JsonProperty("id") final String id,
            @JsonProperty("title") final String title,
            @JsonProperty("subtitle") final String subtitle,
            @JsonProperty("type") final String type,
            @JsonProperty("author") final String author,
            @JsonProperty("encoding") final String encoding,
            @JsonProperty("canonicalSourceFile") final String canonicalSourceFile,
            @JsonProperty("layout") final String layout,
            @JsonProperty("children") final List<ContentBaseDTO> children,
            @JsonProperty("value") final String value,
            @JsonProperty("attribution") final String attribution,
            @JsonProperty("relatedContent") final List<ContentSummaryDTO> relatedContent,
            @JsonProperty("version") final boolean published,
            @JsonProperty("tags") final Set<String> tags,
            @JsonProperty("level") final Integer level,
            @JsonProperty("image") final ImageDTO image) {
        super(id, title, subtitle, type, author, encoding, canonicalSourceFile, layout, children, value,
                attribution, relatedContent, published, tags, level);

        this.image = image;
    }

    /**
     * Default constructor required for Jackson.
     */
    public IsaacImageCalloutDTO() {

    }

    /**
     * Get the callout image.
     *
     * @return the image
     */
    public ImageDTO getImage() {
        return image;
    }

    /**
     * Set the image for the callout.
     *
     * @param image the image to set
     */
    public void setImage(final ImageDTO image) {
        this.image = image;
    }
}
