package com.example.matchacafe.data;

import com.example.matchacafe.data.entity.CategoryEntity;
import com.example.matchacafe.data.entity.MenuItemEntity;

import java.util.ArrayList;
import java.util.List;

public class SeedData {

    public static void seedIfEmpty(AppDatabase db) {
        if (db.categoryDao().count() > 0) return;

        // Categories
        CategoryEntity hot = new CategoryEntity();
        hot.name = "Hot Drinks";
        hot.description = "Warm and cozy matcha drinks";

        CategoryEntity cold = new CategoryEntity();
        cold.name = "Cold Drinks";
        cold.description = "Iced matcha drinks and refreshers";

        CategoryEntity pastries = new CategoryEntity();
        pastries.name = "Pastries";
        pastries.description = "Cakes, cookies, and baked treats";

        CategoryEntity iceCream = new CategoryEntity();
        iceCream.name = "Ice Cream";
        iceCream.description = "Matcha soft serve and frozen treats";

        long hotId = db.categoryDao().insert(hot);
        long coldId = db.categoryDao().insert(cold);
        long pastriesId = db.categoryDao().insert(pastries);
        long iceCreamId = db.categoryDao().insert(iceCream);

        // Menu Items
        List<MenuItemEntity> items = new ArrayList<>();

        // Hot Drinks
        items.add(item(hotId, "Classic Matcha Latte", "Ceremonial-grade matcha whisked with steamed milk.", 5.50, "matcha", false));
        items.add(item(hotId, "Vanilla Cloud Matcha", "Sweet vanilla foam over a smooth matcha latte.", 6.25, "vanilla_cloud_matcha", false));
        items.add(item(hotId, "Hojicha-Matcha Latte", "Toasty hojicha meets vibrant matcha for a roasted-nutty, mellow drink with a soft green finish.", 5.75, "hojicha_matcha_latte", false));
        items.add(item(hotId, "Matcha Honey Ginger Tea","Comforting matcha steeped with ginger and a drizzle of honey—warming, soothing, and gently spicy.", 5.25, "matcha_honey_ginger_latte", false ));
        items.add(item(hotId, "Matcha Hot Chocolate","Creamy white hot chocolate swirled with matcha for a rich, cozy cup that tastes like a sweet matcha hug.", 6.00, "matcha_hot_chocolate", false ));

        // Cold Drinks
        items.add(item(coldId, "Strawberry Iced Matcha", "Fresh strawberry puree layered with iced matcha.", 6.50, "coldmatcha", false));
        items.add(item(coldId, "Iced Matcha Float", "Cold matcha over ice topped with a scoop of vanilla ice cream for a creamy, dreamy float.", 7.25, "iced_matcha_float", false));
        items.add(item(coldId, "Matcha Bubble Tea", "Iced matcha latte with chewy tapioca pearls, shaken to perfection for a fun, bouncy sip.", 6.75, "matcha_bubble_tea", false));
        items.add(item(coldId, "Matcha Soda", "Sparkling water infused with matcha syrup and a squeeze of lime for a fizzy, refreshing twist.", 5.50, "matcha_soda", false));
        items.add(item(coldId, "Yuzu Matcha Lemonade", "Tangy yuzu lemonade mixed with matcha for a bright, citrusy pick-me-up.", 6.25, "yuzu_matcha_lemonade", false));
        items.add(item(coldId, "Blueberry Matcha Latte", "Iced matcha with blueberry syrup and milk, creating a beautiful purple-green gradient.", 6.50, "blueberry_matcha_latte", false));

        // Pastries
        items.add(item(pastriesId, "Matcha Cookies", "Soft-baked cookies infused with matcha powder.", 4.25, "matcha_cookies", false));
        items.add(item(pastriesId, "Matcha Tiramisu", "Creamy tiramisu with matcha dusting.", 6.25, "matcha_tiramisu", false));
        items.add(item(pastriesId, "Strawberry Matcha Cheesecake", "Creamy matcha cheesecake swirled with strawberry sauce on a buttery graham crust.", 8.00, "pastry", false));
        items.add(item(pastriesId, "Matcha Croissant", "Flaky, buttery croissant with a delicate matcha flavor baked right into the layers.", 5.25, "matcha_croissant", false));
        items.add(item(pastriesId, "Matcha Mochi Donuts", "Chewy ring-shaped mochi donuts glazed with sweet matcha icing and sprinkles.", 6.00, "matcha_mochi_donuts", false));


        // Ice Cream
        items.add(item(iceCreamId, "Matcha Soft Serve", "Silky smooth matcha soft serve.", 5.50, "icecream", false));
        items.add(item(iceCreamId, "Strawberry-Matcha Swirl Cone", "Matcha and strawberry soft serve twisted together in a crispy waffle cone.", 6.25, "strawberry_matcha_swirl_cone", false));
        items.add(item(iceCreamId, "Matcha Affogato", "Soft serve with espresso pour-over.", 6.75, "matcha_affogato", false));
        items.add(item(iceCreamId, "Matcha Sundae", "Matcha ice cream topped with mochi, red bean, whipped cream, and a cherry on top.", 8.50, "matcha_sundae", false));
        items.add(item(iceCreamId, "Matcha Mochi Ice Cream", "Three matcha ice cream balls wrapped in soft, chewy mochi for a perfect bite-sized treat.", 6.75, "matcha_mochi_ice_cream", false));

        db.menuItemDao().upsertAll(items);
    }

    private static MenuItemEntity item(long categoryId, String name, String desc, double price, String imageName, boolean isCustom) {
        MenuItemEntity m = new MenuItemEntity();
        m.categoryId = categoryId;
        m.name = name;
        m.description = desc;
        m.price = price;
        m.imageName = imageName;
        m.isFavorite = false;
        m.isCustom = isCustom;
        m.notes = null;
        return m;
    }

    public static void patchImageNames(AppDatabase db) {

        // Hot Drinks
        db.menuItemDao().setImageNameForItemName("Classic Matcha Latte", "matcha");
        db.menuItemDao().setImageNameForItemName("Vanilla Cloud Matcha", "cloudmatcha");
        db.menuItemDao().setImageNameForItemName("Hojicha-Matcha Latte", "hojicha");
        db.menuItemDao().setImageNameForItemName("Matcha Honey Ginger Tea", "honeyginger");
        db.menuItemDao().setImageNameForItemName("Matcha Hot Chocolate", "hotchocolate");

        // Cold Drinks
        db.menuItemDao().setImageNameForItemName("Strawberry Iced Matcha", "coldmatcha");
        db.menuItemDao().setImageNameForItemName("Matcha Bubble Tea", "matchabubbletea");
        db.menuItemDao().setImageNameForItemName("Iced Matcha Float", "icedmatchafloat");
        db.menuItemDao().setImageNameForItemName("Matcha Soda", "matchasoda");
        db.menuItemDao().setImageNameForItemName("Blueberry Matcha Latte", "blueberrymatchalatte");
        db.menuItemDao().setImageNameForItemName("Yuzu Matcha Lemonade", "yuzumatchalemonade");

        // Pastries
        db.menuItemDao().setImageNameForItemName("Matcha Mochi Donuts", "donut");
        db.menuItemDao().setImageNameForItemName("Matcha Croissant", "croissant");
        db.menuItemDao().setImageNameForItemName("Matcha Cookies", "cookie");
        db.menuItemDao().setImageNameForItemName("Matcha Tiramisu", "tiramisu");
        db.menuItemDao().setImageNameForItemName("Strawberry Matcha Cheesecake", "pastry");

        // Ice Cream
        db.menuItemDao().setImageNameForItemName("Matcha Soft Serve", "icecream");
        db.menuItemDao().setImageNameForItemName("Strawberry-Matcha Swirl Cone", "swirlcone");
        db.menuItemDao().setImageNameForItemName("Matcha Affogato", "affogato");
        db.menuItemDao().setImageNameForItemName("Matcha Sundae", "sundae");
        db.menuItemDao().setImageNameForItemName("Matcha Mochi Ice Cream", "mochi");
    }

}
