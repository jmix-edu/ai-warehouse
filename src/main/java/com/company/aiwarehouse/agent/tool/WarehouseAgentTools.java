package com.company.aiwarehouse.agent.tool;

import com.company.aiwarehouse.agent.dto.ProductDto;
import com.company.aiwarehouse.agent.dto.StockDto;
import com.company.aiwarehouse.agent.dto.WarehouseDto;
import com.company.aiwarehouse.entity.Product;
import com.company.aiwarehouse.entity.StockItem;
import com.company.aiwarehouse.entity.Warehouse;
import io.jmix.core.DataManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class WarehouseAgentTools {

    private static final Logger log = LoggerFactory.getLogger("AGENT_TOOLS");

    private final DataManager dataManager;

    public WarehouseAgentTools(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @Tool(description =
            "Find products by a SHORT keyword that may appear in the product name or description. " +
            "Returns up to 20 matches. Use this first when the user asks for a product by description. " +
            "Prefer a single word or a 2-word phrase. Never pass long compound expressions " +
            "with hyphens or multiple attributes. If the user asks about \"dark-roast espresso coffee\", " +
            "split into separate calls: try \"dark roast\" first, then \"espresso\", then \"coffee\". " +
            "If 0 matches come back, retry with a different, simpler keyword before concluding " +
            "the product is unavailable.")
    public List<ProductDto> findProducts(
            @ToolParam(description = "single keyword or 2-word phrase, lower case, no hyphens") String keyword) {

        log.info(">>> findProducts(keyword=\"{}\")", keyword);
        List<ProductDto> result = dataManager.load(Product.class)
                .query("select p from Product p " +
                       "where lower(p.name) like :kw or lower(p.description) like :kw")
                .parameter("kw", "%" + keyword.toLowerCase() + "%")
                .maxResults(20)
                .list()
                .stream()
                .map(ProductDto::from)
                .toList();
        log.info("<<< findProducts -> {} match(es): {}", result.size(),
                result.stream().map(ProductDto::name).toList());
        return result;
    }

    @Tool(description =
            "List available warehouses with their city. " +
            "Use this to map a city name from the user request to a warehouse id.")
    public List<WarehouseDto> listWarehouses() {
        log.info(">>> listWarehouses()");
        List<WarehouseDto> result = dataManager.load(Warehouse.class)
                .all()
                .list()
                .stream()
                .map(WarehouseDto::from)
                .toList();
        log.info("<<< listWarehouses -> {} warehouse(s): {}", result.size(),
                result.stream().map(w -> w.name() + " (" + w.city() + ")").toList());
        return result;
    }

    @Tool(description =
            "Get current stock of a specific product across all warehouses. " +
            "Returns quantity, reserved and available amount per warehouse, where available = quantity - reserved.")
    public List<StockDto> getStock(
            @ToolParam(description = "product id (UUID)") String productId) {

        log.info(">>> getStock(productId=\"{}\")", productId);
        UUID id = UUID.fromString(productId);
        List<StockDto> result = dataManager.load(StockItem.class)
                .query("select s from StockItem s " +
                       "where s.product.id = :pid")
                .parameter("pid", id)
                .list()
                .stream()
                .map(StockDto::from)
                .toList();
        log.info("<<< getStock -> {} row(s): {}", result.size(),
                result.stream().map(s -> s.warehouseName() + "=" + s.available() + "/" + s.quantity()).toList());
        return result;
    }

    @Tool(description =
            "Find products that have zero available stock (available = quantity - reserved) " +
            "across all warehouses, filtered by category. " +
            "Use when the user asks about out-of-stock items.")
    public List<ProductDto> findOutOfStockByCategory(
            @ToolParam(description = "product category") String category) {

        log.info(">>> findOutOfStockByCategory(category=\"{}\")", category);
        List<ProductDto> result = dataManager.load(Product.class)
                .query("select p from Product p " +
                       "where p.category = :cat " +
                       "and not exists (select s from StockItem s " +
                       "                where s.product = p and (s.quantity - s.reserved) > 0)")
                .parameter("cat", category)
                .list()
                .stream()
                .map(ProductDto::from)
                .toList();
        log.info("<<< findOutOfStockByCategory -> {} product(s): {}", result.size(),
                result.stream().map(ProductDto::name).toList());
        return result;
    }
}
