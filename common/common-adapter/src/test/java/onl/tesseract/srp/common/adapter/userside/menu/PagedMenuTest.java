package onl.tesseract.srp.common.adapter.userside.menu;

import net.kyori.adventure.text.Component;
import onl.tesseract.lib.itembuilder.CustomHeadItemBuilder;
import onl.tesseract.lib.menu.AButton;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PagedMenuTest {
    private final Inventory topInventory = mock(Inventory.class);
    private final Inventory bottomInventory = mock(Inventory.class);
    private final TestMenu menu = new TestMenu(topInventory);

    /** {@link Menu} crée ses têtes de joueur au chargement de la classe, ce qui demande un serveur démarré. */
    @BeforeAll
    static void loadMenuWithoutServer() throws ClassNotFoundException {
        try (MockedConstruction<CustomHeadItemBuilder> ignored = mockConstruction(CustomHeadItemBuilder.class)) {
            Class.forName(Menu.class.getName());
        }
    }

    @Test
    void onClick_emptySlotOfMenu_cancelsClick() {
        InventoryClickEvent event = clickEvent(topInventory, topInventory);

        menu.onClick(event);

        verify(event).setCancelled(true);
    }

    @Test
    void onClick_playerInventory_cancelsClick() {
        InventoryClickEvent event = clickEvent(topInventory, bottomInventory);

        menu.onClick(event);

        verify(event).setCancelled(true);
    }

    @Test
    void onClick_otherMenu_doesNotCancelClick() {
        Inventory otherInventory = mock(Inventory.class);
        InventoryClickEvent event = clickEvent(otherInventory, otherInventory);

        menu.onClick(event);

        verify(event, never()).setCancelled(anyBoolean());
    }

    @Test
    void onClick_button_schedulesButtonOnce() {
        TaskScheduler scheduler = mock(TaskScheduler.class);
        ServiceContainer.getInstance().registerService(TaskScheduler.class, scheduler);
        menu.getButtons().put(3, mock(AButton.class));
        InventoryClickEvent event = clickEvent(topInventory, topInventory);
        when(event.getSlot()).thenReturn(3);
        ItemStack icon = mock(ItemStack.class);
        when(event.getCurrentItem()).thenReturn(icon);

        menu.onClick(event);

        verify(scheduler, times(1)).runLater(any(), any());
    }

    @Test
    void onDrag_openMenu_cancelsDrag() {
        InventoryDragEvent event = mock(InventoryDragEvent.class);
        when(event.getInventory()).thenReturn(topInventory);

        menu.onDrag(event);

        verify(event).setCancelled(true);
    }

    /** Bukkit ne lit que les méthodes annotées : une redéfinition sans {@link EventHandler} ne serait jamais appelée. */
    @Test
    void eventHandlers_areRegisteredOnceByEvent() {
        assertEquals(1, countHandlers(InventoryClickEvent.class));
        assertEquals(1, countHandlers(InventoryDragEvent.class));
    }

    private static long countHandlers(Class<?> eventClass) {
        return Arrays.stream(TestMenu.class.getMethods())
                .filter(method -> method.isAnnotationPresent(EventHandler.class))
                .filter(method -> method.getParameterTypes()[0] == eventClass)
                .count();
    }

    private static InventoryClickEvent clickEvent(Inventory openInventory, Inventory clickedInventory) {
        InventoryClickEvent event = mock(InventoryClickEvent.class);
        when(event.getInventory()).thenReturn(openInventory);
        when(event.getClickedInventory()).thenReturn(clickedInventory);
        return event;
    }

    private static final class TestMenu extends PagedMenu {
        private TestMenu(Inventory topInventory) {
            super(Component.text("Menu"), null);
            view = mock(InventoryView.class);
            when(view.getTopInventory()).thenReturn(topInventory);
        }

        @Override
        protected List<PagedMenuEntry> createEntries(Player viewer) {
            return List.of();
        }

        @Override
        protected void placeButtonRow(Player viewer) {
            // Aucun bouton : les tests ne portent que sur les clics.
        }
    }
}
