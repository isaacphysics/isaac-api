package uk.ac.cam.cl.dtg.isaac.dto;

import uk.ac.cam.cl.dtg.isaac.dos.content.JsonContentType;
import uk.ac.cam.cl.dtg.isaac.dto.content.ContentDTO;
import uk.ac.cam.cl.dtg.isaac.dto.content.ImageDTO;


/**
 * DTO for image callouts.
 */
@JsonContentType("isaacImageCallout")
public class IsaacImageCalloutDTO extends ContentDTO {
    private ImageDTO image;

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
