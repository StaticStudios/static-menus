package net.staticstudios.menus.button;

import net.kyori.adventure.text.Component;
import net.staticstudios.menus.menu.Menu;
import net.staticstudios.menus.viewer.MenuViewer;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CyclingButtonTest {
    private final MenuViewer viewer = mock(MenuViewer.class);
    private final Menu menu = mock(Menu.class);

    @Test
    public void rejectsInvalidSettingsAndMissingFrames() {
        assertThrows(IllegalArgumentException.class, () -> Button.cycling(0, 1, i -> Button.EMPTY));
        assertThrows(IllegalArgumentException.class, () -> Button.cycling(1, 0, i -> Button.EMPTY));
        assertThrows(NullPointerException.class, () -> Button.cycling(1, 1, null));
        Button cycle = Button.cycling(2, 1, i -> null);
        assertThrows(NullPointerException.class, () -> cycle.getItemRepresentation(viewer, menu));
    }

    @Test
    public void buildsEachFrameOnceAndWrapsAfterTheConfiguredNumberOfTicks() {
        List<Integer> created = new ArrayList<>();
        List<ItemStack> items = List.of(mock(ItemStack.class), mock(ItemStack.class), mock(ItemStack.class));
        Button cycle = Button.cycling(3, 2, index -> {
            created.add(index);
            Button frame = mock(Button.class);
            when(frame.getItemRepresentation(viewer, menu)).thenReturn(items.get(index));
            return frame;
        });

        assertFalse(cycle.tick());
        assertTrue(created.isEmpty());
        for (int index : List.of(0, 1, 2, 0)) {
            assertSame(items.get(index), cycle.getItemRepresentation(viewer, menu));
            assertFalse(cycle.tick());
            assertSame(items.get(index), cycle.getItemRepresentation(viewer, menu));
            assertTrue(cycle.tick());
        }
        assertEquals(List.of(0, 1, 2), created);
    }

    @Test
    public void forwardsClicksAndUpdatesOnlyToTheVisibleFrame() {
        Button first = mock(Button.class);
        Button second = mock(Button.class);
        when(first.tick()).thenReturn(true);
        Button cycle = Button.cycling(2, 2, index -> index == 0 ? first : second);
        cycle.getItemRepresentation(viewer, menu);
        cycle.invokeActions(Button.Action.LEFT_CLICK, menu, viewer);
        assertTrue(cycle.tick());
        verify(second, never()).tick();
        assertTrue(cycle.tick());
        cycle.getItemRepresentation(viewer, menu);
        cycle.invokeActions(Button.Action.RIGHT_CLICK, menu, viewer);
        assertFalse(cycle.tick());

        verify(first).invokeActions(Button.Action.LEFT_CLICK, menu, viewer);
        verify(second).invokeActions(Button.Action.RIGHT_CLICK, menu, viewer);
        verify(first, never()).invokeActions(Button.Action.RIGHT_CLICK, menu, viewer);
        verify(second, never()).invokeActions(Button.Action.LEFT_CLICK, menu, viewer);
    }

    @Test
    public void appliesNameAndLoreToExistingAndFutureFramesWithoutBuildingThemEarly() {
        List<Button> frames = new ArrayList<>();
        Button cycle = Button.cycling(2, 1, index -> {
            Button frame = mock(Button.class);
            frames.add(frame);
            return frame;
        });
        Component name = Component.text("Example");
        List<Component> lore = List.of(Component.text("Description"));
        cycle.getItemRepresentation(viewer, menu);
        cycle.setName(name);
        cycle.componentDescription(lore);
        assertEquals(1, frames.size());
        assertTrue(cycle.tick());
        cycle.getItemRepresentation(viewer, menu);
        assertEquals(2, frames.size());
        for (Button frame : frames) {
            verify(frame).setName(name);
            verify(frame).componentDescription(lore);
        }
    }

    @Test
    public void singleFrameOnlyRefreshesWhenTheFrameItselfChanges() {
        Button frame = mock(Button.class);
        when(frame.tick()).thenReturn(false, true, false);
        Button cycle = Button.cycling(1, 1, index -> frame);
        cycle.getItemRepresentation(viewer, menu);
        assertFalse(cycle.tick());
        assertTrue(cycle.tick());
        assertFalse(cycle.tick());
    }
}
