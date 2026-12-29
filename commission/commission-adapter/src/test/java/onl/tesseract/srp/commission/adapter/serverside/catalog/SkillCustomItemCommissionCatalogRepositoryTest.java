package onl.tesseract.srp.commission.adapter.serverside.catalog;

import onl.tesseract.srp.commission.adapter.serverside.yaml.CommissionCatalogConfig;
import onl.tesseract.srp.commission.adapter.serverside.yaml.CommissionRarityQuantity;
import onl.tesseract.srp.commission.adapter.serverside.yaml.YamlCommissionCatalogConfigRepository;
import onl.tesseract.srp.commission.domain.model.commission.CommissionCatalogItem;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.common.domain.model.ItemTag;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.customitem.domain.model.Rarity;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.skill.domain.model.recipe.Material;
import onl.tesseract.srp.skill.domain.model.recipe.Recipe;
import onl.tesseract.srp.skill.domain.model.recipe.RecipeComponent;
import onl.tesseract.srp.skill.domain.model.recipe.RecipeName;
import onl.tesseract.srp.skill.domain.model.recipe.Slot;
import onl.tesseract.srp.skill.domain.model.recipe.Tier;
import onl.tesseract.srp.skill.domain.model.skill.Skill;
import onl.tesseract.srp.skill.domain.model.skill.SkillName;
import onl.tesseract.srp.skill.domain.model.skill.SkillStructureName;
import onl.tesseract.srp.skill.domain.model.skill.SkillTier;
import onl.tesseract.srp.skill.domain.port.userside.SkillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SkillCustomItemCommissionCatalogRepositoryTest {

    private static final MaterialName TITANIUM = new MaterialName("TITANE");
    private static final MaterialName STONE = new MaterialName("STONE");

    private SkillService skillService;
    private CustomItemService customItemService;
    private CommissionCatalogConfig commissionCatalogConfig;
    private SkillCustomItemCommissionCatalogRepository catalogRepository;

    @BeforeEach
    void setUp() {
        skillService = mock();
        customItemService = mock();
        commissionCatalogConfig = mock();
        YamlCommissionCatalogConfigRepository catalogConfigRepository = mock();
        when(catalogConfigRepository.getCatalogConfig()).thenReturn(commissionCatalogConfig);
        catalogRepository = new SkillCustomItemCommissionCatalogRepository(skillService, customItemService, catalogConfigRepository);
        when(customItemService.hasMoneyValue(TITANIUM)).thenReturn(true);
        when(customItemService.hasMoneyValue(STONE)).thenReturn(true);
        when(commissionCatalogConfig.getRarityQuantity(Rarity.RARE)).thenReturn(new CommissionRarityQuantity(60, 50));
        when(commissionCatalogConfig.getRarityQuantity(Rarity.COMMON)).thenReturn(new CommissionRarityQuantity(300, 20));
        when(commissionCatalogConfig.getRarityWeight(Rarity.RARE)).thenReturn(20.0);
        when(commissionCatalogConfig.getRarityWeight(Rarity.COMMON)).thenReturn(100.0);
    }

    @Test
    void findCatalogItemsByType_usesTheRarityOfACustomItem() {
        // given
        when(commissionCatalogConfig.harvestTiers()).thenReturn(Map.of(TITANIUM, 2));
        when(customItemService.getCustomMaterial(TITANIUM))
                .thenReturn(new CustomMaterial(TITANIUM, new MaterialName("Titane"), new ItemTag("tesseract:titane"), Rarity.RARE));

        // when / then
        assertEquals(List.of(new CommissionCatalogItem(TITANIUM, 2, 20, new ItemQuantity(60), 50)),
                catalogRepository.findCatalogItemsByType(CommissionType.HARVEST));
    }

    @Test
    void findCatalogItemsByType_treatsAVanillaItemAsCommon() {
        // given
        when(commissionCatalogConfig.harvestTiers()).thenReturn(Map.of(STONE, 1));

        // when / then
        assertEquals(List.of(new CommissionCatalogItem(STONE, 1, 100, new ItemQuantity(300), 20)),
                catalogRepository.findCatalogItemsByType(CommissionType.HARVEST));
    }

    @Test
    void findCatalogItemsByType_ignoresAnItemWithoutValue() {
        // given
        when(commissionCatalogConfig.harvestTiers()).thenReturn(Map.of(TITANIUM, 1));
        when(customItemService.hasMoneyValue(TITANIUM)).thenReturn(false);

        // when / then
        assertEquals(List.of(), catalogRepository.findCatalogItemsByType(CommissionType.HARVEST));
    }

    @Test
    void findAllItemTiersByType_keepsTheLowestRecipeTierOfACraftedItem() {
        // given
        Skill masonry = createSkill(createRecipe(STONE, 1), createRecipe(TITANIUM, 2));
        Skill forge = createSkill(createRecipe(STONE, 3));
        when(skillService.findAllSkills()).thenReturn(List.of(masonry, forge));

        // when / then
        assertEquals(Map.of(STONE, 1, TITANIUM, 2), catalogRepository.findAllItemTiersByType(CommissionType.CRAFT));
    }

    @Test
    void getUnitValue_readsTheValueOfTheItemAtThisQuality() {
        // given
        when(customItemService.getMoneyValue(TITANIUM, Quality.GOOD)).thenReturn(MoneyValue.of(4));

        // when / then
        assertEquals(MoneyValue.of(4), catalogRepository.getUnitValue(TITANIUM, Quality.GOOD));
    }

    private static Skill createSkill(Recipe... recipes) {
        Map<Tier, SkillTier> tiers = Arrays.stream(recipes)
                .collect(Collectors.toMap(Recipe::tier, recipe -> new SkillTier(Map.of(1, recipe), Map.of(recipe.name().value(), recipe))));
        return new Skill(new SkillName("Forge"), new SkillStructureName("tesseract:forge"), tiers);
    }

    private static Recipe createRecipe(MaterialName result, int tier) {
        return new Recipe(new RecipeName(result.value()), new Slot(1), Map.of(), new RecipeComponent(1, new Material(result.value())),
                new Tier(tier), Duration.ofSeconds(30));
    }
}
