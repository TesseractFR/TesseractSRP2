package onl.tesseract.srp.job.domain.model.source;

import lombok.NonNull;

/**
 * Source de loot : un couple action + bloc ou mob.
 *
 * @param name ce qui est exploité (bloc ou mob)
 * @param type l'action
 */
public record Source(@NonNull SourceName name,
                     @NonNull SourceType type)
{}
