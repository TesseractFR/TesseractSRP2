package onl.tesseract.srp.job.domain.port.serverside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.job.domain.model.Material;

/**
 * Port de remise du butin des métiers.
 */
public interface JobRewardPort {
    /**
     * Fait tomber un item custom au sol, là où la source a été exploitée.
     *
     * @param material   le matériau custom de l'item
     * @param quality    la qualité de l'item
     * @param coordinate la position où il tombe
     */
    void dropItem(@NonNull Material material, @NonNull Quality quality, @NonNull Coordinate coordinate);

}
