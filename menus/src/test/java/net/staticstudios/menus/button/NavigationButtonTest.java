package net.staticstudios.menus.button;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.staticstudios.menus.StaticMenus;
import net.staticstudios.menus.history.MenuHistory;
import net.staticstudios.menus.menu.Menu;
import net.staticstudios.menus.menu.PagedMenu;
import net.staticstudios.menus.options.MenuOptions;
import net.staticstudios.menus.options.NavigationOptions;
import net.staticstudios.menus.viewer.MenuViewer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class NavigationButtonTest {
    private final MiniMessage messages = MiniMessage.miniMessage();
    private final MenuViewer viewer = mock(MenuViewer.class);
    private final MenuHistory history = new MenuHistory();

    @Test
    public void backCanUseAPackWithoutChangingAnotherViewersArrowOrHistory() {
        MenuViewer other = mock(MenuViewer.class);
        Menu parent = mock(Menu.class);
        Menu menu = mock(Menu.class);
        when(parent.getOptions()).thenReturn(new MenuOptions());
        history.push(parent);
        history.push(menu);

        NamespacedKey model = new NamespacedKey("static", "menu/back");
        NavigationOptions.Builder builder = NavigationOptions.builder().back((player, button) -> {
            if (player == viewer) {
                button.material(Material.PAPER).itemModel(model).name("Return").description("Go to the parent menu");
            }
        });
        NavigationOptions options = builder.build();
        builder.back((player, button) -> button.name("Changed"));

        try (MockedStatic<StaticMenus> menus = mockStatic(StaticMenus.class);
             MockedConstruction<ItemStack> ignored = mockItems()) {
            menus.when(StaticMenus::getMiniMessage).thenReturn(messages);
            menus.when(StaticMenus::getNavigationOptions).thenReturn(options);
            menus.when(() -> StaticMenus.getHistory(viewer)).thenReturn(history);
            menus.when(() -> StaticMenus.getHistory(other)).thenReturn(history);

            ItemStack custom = Button.BACK.getItemRepresentation(viewer, menu);
            assertEquals(Material.PAPER, custom.getType());
            verify(custom.getItemMeta()).setItemModel(model);
            verify(custom.getItemMeta()).displayName(Component.text("Return"));
            verify(custom.getItemMeta()).lore(List.of(Component.text("Go to the parent menu")));

            ItemStack original = Button.BACK.getItemRepresentation(other, menu);
            assertEquals(Material.ARROW, original.getType());
            verify(original.getItemMeta()).displayName(messages.deserialize("<red>Go Back"));
            verify(original.getItemMeta(), never()).setItemModel(any());
            verify(original.getItemMeta()).addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);

            Button.BACK.invokeActions(Button.Action.LEFT_CLICK, menu, viewer);
            assertSame(parent, history.peek());
            verify(parent).open(false, false);
        }
    }

    @Test
    public void pagesOnlyStyleVisibleArrowsAndKeepTheirActions() {
        NavigationOptions options = NavigationOptions.builder()
                .back((player, button) -> { throw new AssertionError("Back should be hidden"); })
                .nextPage((player, button) -> button.material(Material.GOLD_INGOT))
                .previousPage((player, button) -> button.material(Material.IRON_INGOT))
                .build();
        Component title = Component.text("Pages");
        Inventory inventory = mock(Inventory.class);
        when(inventory.getSize()).thenReturn(9);
        PagedMenu menu = new PagedMenu("pages", viewer, title, Map.of(), """
                P###R###N
                """.strip(), 'R', Button.EMPTY, false, List.of(Button.EMPTY, Button.EMPTY), Map.of(), new MenuOptions());
        history.push(menu);

        try (MockedStatic<StaticMenus> menus = mockStatic(StaticMenus.class);
             MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class);
             MockedConstruction<ItemStack> items = mockItems()) {
            menus.when(StaticMenus::getMiniMessage).thenReturn(messages);
            menus.when(StaticMenus::getNavigationOptions).thenReturn(options);
            menus.when(() -> StaticMenus.getHistory(viewer)).thenReturn(history);
            bukkit.when(() -> Bukkit.createInventory(menu, 9, title)).thenReturn(inventory);

            menu.getInventory();
            assertEquals(1, items.constructed().size());
            ItemStack next = items.constructed().getFirst();
            assertEquals(Material.GOLD_INGOT, next.getType());
            verify(next.getItemMeta()).displayName(messages.deserialize("<yellow>Next page"));
            verify(inventory).setItem(8, next);

            menu.getButton(8).invokeActions(Button.Action.LEFT_CLICK, menu, viewer);
            assertEquals(1, menu.getPage());
            assertEquals(2, items.constructed().size());
            ItemStack previous = items.constructed().getLast();
            assertEquals(Material.IRON_INGOT, previous.getType());
            verify(previous.getItemMeta()).displayName(messages.deserialize("<yellow>Previous page"));
            verify(inventory).setItem(0, previous);

            menu.getButton(0).invokeActions(Button.Action.LEFT_CLICK, menu, viewer);
            assertEquals(0, menu.getPage());
            assertEquals(Material.GOLD_INGOT, items.constructed().getLast().getType());
        }
    }

    @Test
    public void registryKeepsTheThreeNavigationButtonsDistinct() {
        assertSame(Button.BACK, ButtonRegistry.getButton("back:button"));
        assertSame(Button.NEXT_PAGE, ButtonRegistry.getButton("next:page"));
        assertSame(Button.PREVIOUS_PAGE, ButtonRegistry.getButton("previous:page"));
    }

    private static MockedConstruction<ItemStack> mockItems() {
        return mockConstruction(ItemStack.class, (item, context) -> {
            ItemMeta meta = mock(ItemMeta.class);
            when(item.getType()).thenReturn((Material) context.arguments().getFirst());
            when(item.getItemMeta()).thenReturn(meta);
            when(item.editMeta(any())).thenAnswer(call -> {
                Consumer<ItemMeta> edit = call.getArgument(0);
                edit.accept(meta);
                return true;
            });
        });
    }
}
