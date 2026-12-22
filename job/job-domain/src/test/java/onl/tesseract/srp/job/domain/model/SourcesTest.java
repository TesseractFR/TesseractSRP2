package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceName;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SourcesTest {

    private static final Material SAP = new Material("SEVE_COMMUNE", XPAmount.ZERO);
    private static final Material LOG = new Material("RONDIN_SOLIDE", XPAmount.ZERO);
    private static final Source SPRUCE_LOG = new Source(new SourceName("SPRUCE_LOG"), SourceType.BLOCK);
    private static final Source BIRCH_LOG = new Source(new SourceName("BIRCH_LOG"), SourceType.BLOCK);
    private static final Source OAK_LOG = new Source(new SourceName("OAK_LOG"), SourceType.BLOCK);
    private static final Sources SOURCES = new Sources(Map.of(
            SPRUCE_LOG, List.of(LOG, SAP), BIRCH_LOG, List.of(SAP), OAK_LOG, List.of(LOG)));

    @Test
    void findSourcesByMaterial_returnsEverySourceOfMaterial() {
        // when / then
        assertEquals(Set.of(SPRUCE_LOG, BIRCH_LOG), Set.copyOf(SOURCES.findSourcesByMaterial(SAP)));
    }

    @Test
    void findSourcesByMaterial_isEmptyForMaterialWithoutSource() {
        // when / then
        assertEquals(List.of(), SOURCES.findSourcesByMaterial(new Material("TITANE", XPAmount.ZERO)));
    }
}
