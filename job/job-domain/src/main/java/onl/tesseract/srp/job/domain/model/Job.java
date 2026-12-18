package onl.tesseract.srp.job.domain.model;

import lombok.Builder;
import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.job.domain.model.talent.Talents;

@Builder
public record Job(
        JobName jobName,
        JobDisplayName jobDisplayName,
        @NonNull MaterialName icon,
        Talents talents,
        Sources sources,
        Products products
) {



    public record JobDisplayName(String value){

    }


}
