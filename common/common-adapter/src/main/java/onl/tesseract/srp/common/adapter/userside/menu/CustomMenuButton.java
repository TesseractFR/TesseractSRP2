package onl.tesseract.srp.common.adapter.userside.menu;

import onl.tesseract.srp.common.domain.model.ItemTag;

public enum CustomMenuButton {
    MENU_MENU_BUTTON("menu_menu_button"),
    MENU_RETURN_BUTTON("menu_return_button"),
    MENU_UP_ARROW_BUTTON("menu_up_arrow_button"),
    MENU_DOWN_ARROW_BUTTON("menu_down_arrow_button"),
    MENU_RIGHT_ARROW_BUTTON("menu_right_arrow_button"),
    MENU_LEFT_ARROW_BUTTON("menu_left_arrow_button"),
    MENU_BACK_ARROW_BUTTON("menu_back_arrow_button"),
    MENU_CLOSE2_BUTTON("menu_close2_button"),
    MENU_QUANTITY_BUTTON("menu_quantity_button"),
    MENU_MIN_BUTTON("menu_min_button"),
    MENU_MAX_BUTTON("menu_max_button"),
    MENU_MINUS_1_BUTTON("menu_minus_1_button"),
    MENU_MINUS_5_BUTTON("menu_minus_5_button"),
    MENU_PLUS_1_BUTTON("menu_plus_1_button"),
    MENU_PLUS_5_BUTTON("menu_plus_5_button"),
    MENU_RECIPE_BOOK_BUTTON("menu_recipe_book_button"),
    MENU_STRUCTURE_INFO_BUTTON("menu_structure_info_button"),
    MENU_INFORMATION_BUTTON("menu_information_button"),
    MENU_CONTRACT_SCROLL_BUTTON("contract_scroll"),
    MAIL_CLOSED_ENVELOPE("mail_closed_envelope"),
    MAIL_OPENED_ENVELOPE("mail_opened_envelope"),
    JOB_MENU_UP_BUTTON("job_menu_up_button"),
    JOB_MENU_DOWN_BUTTON("job_menu_down_button"),
    JOB_MENU_LEFT_BUTTON("job_menu_left_button"),
    JOB_MENU_RIGHT_BUTTON("job_menu_right_button"),
    JOB_MENU_INFORMATION_BUTTON("job_menu_information_button"),
    JOB_MENU_BACK_BUTTON("job_menu_back_button"),
    JOB_MENU_CLOSE_BUTTON("job_menu_close_button"),
    JOB_TREE_ROOT("job_tree_root"),
    JOB_BONUS_QUALITY("job_bonus_quality"),
    JOB_BONUS_LOOT_CHANCE("job_bonus_loot_chance"),
    JOB_BONUS_MONEY("job_bonus_money"),
    JOB_BONUS_XP("job_bonus_xp"),
    JOB_TREE_ARROW_TOP_RIGHT("job_tree_arrow_top_right"),
    JOB_TREE_ARROW_TOP_LEFT("job_tree_arrow_top_left"),
    JOB_TREE_ARROW_HORIZONTAL("job_tree_arrow_horizontal"),
    JOB_TREE_ARROW_VERTICAL("job_tree_arrow_vertical"),
    JOB_TREE_ARROW_T("job_tree_arrow_t"),
    JOB_TREE_ARROW_CROSS("job_tree_arrow_cross"),
    JOB_TREE_ARROW_REVERSED_T("job_tree_arrow_reversed_t"),
    JOB_TREE_ARROW_RIGHT_T("job_tree_arrow_right_t"),
    JOB_TREE_ARROW_LEFT_T("job_tree_arrow_left_t")
    ;
    private final static String TESSERACT_BASE = "tesseract:";
    private final ItemTag itemTag;

    CustomMenuButton(String itemTag) {
        this.itemTag = new ItemTag(TESSERACT_BASE + itemTag);
    }

    public ItemTag getItemTag() {
        return itemTag;
    }
}