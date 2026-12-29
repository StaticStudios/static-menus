package net.staticstudios.menus.button;

import net.kyori.adventure.text.Component;
import net.staticstudios.menus.menu.Menu;
import net.staticstudios.menus.viewer.MenuViewer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;

/** A menu-local cycle created by {@link Button#cycling}. */
public final class CyclingButton implements Button {
    private final Button[] frames;
    private final int ticksPerFrame;
    private final IntFunction<? extends Button> frameFactory;
    private int index;
    private int ticks;
    private @Nullable Component name;
    private @Nullable List<Component> description;

    protected CyclingButton(int frameCount, int ticksPerFrame, IntFunction<? extends Button> frameFactory) {
        if (frameCount < 1 || ticksPerFrame < 1) {
            throw new IllegalArgumentException("Frame count and ticks per frame must be positive");
        }
        this.frames = new Button[frameCount];
        this.ticksPerFrame = ticksPerFrame;
        this.frameFactory = Objects.requireNonNull(frameFactory, "frameFactory");
    }

    private Button currentFrame() {
        if (frames[index] == null) {
            Button frame = Objects.requireNonNull(frameFactory.apply(index), "Frame factory returned null");
            if (name != null) {
                frame.setName(name);
            }
            if (description != null) {
                frame.componentDescription(description);
            }
            frames[index] = frame;
        }
        return frames[index];
    }

    @Override
    public @Nullable ItemStack getItemRepresentation(MenuViewer viewer, Menu menu) {
        return currentFrame().getItemRepresentation(viewer, menu);
    }

    @Override
    public boolean tick() {
        if (frames[index] == null) {
            return false;
        }
        boolean changed = frames[index].tick();
        if (frames.length > 1 && ++ticks == ticksPerFrame) {
            ticks = 0;
            index = (index + 1) % frames.length;
            return true;
        }
        return changed;
    }

    @Override
    public void invokeActions(@NotNull Action action, @NotNull Menu menu, @NotNull MenuViewer viewer) {
        currentFrame().invokeActions(action, menu, viewer);
    }

    @Override
    public void setName(Component name) {
        this.name = name;
        for (Button frame : frames) {
            if (frame != null) {
                frame.setName(name);
            }
        }
    }

    @Override
    public void componentDescription(List<Component> description) {
        this.description = List.copyOf(description);
        for (Button frame : frames) {
            if (frame != null) {
                frame.componentDescription(this.description);
            }
        }
    }
}
