package com.company.aiwarehouse.bootstrap;

import com.company.aiwarehouse.entity.Product;
import com.company.aiwarehouse.entity.StockItem;
import com.company.aiwarehouse.entity.Warehouse;
import io.jmix.core.DataManager;
import io.jmix.core.security.SystemAuthenticator;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WarehouseSeedData {

    @Bean
    public ApplicationRunner seed(DataManager dataManager, SystemAuthenticator authenticator) {
        return args -> authenticator.runWithSystem(() -> {
            long warehouseCount = dataManager.loadValue("select count(w) from Warehouse w", Long.class)
                    .one();
            if (warehouseCount > 0) {
                return;
            }

            Warehouse hamburg = newWarehouse(dataManager, "Hamburg DC", "Hamburg");
            Warehouse rotterdam = newWarehouse(dataManager, "Rotterdam DC", "Rotterdam");
            Warehouse antwerp = newWarehouse(dataManager, "Antwerp DC", "Antwerp");
            dataManager.save(hamburg, rotterdam, antwerp);

            Product brazilSantos = newProduct(dataManager, "Brazil Santos 1kg",
                    "single origin arabica, medium roast, nutty profile", "beans");
            Product colombiaSupremo = newProduct(dataManager, "Colombia Supremo 1kg",
                    "single origin arabica, medium-dark roast, balanced acidity", "beans");
            Product ethiopiaYirgacheffe = newProduct(dataManager, "Ethiopia Yirgacheffe 1kg",
                    "single origin arabica, light roast, floral citrus notes", "beans");
            Product espressoBlend = newProduct(dataManager, "Espresso blend dark roast 1kg",
                    "house blend, dark roast, for espresso machines", "beans");
            Product decafColombia = newProduct(dataManager, "Decaf Colombia 1kg",
                    "decaffeinated, swiss water process, medium roast", "beans");
            Product paperFilters = newProduct(dataManager, "V60 paper filters 100pcs",
                    "natural unbleached paper filters for V60 pour-over", "accessories");
            Product chemexFilters = newProduct(dataManager, "Chemex paper filters 100pcs",
                    "natural unbleached filters for Chemex brewer", "accessories");
            Product hario = newProduct(dataManager, "Hario V60 ceramic dripper",
                    "ceramic pour-over dripper, size 02", "equipment");
            dataManager.save(brazilSantos, colombiaSupremo, ethiopiaYirgacheffe,
                    espressoBlend, decafColombia, paperFilters, chemexFilters, hario);

            saveStock(dataManager, brazilSantos, hamburg, 24, 0);
            saveStock(dataManager, brazilSantos, rotterdam, 12, 2);
            saveStock(dataManager, colombiaSupremo, hamburg, 0, 0);
            saveStock(dataManager, colombiaSupremo, rotterdam, 30, 6);
            saveStock(dataManager, ethiopiaYirgacheffe, hamburg, 8, 0);
            saveStock(dataManager, ethiopiaYirgacheffe, antwerp, 5, 0);
            saveStock(dataManager, espressoBlend, rotterdam, 40, 10);
            saveStock(dataManager, espressoBlend, hamburg, 18, 3);
            saveStock(dataManager, decafColombia, hamburg, 0, 0);
            saveStock(dataManager, decafColombia, rotterdam, 0, 0);
            saveStock(dataManager, decafColombia, antwerp, 0, 0);
            saveStock(dataManager, paperFilters, hamburg, 150, 0);
            saveStock(dataManager, chemexFilters, rotterdam, 80, 0);
            saveStock(dataManager, hario, hamburg, 6, 1);
        });
    }

    private Warehouse newWarehouse(DataManager dm, String name, String city) {
        Warehouse w = dm.create(Warehouse.class);
        w.setName(name);
        w.setCity(city);
        return w;
    }

    private Product newProduct(DataManager dm, String name, String description, String category) {
        Product p = dm.create(Product.class);
        p.setName(name);
        p.setDescription(description);
        p.setCategory(category);
        return p;
    }

    private void saveStock(DataManager dm, Product product, Warehouse warehouse, int qty, int reserved) {
        StockItem s = dm.create(StockItem.class);
        s.setProduct(product);
        s.setWarehouse(warehouse);
        s.setQuantity(qty);
        s.setReserved(reserved);
        dm.save(s);
    }
}
