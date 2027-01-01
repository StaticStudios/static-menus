package net.staticstudios.menus.button;

import com.destroystokyo.paper.profile.PlayerProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ButtonItemModelTest {
    private static final NamespacedKey SHOP = new NamespacedKey("static", "menu/shop");

    @Test
    public void settingAModelLeavesTheOriginalBuilderUnchanged() {
        SimpleButtonBuilder base = Button.builder().simple().material(Material.EMERALD).name(Component.text("Shop"));
        ItemMeta custom = mock(ItemMeta.class);
        ItemMeta original = mock(ItemMeta.class);

        build(base.itemModel(SHOP), custom);
        build(base, original);

        verify(custom).setItemModel(SHOP);
        verify(original, never()).setItemModel(any());
    }

    @Test
    public void mutableSkullCanSetAndClearAModelWhileKeepingTheProfile() {
        PlayerProfile profile = mock(PlayerProfile.class);
        PlayerSkullButtonBuilder skull = Button.builder().mutableSkull().playerProfile(profile).name(Component.empty());
        SkullMeta custom = mock(SkullMeta.class);
        SkullMeta original = mock(SkullMeta.class);

        skull.itemModel(SHOP);
        build(skull, custom);
        skull.itemModel(null);
        build(skull, original);

        verify(custom).setItemModel(SHOP);
        verify(custom).setPlayerProfile(profile);
        verify(original, never()).setItemModel(any());
        verify(original).setPlayerProfile(profile);
    }

    private static void build(ButtonBuilder builder, ItemMeta meta) {
        try (MockedConstruction<ItemStack> ignored = mockConstruction(ItemStack.class, (stack, context) ->
                when(stack.editMeta(any())).thenAnswer(call -> {
                    Consumer<ItemMeta> edit = call.getArgument(0);
                    edit.accept(meta);
                    return true;
                }))) {
            builder.build();
        }
    }
}
