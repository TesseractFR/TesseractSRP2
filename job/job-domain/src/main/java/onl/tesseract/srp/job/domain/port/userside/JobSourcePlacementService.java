package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.world.SrpWorld;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.job.domain.model.source.Source;

/** Décide si un joueur peut poser un bloc, pour qu'il ne puisse pas reposer une source de métier et la recasser. */
public class JobSourcePlacementService {

    private final JobCatalogService jobCatalogService;

    public JobSourcePlacementService(JobCatalogService jobCatalogService) {
        this.jobCatalogService = jobCatalogService;
    }

    /**
     * Indique si un bloc peut être posé : une source de métier ne se pose pas dans un monde ressource, sauf une
     * culture, qui doit pousser avant de donner du butin.
     *
     * @param source    le bloc posé, vu comme une source
     * @param worldName le monde où il est posé
     * @param crop      {@code true} si le bloc est une culture
     * @return {@code true} si le bloc peut être posé
     */
    public boolean canPlaceSource(Source source, WorldName worldName, boolean crop) {
        return crop || !isResourceWorld(worldName) || jobCatalogService.findJobsBySource(source).isEmpty();
    }

    private static boolean isResourceWorld(WorldName worldName) {
        return SrpWorld.findByWorldName(worldName).filter(SrpWorld::isResourceWorld).isPresent();
    }
}
