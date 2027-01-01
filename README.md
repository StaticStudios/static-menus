# Static Menus
<p>
  <a href="https://repo.staticstudios.net/#/snapshots/net/staticstudios/menus">
    <img src="https://repo.staticstudios.net/api/badge/latest/snapshots/net/staticstudios/menus?color=9ec3ff&name=Maven">
  </a>
  <a href="https://github.com/StaticStudios/Static-Menus">
    <img src="https://img.shields.io/github/actions/workflow/status/StaticStudios/static-menus/publish.yml?branch=master&logo=github">
  </a>
</p>
Static Menus is a custom invenetory library made for Paper servers. 

## How to use it
To use the libray in your project you need to add the StaticStudios repository and declare the dependency.
Make sure to replace `VERSION_HERE` with the latest version available.

```gradle
repositories {
  maven {
      name =  "StaticStudios"
      url  = "https://repo.staticstudios.net/snapshots"
  }
}

dependencies {
  implementation "net.staticstudios:menus:VERSION_HERE"
}
```

## Button item models

Use `itemModel` on a simple or player head button to choose an icon from a resource pack. This example uses the item definition at `assets/static/items/menu/shop.json`.

```java
Button shop = Button.builder().simple()
        .material(Material.EMERALD)
        .itemModel(new NamespacedKey("static", "menu/shop"))
        .name("Shop")
        .build();
```

Omit `itemModel` or pass `null` to use the default model.

## Navigation buttons

Pass `NavigationOptions` to `StaticMenus.enable` to style the built-in Back, Previous page and Next page buttons. The original three-argument overload keeps the default arrows.

```java
NavigationOptions navigation = NavigationOptions.builder()
        .back((viewer, button) -> button
                .material(Material.PAPER)
                .itemModel(new NamespacedKey("static", "menu/back"))
                .name("<red>Go Back")
                .description("<gray>Return to the previous menu."))
        .previousPage((viewer, button) -> button
                .material(Material.PAPER)
                .itemModel(new NamespacedKey("static", "menu/previous")))
        .nextPage((viewer, button) -> button
                .material(Material.PAPER)
                .itemModel(new NamespacedKey("static", "menu/next")))
        .build();

StaticMenus.enable(this, MiniMessage.miniMessage(), MenuViewer::wrap, navigation);
```

Each callback receives a fresh mutable button builder with the default material and name. Leave it unchanged for viewers who need the default arrow, or omit a callback to keep that control unchanged for everyone. StaticMenus builds the item, handles clicks and hides controls when there is nowhere to navigate.

## Cycling buttons

Create a cycle when you build a viewer's menu. Supply the number of frames, how many ticks each one stays visible, and a function that builds a button for a zero-based index.

```java
List<Material> icons = List.of(Material.IRON_INGOT, Material.GOLD_INGOT, Material.DIAMOND);
Button preview = Button.cycling(icons.size(), 20, index -> Button.builder().simple()
        .material(icons.get(index))
        .name("Option " + (index + 1))
        .onClick(viewer -> viewer.sendMessage("Selected option " + (index + 1)))
        .build());
```

Each frame is built on first display and reused on later loops. Clicks and updates go to the visible frame. A cycle pauses on other pages and resumes when you return. Reusing one button in multiple slots keeps those slots in sync. Create separate cycles for independent viewers.

Menus call `tick()` once per visible button instance each tick. Returning `true` refreshes the slots showing that button. In paged menus, off-screen buttons no longer receive updates. Keep work that must run continuously outside the menu.
