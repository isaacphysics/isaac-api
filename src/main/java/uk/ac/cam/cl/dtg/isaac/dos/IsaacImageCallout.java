package uk.ac.cam.cl.dtg.isaac.dos;

import uk.ac.cam.cl.dtg.isaac.dos.content.Content;
import uk.ac.cam.cl.dtg.isaac.dos.content.DTOMapping;
import uk.ac.cam.cl.dtg.isaac.dos.content.Image;
import uk.ac.cam.cl.dtg.isaac.dos.content.JsonContentType;
import uk.ac.cam.cl.dtg.isaac.dto.IsaacImageCalloutDTO;

/**
 * DO for image callouts.
 */
@DTOMapping(IsaacImageCalloutDTO.class)
@JsonContentType("isaacImageCallout")
public class IsaacImageCallout extends Content {
    protected Image image;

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
