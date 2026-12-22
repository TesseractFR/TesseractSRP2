package onl.tesseract.srp.mail.adapter.serverside.campement;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.port.serverside.CampementPort;
import onl.tesseract.srp.territory.domain.port.userside.campement.CampementService;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Retrouve le propriétaire d'un campement au moyen du service du module territory. */
@Component
public class CampementServiceCampementPort implements CampementPort {
    private final CampementService campementService;

    public CampementServiceCampementPort(CampementService campementService) {
        this.campementService = campementService;
    }

    /** Un joueur de confiance peut construire dans le campement, mais n'en est pas propriétaire. */
    @Override
    public boolean isInOwnCampement(PlayerId player, ChunkCoord chunkCoord) {
        return Optional.ofNullable(campementService.getByChunk(chunkCoord))
                .filter(campement -> campement.getOwnerID().equals(player.value()))
                .isPresent();
    }
}
