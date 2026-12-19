package onl.tesseract.srp.territory.domain.port.serverside;

import onl.tesseract.srp.territory.domain.model.campement.Campement;

import java.util.List;
import java.util.UUID;

public interface CampementRepository extends TerritoryRepository<Campement, UUID> {

    List<Campement> findAll();
}

